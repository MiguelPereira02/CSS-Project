package pt.ul.fc.css.tascaeats.kafka;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaCourierProducer {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendCourierCreated(Long id, String name, String password) {
        String payload = String.format("{\"id\": %d, \"name\": \"%s\", \"password\": \"%s\"}", id, name, password);
        kafkaTemplate.send("courier.created", payload);
    }

    public void sendCourierUpdated(Long id, String name, String password) {
        String payload = String.format("{\"id\": %d, \"name\": \"%s\", \"password\": \"%s\"}", id, name, password);
        kafkaTemplate.send("courier.updated", payload);
    }

    public void sendCourierDeleted(Long id) {
        String payload = String.format("{\"id\": %d}", id);
        kafkaTemplate.send("courier.deleted", payload);
    }

    public void sendCourierAvailabilityUpdated(Long id, boolean available) {
        String payload = String.format("{\"id\": %d, \"available\": %b}", id, available);
        kafkaTemplate.send("courier.availability", payload);
    }
}
