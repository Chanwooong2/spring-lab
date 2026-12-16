package com.example.spring_lab.memo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Memo {

    @Id
    @GeneratedValue
    private Long id;
    private String content;

    protected Memo() {
    }
    public Memo(String content) {
        this.content = content;
    }
    public Long getId() {
        return id;
    }
    public String getContent() {
        return content;
    }
}
