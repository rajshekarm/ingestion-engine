# OMS order ingestion service (Java 21)
An implementation of the ingestion component between a FIX gateway and the OMS dispatcher. Uses LMAX Disruptor 4.0.0. This is a runnable reference, not a production trading system.

## Run
With Java 21 JDK and curl installed, run `./run-tests.sh` (downloads Disruptor from Maven Central). Alternatively, Maven users can compile with `mvn test-compile`; the standalone test main is `ems.ingestion.IngestionTest`.

## Flow
FIX Gateway -> validate immutable OrderEvent -> hash(clientId, stable orderId) -> bounded shard ring buffer -> single consumer per shard -> Dispatcher -> OMS durable ACK -> completion result.
Independent orders can run concurrently. Commands with the same stable order ID are consumed in publication order, not necessarily network arrival order across threads. The upstream FIX session must submit commands in logical order, map OrigClOrdID to stable orderId, and pause dependent commands after backpressure until the rejected command is resubmitted successfully. This is a limit-order example, not a complete FIX model.

Example:
```java
try (var service = new OrderIngestionService(4, 1024, 10000, dispatcher)) {
    CompletionStage<OrderIngestionService.Result> result = service.ingest(event);
}
```
The dispatcher must be thread-safe across shards, implement its own bounded timeout, and return only after a durable OMS acknowledgment. The tests substitute an in-memory fake, not an actual OMS. Keep completion callbacks lightweight or use async continuations with a separate executor.

## Results
- ACCEPTED: OMS acknowledged.
- DUPLICATE: identical request found in bounded local cache after prior ACK.
- CONFLICT: same client/order/request ID reused with a different payload.
- INVALID: malformed input.
- BACKPRESSURE: not enqueued; upstream must retry in order.
- UNAVAILABLE: closed service or halted shard.
- UNKNOWN: delivery may have succeeded; reconcile with OMS before retrying. Affected shard halts, including unrelated orders assigned to it. There is no automatic resume.

## Production gaps
The cache is bounded and volatile, and pending ring-buffer messages are not durable. The dispatcher/OMS must enforce durable idempotency, including across processes, restarts and eviction; add a durable ingress journal (e.g. Chronicle Queue), replay checkpoints, and reconciliation before accepting live flow. A crash can lose enqueued orders; the upstream must retain unacknowledged requests. No FIX gateway, Aeron transport, risk logic or live exchange connectivity is included. Close drains the queue and relies on bounded dispatcher timeouts; don't close from consumer callbacks.
Metrics are cumulative in-memory counters. The 8,500 msg/s and 30% lower latency goals require real integration, load testing, latency percentiles and a comparable baseline. No performance guarantee is claimed.
