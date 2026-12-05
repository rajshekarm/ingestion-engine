package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.concurrent.CompletionStage;

public interface OrderEventPublisher {

    CompletionStage<Void> publish(ems.common.OrderEvent event) throws JsonProcessingException;
}