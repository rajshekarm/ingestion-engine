package ems.ingestion;

import java.util.concurrent.CompletionStage;

public interface OrderEventPublisher {

    CompletionStage<Void> publish(OrderEvent event);
}