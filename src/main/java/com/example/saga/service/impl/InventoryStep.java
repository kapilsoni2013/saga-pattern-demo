package com.example.saga.service.impl;

import com.example.saga.service.SagaContext;
import com.example.saga.service.SagaStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class InventoryStep implements SagaStep {
    private static final Logger logger = LoggerFactory.getLogger(InventoryStep.class);
    
    @Override
    public String getStepName() {
        return "INVENTORY";
    }
    
    @Override
    public void execute(SagaContext context) throws Exception {
        logger.info("Executing inventory step for saga: {}", context.getSagaId());
        
        String productId = context.get("productId", String.class);
        Integer quantity = context.get("quantity", Integer.class);
        
        // Simulate inventory check and reservation
        if ("PRODUCT_OUT_OF_STOCK".equals(productId)) {
            throw new RuntimeException("Product out of stock: " + productId);
        }
        
        // Simulate some processing time
        Thread.sleep(800);
        
        String reservationId = "RES_" + System.currentTimeMillis();
        context.put("reservationId", reservationId);
        
        logger.info("Inventory reserved successfully. Reservation ID: {}", reservationId);
    }
    
    @Override
    public void compensate(SagaContext context) throws Exception {
        logger.info("Compensating inventory step for saga: {}", context.getSagaId());
        
        String reservationId = context.get("reservationId", String.class);
        if (reservationId != null) {
            // Simulate inventory release
            Thread.sleep(500);
            logger.info("Inventory released successfully. Reservation ID: {}", reservationId);
        }
    }
}