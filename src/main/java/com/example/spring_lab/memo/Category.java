package com.example.spring_lab.memo;

import com.example.spring_lab.common.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

@Entity
public class Category extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String name;

    protected Category() {
    }
    public Category(String name) {
        this.name = name;
    }
    public Long getId() {
        return id;
    }
    public String getName() {
        return name;
    }

}
