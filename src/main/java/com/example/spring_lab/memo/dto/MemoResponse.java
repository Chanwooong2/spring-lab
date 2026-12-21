package com.example.spring_lab.memo.dto;

import com.example.spring_lab.memo.Memo;

public record MemoResponse(Long id, String content, String categoryName) {
    public static MemoResponse from(Memo memo) {
        return new MemoResponse(
            memo.getId(), 
            memo.getContent(), 
            memo.getCategory() != null ? memo.getCategory().getName() : null);
    }
    
}
