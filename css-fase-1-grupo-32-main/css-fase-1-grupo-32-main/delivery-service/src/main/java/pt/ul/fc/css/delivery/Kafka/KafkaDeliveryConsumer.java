package pt.ul.fc.css.delivery.Kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.delivery.Services.DeliveryService;
import pt.ul.fc.css.delivery.Services.CourierService;
import pt.ul.fc.css.delivery.Dtos.CourierCreateDTO;
import pt.ul.fc.css.delivery.Events.OrderPaidEvent;

import java.util.Objects;

@Service
public class KafkaDeliveryConsumer {

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private CourierService courierService;

    @KafkaListener(topics = "order-events", groupId = "tascaeats-delivery-service-group")
    public void consumeOrderEvent(String message) {
        System.out.println("Delivery Service: Kafka Event received: " + message);
        try {
            if (message.contains("ORDER_READY")) {
                OrderPaidEvent event = new OrderPaidEvent(
                        Long.parseLong(Objects.requireNonNull(extractStringField(message, "orderId"))),
                        extractStringField(message, "address"),
                        Double.parseDouble(Objects.requireNonNull(extractStringField(message, "totalCost")))
                );
                if (event.getOrderId() != null && event.getAddress() != null) {
                    deliveryService.assignAutomaticDelivery(event.getOrderId(), event.getAddress());
                }
            } else if (message.contains("ORDER_DELIVERED")) {
                String orderIdStr = extractStringField(message, "orderId");
                if (orderIdStr != null) {
                    Long orderId = Long.parseLong(orderIdStr);
                    java.util.List<pt.ul.fc.css.delivery.Entities.Delivery> deliveries = deliveryService.getDeliveriesByOrder(orderId);
                    for (pt.ul.fc.css.delivery.Entities.Delivery del : deliveries) {
                        if (del.getStatus() != pt.ul.fc.css.delivery.Enums.DeliveryStatus.DELIVERED) {
                            deliveryService.updateDeliveryStatus(del.getId(), pt.ul.fc.css.delivery.Enums.DeliveryStatus.DELIVERED);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka order event: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "courier.created", groupId = "tascaeats-delivery-service-group")
    public void consumeCourierCreated(String message) {
        System.out.println("Delivery Service: Kafka Event courier.created received: " + message);
        try {
            String idStr = extractStringField(message, "id");
            String name = extractStringField(message, "name");
            String password = extractStringField(message, "password");
            if (idStr != null && name != null && password != null) {
                long id = Long.parseLong(idStr);
                courierService.registerCourierWithId(id, name, password);
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka courier.created event: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "courier.deleted", groupId = "tascaeats-delivery-service-group")
    public void consumeCourierDeleted(String message) {
        System.out.println("Delivery Service: Kafka Event courier.deleted received: " + message);
        try {
            String idStr = extractStringField(message, "id");
            if (idStr != null) {
                long id = Long.parseLong(idStr);
                courierService.deleteCourier(id);
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka courier.deleted event: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "courier.updated", groupId = "tascaeats-delivery-service-group")
    public void consumeCourierUpdated(String message) {
        System.out.println("Delivery Service: Kafka Event courier.updated received: " + message);
        try {
            String idStr = extractStringField(message, "id");
            String name = extractStringField(message, "name");
            String password = extractStringField(message, "password");
            if (idStr != null && name != null && password != null) {
                long id = Long.parseLong(idStr);
                courierService.updateCourierProfile(id, new CourierCreateDTO(name, password));
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka courier.updated event: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "courier.availability", groupId = "tascaeats-delivery-service-group")
    public void consumeCourierAvailability(String message) {
        System.out.println("Delivery Service: Kafka Event courier.availability received: " + message);
        try {
            String idStr = extractStringField(message, "id");
            String availableStr = extractStringField(message, "available");
            if (idStr != null && availableStr != null) {
                long id = Long.parseLong(idStr);
                boolean available = Boolean.parseBoolean(availableStr);
                courierService.updateAvailability(id, available);
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka courier.availability event: " + e.getMessage());
        }
    }

    private String extractStringField(String json, String fieldName) {
        try {
            // Support both quoted and unquoted values (e.g. "fieldName":"value" and "fieldName":value)
            String pattern = "\"" + fieldName + "\"\\s*:\\s*(?:\"([^\"]+)\"|([^,\\s}]+))";
            java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = r.matcher(json);
            if (m.find()) {
                return m.group(1) != null ? m.group(1) : m.group(2);
            }
        } catch (Exception e) {
            // Ignorar falhas de parse
        }
        return null;
    }
}
