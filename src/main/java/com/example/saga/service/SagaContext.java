package com.example.saga.service;

import java.util.HashMap;
import java.util.Map;

public class SagaContext {
    private final String sagaId;
    private final Map<String, Object> data = new HashMap<>();
    
    public SagaContext(String sagaId) {
        this.sagaId = sagaId;
    }
    
    public String getSagaId() {
        return sagaId==null? data.get("sagaId").toString() : sagaId;
    }
    
    public void put(String key, Object value) {
        data.put(key, value);
    }
    
    public <T> T get(String key, Class<T> type) {
        return type.cast(data.get(key));
    }
    
    public Object get(String key) {
        return data.get(key);
    }
    
    public Map<String, Object> getData() {
        return new HashMap<>(data);
    }
}