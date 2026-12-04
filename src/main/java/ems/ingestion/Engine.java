package ems.ingestion;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Properties;

public class Engine {

    public static void main(String[] args) throws IOException {

        ConfigurationLoader loader = new ConfigurationLoader();
        Properties config = loader.loadProperties();

        String topicName = config.getProperty("kafka.topic.orders.name");


        //Configuring and creating a Kafka Producer
        Properties producerProperties = new Properties();

        producerProperties.put("bootstrap.servers", "localhost:9092");
        producerProperties.put("key.serializer",
                StringSerializer.class.getName());
        producerProperties.put("value.serializer",
                StringSerializer.class.getName());
        producerProperties.put(
                ProducerConfig.ACKS_CONFIG,
                config.getProperty("kafka.producer.acks")
        );


        try (KafkaProducer<String, String> producer =
                     new KafkaProducer<>(producerProperties)) {

            ObjectMapper objectMapper = new ObjectMapper();

            OrderValidator validator =
                    new OrderValidator();

            OrderEventPublisher publisher =
                    new KafkaOrderEventPublisher(
                            producer, objectMapper, topicName);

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
