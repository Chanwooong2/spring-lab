package com.example.spring_lab.memo;

public class MemoNotFoundException extends RuntimeException {
    public MemoNotFoundException(Long id) {
        super("Could not find memo " + id);
    }
    
}
