package com.example.saga.service;

public interface SagaStep {
    String getStepName();
    void execute(SagaContext context) throws Exception;
    void compensate(SagaContext context) throws Exception;
}