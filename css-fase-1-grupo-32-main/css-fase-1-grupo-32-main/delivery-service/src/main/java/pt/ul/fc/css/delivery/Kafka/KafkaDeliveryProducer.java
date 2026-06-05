package pt.ul.fc.css.delivery.Kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaDeliveryProducer {

    private static final String TOPIC = "delivery-events";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendDeliveryStatusUpdatedEvent(Long orderId, Long deliveryId, String status, Long courierId) {
        try {
            String formattedMessage = String.format(
                    "{\"event\": \"DELIVERY_STATUS_UPDATED\", \"orderId\": %d, \"deliveryId\": %d, \"status\": \"%s\", \"courierId\": %d}",
                    orderId, deliveryId, status, courierId
            );

            kafkaTemplate.send(TOPIC, String.valueOf(orderId), formattedMessage);
            System.out.println("Delivery Service: Sent Kafka Event: " + formattedMessage);
        } catch (Exception e) {
            System.err.println("Failed to send Kafka DeliveryStatusUpdatedEvent: " + e.getMessage());
        }
    }
}
