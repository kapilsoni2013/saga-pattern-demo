package com.example.saga.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "saga_steps")
public class SagaStep {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "saga_transaction_id")
    private SagaTransaction sagaTransaction;
    
    private String stepName;
    private Integer stepOrder;
    
    @Enumerated(EnumType.STRING)
    private StepStatus status;
    
    private LocalDateTime executedAt;
    private String errorMessage;
    
    // Constructors
    public SagaStep() {}
    
    public SagaStep(SagaTransaction sagaTransaction, String stepName, Integer stepOrder) {
        this.sagaTransaction = sagaTransaction;
        this.stepName = stepName;
        this.stepOrder = stepOrder;
        this.status = StepStatus.PENDING;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public SagaTransaction getSagaTransaction() { return sagaTransaction; }
    public void setSagaTransaction(SagaTransaction sagaTransaction) { this.sagaTransaction = sagaTransaction; }
    
    public String getStepName() { return stepName; }
    public void setStepName(String stepName) { this.stepName = stepName; }
    
    public Integer getStepOrder() { return stepOrder; }
    public void setStepOrder(Integer stepOrder) { this.stepOrder = stepOrder; }
    
    public StepStatus getStatus() { return status; }
    public void setStatus(StepStatus status) { 
        this.status = status; 
        this.executedAt = LocalDateTime.now();
    }
    
    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}