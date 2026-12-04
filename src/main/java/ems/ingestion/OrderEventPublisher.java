package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.concurrent.CompletionStage;

public interface OrderEventPublisher {

    CompletionStage<Void> publish(OrderEvent event) throws JsonProcessingException;
}