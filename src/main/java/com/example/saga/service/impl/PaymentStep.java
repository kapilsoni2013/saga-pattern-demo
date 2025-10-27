package com.example.saga.service.impl;

import com.example.saga.service.SagaContext;
import com.example.saga.service.SagaStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@Order(2)
public class PaymentStep implements SagaStep {
    private static final Logger logger = LoggerFactory.getLogger(PaymentStep.class);
    
    @Override
    public String getStepName() {
        return "PAYMENT";
    }
    
    @Override
    public void execute(SagaContext context) throws Exception {
        logger.info("Executing payment step for saga: {}", context.getSagaId());
        
        String customerId = context.get("customerId", String.class);
        BigDecimal amount = context.get("amount", BigDecimal.class);
        
        // Simulate payment processing
        if ("CUSTOMER_FAIL".equals(customerId)) {
            throw new RuntimeException("Payment failed for customer: " + customerId);
        }
        
        // Simulate some processing time
        Thread.sleep(1000);
        
        String paymentId = "PAY_" + System.currentTimeMillis();
        context.put("paymentId", paymentId);
        
        logger.info("Payment completed successfully. Payment ID: {}", paymentId);
    }
    
    @Override
    public void compensate(SagaContext context) throws Exception {
        logger.info("Compensating payment step for saga: {}", context.getSagaId());
        
        String paymentId = context.get("paymentId", String.class);
        if (paymentId != null) {
            // Simulate payment refund
            Thread.sleep(500);
            logger.info("Payment refunded successfully. Payment ID: {}", paymentId);
        }
    }
}