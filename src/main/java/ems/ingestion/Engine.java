package ems.ingestion;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.math.BigDecimal;
import java.util.Properties;

public class Engine {

    public static void main(String[] args) {

        Properties properties = new Properties();

        properties.put("bootstrap.servers", "localhost:9092");
        properties.put("key.serializer",
                StringSerializer.class.getName());
        properties.put("value.serializer",
                StringSerializer.class.getName());

        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(properties)) {

            ObjectMapper objectMapper = new ObjectMapper();

            OrderValidator validator =
                    new OrderValidator();

            OrderEventPublisher publisher =
                    new KafkaOrderEventPublisher(
                            producer, objectMapper);

            OrderIngestionService ingestionService =
                    new OrderIngestionService(
                            validator, publisher);


            OrderEvent newOrder = new OrderEvent(
                    "Perishing",
                    "101",
                    "x49",
                    OrderEvent.Type.NEW,
                    "Apple",
                    OrderEvent.Side.BUY,
                    100,
                    new BigDecimal(100));

            ingestionService.ingest(newOrder);
            int count = 0;
            while(count<100)
            {
                System.out.println("Ingesting order number: " + (count));
                Thread.sleep(2000);
                count+=1;
            }

            System.out.println("Order Ingestion completed");

        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
