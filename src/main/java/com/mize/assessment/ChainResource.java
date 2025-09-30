package com.mize.assessment;

import com.mize.assessment.storage.Storage;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ChainResource<T> {

    private final List<Storage<T>> storageChain;

    public ChainResource(List<Storage<T>> storageChain) {
        if (storageChain == null || storageChain.isEmpty()) {
            throw new IllegalArgumentException("Storage chain cannot be null or empty");
        }
        this.storageChain = storageChain;
    }

    public CompletableFuture<T> GetValue() {
        return CompletableFuture.supplyAsync(() -> {
            T value = null;
            int foundAtIndex = -1;

            for (int i = 0; i < storageChain.size(); i++) {
                Storage<T> storage = storageChain.get(i);

                if (!storage.isExpired()) {
                    value = storage.get();
                    if (value != null) {
                        foundAtIndex = i;
                        break;
                    }
                }
            }

            if (value == null) {
                throw new RuntimeException("Failed to retrieve value from any storage in the chain");
            }

            if (foundAtIndex > 0) {
                for (int i = foundAtIndex - 1; i >= 0; i--) {
                    Storage<T> storage = storageChain.get(i);
                    if (storage.isWritable()) {
                        storage.set(value);
                    }
                }
            }

            return value;
        });
    }

    public T getValueSync() {
        return GetValue().join();
    }
}

