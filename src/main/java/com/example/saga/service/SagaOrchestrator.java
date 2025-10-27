package com.example.saga.service;

import com.example.saga.model.SagaStatus;
import com.example.saga.model.SagaTransaction;
import com.example.saga.model.StepStatus;
import com.example.saga.repository.SagaTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SagaOrchestrator {
    private static final Logger logger = LoggerFactory.getLogger(SagaOrchestrator.class);
    
    @Autowired
    private SagaTransactionRepository sagaTransactionRepository;
    
    @Autowired
    private List<SagaStep> sagaSteps;

    @Transactional
    public String startSaga(SagaContext context) {
        String sagaId = UUID.randomUUID().toString();
        context.put("sagaId", sagaId);
        
        SagaTransaction sagaTransaction = new SagaTransaction(sagaId);
        
        // Create saga steps
        for (int i = 0; i < sagaSteps.size(); i++) {
            SagaStep step = sagaSteps.get(i);
            logger.info("Creating step {} for saga: {}", step.getStepName(), sagaId);
            com.example.saga.model.SagaStep sagaStep = 
                new com.example.saga.model.SagaStep(sagaTransaction, step.getStepName(), i);
            sagaTransaction.getSteps().add(sagaStep);
        }
        
        sagaTransactionRepository.save(sagaTransaction);
        
        // Execute saga asynchronously
        executeSagaAsync(sagaId, context);
        
        return sagaId;
    }
    
    @Async
    public void executeSagaAsync(String sagaId, SagaContext context) {
        try {
            executeSaga(sagaId, context);
        } catch (Exception e) {
            logger.error("Error executing saga: {}", sagaId, e);
        }
    }
    
    @Transactional
    public void executeSaga(String sagaId, SagaContext context) {
        SagaTransaction sagaTransaction = sagaTransactionRepository.findBySagaId(sagaId)
            .orElseThrow(() -> new RuntimeException("Saga not found: " + sagaId));
        
        sagaTransaction.setStatus(SagaStatus.IN_PROGRESS);
        sagaTransactionRepository.save(sagaTransaction);
        
        logger.info("Starting saga execution: {}", sagaId);
        
        int currentStep = 0;
        try {
            // Execute forward steps
            for (currentStep = 0; currentStep < sagaSteps.size(); currentStep++) {
                SagaStep step = sagaSteps.get(currentStep);
                com.example.saga.model.SagaStep sagaStep = sagaTransaction.getSteps().get(currentStep);
                
                logger.info("Executing step {} for saga: {}", step.getStepName(), sagaId);
                
                try {
                    step.execute(context);
                    sagaStep.setStatus(StepStatus.COMPLETED);
                    sagaTransactionRepository.save(sagaTransaction);
                    
                    logger.info("Step {} completed successfully for saga: {}", step.getStepName(), sagaId);
                } catch (Exception e) {
                    logger.error("Step {} failed for saga: {}", step.getStepName(), sagaId, e);
                    sagaStep.setStatus(StepStatus.FAILED);
                    sagaStep.setErrorMessage(e.getMessage());
                    sagaTransactionRepository.save(sagaTransaction);
                    throw e;
                }
            }
            
            // All steps completed successfully
            sagaTransaction.setStatus(SagaStatus.COMPLETED);
            sagaTransactionRepository.save(sagaTransaction);
            logger.info("Saga completed successfully: {}", sagaId);
            
        } catch (Exception e) {
            logger.error("Saga failed, starting compensation: {}", sagaId, e);
            
            // Execute compensation
            sagaTransaction.setStatus(SagaStatus.COMPENSATING);
            sagaTransaction.setErrorMessage(e.getMessage());
            sagaTransactionRepository.save(sagaTransaction);
            
            compensate(sagaId, context, currentStep - 1);
        }
    }
    
    @Transactional
    public void compensate(String sagaId, SagaContext context, int lastCompletedStep) {
        SagaTransaction sagaTransaction = sagaTransactionRepository.findBySagaId(sagaId)
            .orElseThrow(() -> new RuntimeException("Saga not found: " + sagaId));
        
        logger.info("Starting compensation for saga: {} from step: {}", sagaId, lastCompletedStep);
        
        try {
            // Execute compensation in reverse order
            for (int i = lastCompletedStep; i >= 0; i--) {
                SagaStep step = sagaSteps.get(i);
                com.example.saga.model.SagaStep sagaStep = sagaTransaction.getSteps().get(i);
                
                if (sagaStep.getStatus() == StepStatus.COMPLETED) {
                    logger.info("Compensating step {} for saga: {}", step.getStepName(), sagaId);
                    
                    try {
                        step.compensate(context);
                        sagaStep.setStatus(StepStatus.COMPENSATED);
                        sagaTransactionRepository.save(sagaTransaction);
                        
                        logger.info("Step {} compensated successfully for saga: {}", step.getStepName(), sagaId);
                    } catch (Exception e) {
                        logger.error("Compensation failed for step {} in saga: {}", step.getStepName(), sagaId, e);
                        // Continue with other compensations even if one fails
                    }
                }
            }
            
            sagaTransaction.setStatus(SagaStatus.COMPENSATED);
            sagaTransactionRepository.save(sagaTransaction);
            logger.info("Saga compensation completed: {}", sagaId);
            
        } catch (Exception e) {
            logger.error("Error during saga compensation: {}", sagaId, e);
            sagaTransaction.setStatus(SagaStatus.FAILED);
            sagaTransactionRepository.save(sagaTransaction);
        }
    }
    
    public SagaTransaction getSagaStatus(String sagaId) {
        return sagaTransactionRepository.findBySagaId(sagaId)
            .orElseThrow(() -> new RuntimeException("Saga not found: " + sagaId));
    }
}