package com.example.saga.dto;

import com.example.saga.model.SagaStatus;

public class SagaResponse {
    private String sagaId;
    private SagaStatus status;
    private String message;
    
    // Constructors
    public SagaResponse() {}
    
    public SagaResponse(String sagaId, SagaStatus status, String message) {
        this.sagaId = sagaId;
        this.status = status;
        this.message = message;
    }
    
    // Getters and Setters
    public String getSagaId() { return sagaId; }
    public void setSagaId(String sagaId) { this.sagaId = sagaId; }
    
    public SagaStatus getStatus() { return status; }
    public void setStatus(SagaStatus status) { this.status = status; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}