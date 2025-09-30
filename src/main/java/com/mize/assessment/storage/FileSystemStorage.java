package com.mize.assessment.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public class FileSystemStorage<T> implements Storage<T> {

    private final String filePath;
    private final long expirationMillis;
    private final Class<T> valueType;
    private final ObjectMapper objectMapper;

    public FileSystemStorage(String filePath, long expirationMillis, Class<T> valueType) {
        this.filePath = filePath;
        this.expirationMillis = expirationMillis;
        this.valueType = valueType;
        this.objectMapper = new ObjectMapper();
    }
    
    @Override
    public synchronized T get() {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return null;
            }

            StorageWrapper<T> wrapper = objectMapper.readValue(file,
                objectMapper.getTypeFactory().constructParametricType(StorageWrapper.class, valueType));

            return wrapper.value;
        } catch (IOException e) {
            return null;
        }
    }

    @Override
    public synchronized void set(T value) {
        try {
            File file = new File(filePath);
            if (file.getParentFile() != null) {
                file.getParentFile().mkdirs();
            }

            StorageWrapper<T> wrapper = new StorageWrapper<>(value, System.currentTimeMillis());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, wrapper);
        } catch (IOException e) {
            System.err.println("Error writing to file: " + e.getMessage());
        }
    }

    @Override
    public synchronized boolean isExpired() {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return true;
            }

            StorageWrapper<T> wrapper = objectMapper.readValue(file,
                objectMapper.getTypeFactory().constructParametricType(StorageWrapper.class, valueType));

            long age = System.currentTimeMillis() - wrapper.timestamp;
            return age > expirationMillis;
        } catch (IOException e) {
            return true;
        }
    }
    
    @Override
    public boolean isWritable() {
        return true;
    }

    private static class StorageWrapper<T> {
        public T value;
        public long timestamp;

        public StorageWrapper() {
        }

        public StorageWrapper(T value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }
    }
}

