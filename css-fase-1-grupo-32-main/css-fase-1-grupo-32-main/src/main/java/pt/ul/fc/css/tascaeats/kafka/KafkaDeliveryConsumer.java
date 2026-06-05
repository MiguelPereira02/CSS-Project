package pt.ul.fc.css.tascaeats.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import pt.ul.fc.css.tascaeats.Services.OrderService;
import pt.ul.fc.css.tascaeats.Enums.OrderStatus;

@Service
public class KafkaDeliveryConsumer {

    @Autowired
    private OrderService orderService;

    /**
     * Escuta eventos do tópico 'delivery-events' para atualizar a encomenda localmente.
     * 
     * @param message A mensagem recebida em formato JSON do Kafka.
     */
    @KafkaListener(topics = "delivery-events", groupId = "tascaeats-monolith-group")
    public void consumeDeliveryEvent(String message) {
        System.out.println("======> Kafka Event received from delivery-events: " + message);
        
        try {
            // Parsing básico manual de JSON para evitar adicionar dependência externa de parsing
            if (message.contains("DELIVERY_STATUS_UPDATED")) {
                // Exemplo de formato: {"event": "DELIVERY_STATUS_UPDATED", "orderId": 12, "status": "DELIVERING", "courierId": 5}
                Long orderId = extractLongField(message, "orderId");
                String statusStr = extractStringField(message, "status");
                Long courierId = extractLongField(message, "courierId");
                
                if (orderId != null && statusStr != null) {
                    OrderStatus status = OrderStatus.valueOf(statusStr.toUpperCase());
                    orderService.updateOrderDeliveryInfo(orderId, status, courierId);
                    System.out.println("======> Updated Order " + orderId + " local status to: " + status + " and courierId to " + courierId);
                }
            }
        } catch (Exception e) {
            System.err.println("Error processing Kafka message: " + e.getMessage());
        }
    }

    private Long extractLongField(String json, String fieldName) {
        try {
            String pattern = "\"" + fieldName + "\"\\s*:\\s*(\\d+)";
            java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = r.matcher(json);
            if (m.find()) {
                return Long.parseLong(m.group(1));
            }
        } catch (Exception e) {
            // Ignorar falhas de parse
        }
        return null;
    }

    private String extractStringField(String json, String fieldName) {
        try {
            String pattern = "\"" + fieldName + "\"\\s*:\\s*\"([^\"]+)\"";
            java.util.regex.Pattern r = java.util.regex.Pattern.compile(pattern);
            java.util.regex.Matcher m = r.matcher(json);
            if (m.find()) {
                return m.group(1);
            }
        } catch (Exception e) {
            // Ignorar falhas de parse
        }
        return null;
    }
}
