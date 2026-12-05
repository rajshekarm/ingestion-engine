package ems.ingestion;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

public class IngestionTest {
    static ems.common.OrderEvent event(String order, String req, ems.common.OrderEvent.Type type) {
        return new ems.common.OrderEvent("CLIENT01", order, req, type, "AAPL",
            ems.common.OrderEvent.Side.BUY, 1000, new BigDecimal("230.00"));
    }
    static OrderIngestionService.Result await(CompletionStage<OrderIngestionService.Result> s) throws Exception {
        return s.toCompletableFuture().get(5, TimeUnit.SECONDS);
    }
    static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    public static void main(String[] args) throws Exception {
        var delivered = new CopyOnWriteArrayList<ems.common.OrderEvent>();
        try (var service = new OrderIngestionService(4, 64, 1024, delivered::add)) {
            var a = event("ORD1001", "REQ1", ems.common.OrderEvent.Type.NEW);
            var b = event("ORD1001", "REQ2", ems.common.OrderEvent.Type.REPLACE);
            var c = event("ORD1001", "REQ3", ems.common.OrderEvent.Type.CANCEL);
            var results = List.of(service.ingest(a), service.ingest(b), service.ingest(c), service.ingest(a));
            for (int i=0;i<3;i++) check(await(results.get(i)).status()==OrderIngestionService.Status.ACCEPTED, "accepted");
            check(await(results.get(3)).status()==OrderIngestionService.Status.DUPLICATE, "duplicate");
            check(delivered.equals(List.of(a,b,c)), "ordering");
            check(await(service.ingest(event("ORD1001","REQ1", ems.common.OrderEvent.Type.CANCEL))).status()==OrderIngestionService.Status.CONFLICT,"conflict");
            check(await(service.ingest(null)).status()==OrderIngestionService.Status.INVALID,"invalid");
            System.out.println("PASS: ordering, duplicate, conflict, invalid; " + service.metrics());
        }
        var release = new CountDownLatch(1);
        try (var service = new OrderIngestionService(1, 2, 10, e -> {
            if (!release.await(5, TimeUnit.SECONDS)) throw new TimeoutException();
        })) {
            try {
                var a = service.ingest(event("A","1", ems.common.OrderEvent.Type.NEW));
                var b = service.ingest(event("B","1", ems.common.OrderEvent.Type.NEW));
                check(await(service.ingest(event("C","1", ems.common.OrderEvent.Type.NEW))).status()==OrderIngestionService.Status.BACKPRESSURE,"full");
                release.countDown();
                check(await(a).status()==OrderIngestionService.Status.ACCEPTED,"drain a");
                check(await(b).status()==OrderIngestionService.Status.ACCEPTED,"drain b");
            } finally { release.countDown(); }
            System.out.println("PASS: backpressure and drain");
        }
        try (var service = new OrderIngestionService(1, 8, 10, e -> { throw new TimeoutException(); })) {
            check(await(service.ingest(event("A","1", ems.common.OrderEvent.Type.NEW))).status()==OrderIngestionService.Status.UNKNOWN,"unknown");
            check(await(service.ingest(event("A","2", ems.common.OrderEvent.Type.CANCEL))).status()==OrderIngestionService.Status.UNAVAILABLE,"halt");
            System.out.println("PASS: ambiguous acknowledgment and fail-closed behavior");
        }
    }
}
