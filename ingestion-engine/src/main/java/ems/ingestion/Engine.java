package ems.ingestion;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ems.ingestion.server.OrderRequestHandler;
import ems.ingestion.server.TcpOrderServer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

import java.math.BigDecimal;
import java.util.Properties;

public class Engine {

    public static void main(String[] args) throws InterruptedException {

        ConfigurationLoader loader = new ConfigurationLoader();
        Properties config;

        try{
             config = loader.loadProperties();
        }
        catch (Exception e){
            System.out.println("Exception occured");
            e.printStackTrace();
            return;
        }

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
        producerProperties.put(
                ProducerConfig.MAX_BLOCK_MS_CONFIG,
                5000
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

            OrderRequestHandler requestHandler =
                    new OrderRequestHandler(
                            ingestionService,
                            objectMapper
                    );

            TcpOrderServer tcpOrderServer =
                    new TcpOrderServer(9000, requestHandler);

            tcpOrderServer.start();

//
//
//            int count = 0;
//            while(count<1)
//            {
//                System.out.println("Ingesting order number: " + (count));
//                Thread.sleep(2000);
//                count+=1;
//            }
//            System.out.println("hello");

//            ems.common.OrderEvent newOrder = new ems.common.OrderEvent(
//                    "Perishing",
//                    "101",
//                    "x49",
//                    ems.common.OrderEvent.Type.NEW,
//                    "Apple",
//                    ems.common.OrderEvent.Side.BUY,
//                    100,
//                    new BigDecimal(100));
//            try{
//                ingestionService.ingest(newOrder);
//            }
//             catch (JsonProcessingException e) {
//                throw new RuntimeException(e);
//            } {
//                System.out.println("caught the execption");
//            }


            System.out.println("Order Ingestion completed");

        }
    }
}
