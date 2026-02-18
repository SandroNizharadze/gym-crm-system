package service;

import config.JmsConfig;
import dto.request.WorkloadRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.jms.core.JmsTemplate;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class WorkloadClient {

    private static final Logger logger = LoggerFactory.getLogger(WorkloadClient.class);

    private final JmsTemplate jmsTemplate;

    public void sendWorkloadRequest(WorkloadRequest request) {
        logger.info("Sending workload message to queue: {}", request);

        jmsTemplate.convertAndSend(JmsConfig.WORKLOAD_QUEUE, request, message -> {
            String txId = MDC.get("transactionId");
            if (txId != null) {
                message.setStringProperty("X-Transaction-Id", txId);
            }
            return message;
        });
    }
}
