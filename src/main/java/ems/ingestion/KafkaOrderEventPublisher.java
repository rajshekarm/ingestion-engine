package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;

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
    public CompletionStage<Void> publish(OrderEvent event) throws JsonProcessingException {

        // Generate partition key
        String key = event.clientId() + ":" + event.orderId();

        // Serialize OrderEvent into JSON
        String Payload = objectMapper.writeValueAsString(event);
        // TODO 3: Create ProducerRecord

        // TODO 4: Send asynchronously

        // TODO 5: Handle Kafka acknowledgment

        // completedFuture(null) returns an already successfully completed future.
        return CompletableFuture.completedFuture(null);
    }
}