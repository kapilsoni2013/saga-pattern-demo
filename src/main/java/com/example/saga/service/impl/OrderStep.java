package com.example.saga.service.impl;

import com.example.saga.service.SagaContext;
import com.example.saga.service.SagaStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(3)
public class OrderStep implements SagaStep {
    private static final Logger logger = LoggerFactory.getLogger(OrderStep.class);
    
    @Override
    public String getStepName() {
        return "ORDER";
    }
    
    @Override
    public void execute(SagaContext context) throws Exception {
        logger.info("Executing order step for saga: {}", context.getSagaId());
        
        String customerId = context.get("customerId", String.class);
        String productId = context.get("productId", String.class);
        
        // Simulate order creation
        Thread.sleep(600);
        
        String orderId = "ORD_" + System.currentTimeMillis();
        context.put("orderId", orderId);
        
        logger.info("Order created successfully. Order ID: {}", orderId);
    }
    
    @Override
    public void compensate(SagaContext context) throws Exception {
        logger.info("Compensating order step for saga: {}", context.getSagaId());
        
        String orderId = context.get("orderId", String.class);
        if (orderId != null) {
            // Simulate order cancellation
            Thread.sleep(500);
            logger.info("Order cancelled successfully. Order ID: {}", orderId);
        }
    }
}