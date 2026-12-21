package com.example.spring_lab.memo;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Memo {

    @Id
    @GeneratedValue
    private Long id;
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    protected Memo() {
    }
    public Memo(String content) {
        this.content = content;
    }
    public Memo(String content, Category category) {
        this.content = content;
        this.category = category;
    }
    public Long getId() {
        return id;
    }
    public String getContent() {
        return content;
    }
    public void changeContent(String content) {
        this.content = content;
    }

    public Category getCategory() {
        return category;
    }

    public void changeCategory(Category category) {
        this.category = category;
    }
}
