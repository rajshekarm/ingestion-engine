package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.concurrent.CompletableFuture;

public class OrderIngestionService{

    private final OrderValidator validator;
    private final OrderEventPublisher publisher;

    public OrderIngestionService(OrderValidator validator, OrderEventPublisher publisher)
    {
        this.validator = validator;
        this.publisher = publisher;
    }

    public CompletableFuture<String> ingest(ems.common.OrderEvent event) throws JsonProcessingException {
        Boolean validated = this.validator.validate(event);
        if(!validated)
            return CompletableFuture.completedFuture("Failed to publish because of missing details");

        return publisher.publish(event)
                .thenApply(result -> "Success")
                .exceptionally(ex -> "Failed to publish" + ex.getMessage())
                .toCompletableFuture();
    }
}