package config;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.request.WorkloadRequest;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.Session;
import jakarta.jms.TextMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MessageConverter;

/**
 * JMS configuration for the CRM system (producer side).
 * MessageConverter must match the consumer's format in gym-workload-service.
 */
@Configuration
@RequiredArgsConstructor
public class JmsConfig {

    public static final String WORKLOAD_QUEUE = "workload.queue";
    private static final String TYPE_ID_PROPERTY = "_type";

    private final ObjectMapper objectMapper;

    @Bean
    public MessageConverter messageConverter() {
        return new MessageConverter() {

            @Override
            public Message toMessage(Object object, Session session) throws JMSException {
                try {
                    String json = objectMapper.writeValueAsString(object);
                    TextMessage message = session.createTextMessage(json);
                    message.setStringProperty(TYPE_ID_PROPERTY, object.getClass().getSimpleName());
                    return message;
                } catch (Exception e) {
                    throw new JMSException("Serialization error: " + e.getMessage());
                }
            }

            @Override
            public Object fromMessage(Message message) throws JMSException {
                try {
                    if (message instanceof TextMessage textMessage) {
                        return objectMapper.readValue(textMessage.getText(), WorkloadRequest.class);
                    }
                    throw new JMSException("Unsupported message type");
                } catch (Exception e) {
                    throw new JMSException("Deserialization error: " + e.getMessage());
                }
            }
        };
    }
}
