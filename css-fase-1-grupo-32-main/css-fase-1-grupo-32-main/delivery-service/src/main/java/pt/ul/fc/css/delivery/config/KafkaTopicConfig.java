package pt.ul.fc.css.delivery.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {
    public static final String COURIER_CREATED_TOPIC = "courier.created";
    public static final String COURIER_UPDATED_TOPIC = "courier.updated";
    public static final String COURIER_DELETED_TOPIC = "courier.deleted";

    @Bean
    public NewTopic courierCreatedTopic() {
        return new NewTopic(COURIER_CREATED_TOPIC, 1, (short) 1);
    }

    @Bean
    public NewTopic courierUpdatedTopic() {
        return new NewTopic(COURIER_UPDATED_TOPIC, 1, (short) 1);
    }

    @Bean
    public NewTopic courierDeletedTopic() {
        return new NewTopic(COURIER_DELETED_TOPIC, 1, (short) 1);
    }
}
