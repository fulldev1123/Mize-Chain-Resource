package com.mize.assessment.storage;

public class MemoryStorage<T> implements Storage<T> {

    private T value;
    private long timestamp;
    private final long expirationMillis;

    public MemoryStorage(long expirationMillis) {
        this.expirationMillis = expirationMillis;
        this.timestamp = 0;
    }

    @Override
    public synchronized T get() {
        if (isExpired()) {
            return null;
        }
        return value;
    }

    @Override
    public synchronized void set(T value) {
        this.value = value;
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public synchronized boolean isExpired() {
        if (value == null || timestamp == 0) {
            return true;
        }
        long age = System.currentTimeMillis() - timestamp;
        return age > expirationMillis;
    }

    @Override
    public boolean isWritable() {
        return true;
    }
}

