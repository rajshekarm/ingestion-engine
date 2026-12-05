package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

public class KafkaOrderEventPublisher
        implements OrderEventPublisher {

    private final KafkaProducer<String, String> producer;
    private final ObjectMapper objectMapper;
    private String topicName;

    public KafkaOrderEventPublisher(
            KafkaProducer<String, String> producer,
            ObjectMapper objectMapper,
            String topicName) {

        this.producer = producer;
        this.objectMapper = objectMapper;
        this.topicName = topicName;
    }

    @Override
    public CompletionStage<Void> publish(ems.common.OrderEvent event) throws JsonProcessingException {

        // Generate partition key
        String key = event.clientId() + ":" + event.orderId();

        // Serialize OrderEvent into JSON
        String payload = objectMapper.writeValueAsString(event);

        // Create ProducerRecord
        ProducerRecord<String, String> record =
                new ProducerRecord<>(topicName, key, payload);
        // NOTE : WE ARE NOT SPECIFYING ANY PARTITION NUMBER:
        // Kafka's default partitioning mechanism determines the partition using the key


        CompletableFuture<Void> future = new CompletableFuture<>();

        // Send asynchronously
        producer.send(record, ((metadata, exception) ->
        {
            if (exception != null) {
                future.completeExceptionally(exception);
            } else {
                System.out.printf(
                        "Published: topic=%s, partition=%d, offset=%d%n",
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset()
                );

                future.complete(null);
            }
        }));

        return future;

//
//
//        // TODO 5: Handle Kafka acknowledgment
//
//        // completedFuture(null) returns an already successfully completed future.
//        return CompletableFuture.completedFuture(null);
    }
}