package pt.ul.fc.css.tascaeats.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaOrderProducer {

    private static final String TOPIC = "order-events";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    /**
     * Envia um evento de encomenda paga para o Kafka em formato JSON.
     * 
     * @param orderId   ID da encomenda paga.
     * @param address   Morada de entrega.
     * @param totalCost Custo total da encomenda.
     */
    public void sendOrderPaidEvent(Long orderId, String address, double totalCost) {
        String message = String.format(
            "{\"event\": \"ORDER_PAID\", \"orderId\": %d, \"address\": \"%s\", \"totalCost\": %.2f}",
            orderId, address, totalCost
        );
        
        kafkaTemplate.send(TOPIC, String.valueOf(orderId), message);
        System.out.println("======> Kafka Event ORDER_PAID sent: " + message);
    }

    public void sendOrderReadyEvent(Long orderId, String address, double totalCost) {
        String message = String.format(
            "{\"event\": \"ORDER_READY\", \"orderId\": %d, \"address\": \"%s\", \"totalCost\": %.2f}",
            orderId, address, totalCost
        );
        
        kafkaTemplate.send(TOPIC, String.valueOf(orderId), message);
        System.out.println("======> Kafka Event ORDER_READY sent: " + message);
    }

    public void sendOrderDeliveredEvent(Long orderId) {
        String message = String.format(
            "{\"event\": \"ORDER_DELIVERED\", \"orderId\": %d}",
            orderId
        );
        
        kafkaTemplate.send(TOPIC, String.valueOf(orderId), message);
        System.out.println("======> Kafka Event ORDER_DELIVERED sent: " + message);
    }
}
