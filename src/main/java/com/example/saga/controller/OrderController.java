package com.example.saga.controller;

import com.example.saga.dto.OrderRequest;
import com.example.saga.dto.SagaResponse;
import com.example.saga.model.SagaTransaction;
import com.example.saga.service.SagaContext;
import com.example.saga.service.SagaOrchestrator;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    @Autowired
    private SagaOrchestrator sagaOrchestrator;
    
    @PostMapping
    public ResponseEntity<SagaResponse> createOrder(@Valid @RequestBody OrderRequest orderRequest) {
        SagaContext context = new SagaContext(null);
        context.put("customerId", orderRequest.getCustomerId());
        context.put("productId", orderRequest.getProductId());
        context.put("quantity", orderRequest.getQuantity());
        context.put("amount", orderRequest.getAmount());
        
        String sagaId = sagaOrchestrator.startSaga(context);
        
        SagaResponse response = new SagaResponse(sagaId, 
            com.example.saga.model.SagaStatus.STARTED, 
            "Order processing started");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{sagaId}/status")
    public ResponseEntity<SagaResponse> getOrderStatus(@PathVariable String sagaId) {
        try {
            SagaTransaction sagaTransaction = sagaOrchestrator.getSagaStatus(sagaId);
            
            SagaResponse response = new SagaResponse(sagaId, 
                sagaTransaction.getStatus(), 
                getStatusMessage(sagaTransaction));
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    private String getStatusMessage(SagaTransaction sagaTransaction) {
        switch (sagaTransaction.getStatus()) {
            case STARTED:
                return "Order processing started";
            case IN_PROGRESS:
                return "Order is being processed";
            case COMPLETED:
                return "Order completed successfully";
            case COMPENSATING:
                return "Order processing failed, performing rollback";
            case COMPENSATED:
                return "Order processing failed and rolled back";
            case FAILED:
                return "Order processing failed: " + sagaTransaction.getErrorMessage();
            default:
                return "Unknown status";
        }
    }
}