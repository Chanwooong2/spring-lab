package com.example.spring_lab.memo.comment;

import com.example.spring_lab.common.BaseEntity;
import com.example.spring_lab.memo.Memo;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Comment extends BaseEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "memo_id")
    private Memo memo;

    protected Comment() {
    }
    public Comment(String content){
        this.content = content;
    }

    public void assignMemo(Memo memo){
        this.memo = memo;
    }
    public Long getId() {
        return id;
    }
    public String getContent() {
        return content;
    }
}
