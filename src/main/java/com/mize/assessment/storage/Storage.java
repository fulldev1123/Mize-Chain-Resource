package com.mize.assessment.storage;

public interface Storage<T> {

    T get();

    void set(T value);

    boolean isExpired();

    boolean isWritable();
}

