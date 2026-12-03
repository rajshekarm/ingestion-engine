package ems.ingestion;

import java.util.concurrent.CompletableFuture;

public class OrderIngestionService{

    private final OrderValidator validator;
    public OrderIngestionService(OrderValidator validator)
    {
        this.validator = validator;
    }

    public CompletableFuture<String> ingest(OrderEvent event)
    {
        Boolean validated = this.validator.validate(event);
        if(!validated)
            return CompletableFuture.completedFuture("Failed to publish because of missing details");

        OrderEventPublisher publisher = new KafkaOrderEventPublisher();

        publisher.publish(event);

    }
}