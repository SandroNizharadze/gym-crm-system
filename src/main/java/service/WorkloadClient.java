package service;

import config.JmsConfig;
import dto.request.WorkloadRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

/**
 * Client for sending workload events to gym-workload-service via ActiveMQ.
 * Replaces the previous REST-based implementation.
 */
@Service
public class WorkloadClient {

    private static final Logger logger = LoggerFactory.getLogger(WorkloadClient.class);
    private static final String TRANSACTION_ID_HEADER = "X-Transaction-Id";

    private final JmsTemplate jmsTemplate;

    @Autowired
    public WorkloadClient(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    /**
     * Sends a workload event asynchronously via JMS.
     * Transaction ID is propagated as a JMS message property.
     *
     * @param request workload request
     */
    public void sendWorkloadRequest(WorkloadRequest request) {
        logger.info("Sending workload message: {} for trainer: {}",
                request.getActionType(), request.getTrainerUsername());

        try {
            jmsTemplate.convertAndSend(JmsConfig.WORKLOAD_QUEUE, request, message -> {
                String transactionId = MDC.get("transactionId");
                if (transactionId != null) {
                    message.setStringProperty(TRANSACTION_ID_HEADER, transactionId);
                }
                return message;
            });
            logger.info("Workload message sent to queue '{}' for trainer: {}",
                    JmsConfig.WORKLOAD_QUEUE, request.getTrainerUsername());
        } catch (Exception e) {
            logger.error("Failed to send workload message for trainer: {}",
                    request.getTrainerUsername(), e);
            throw e;
        }
    }
}
