package com.example.spring_lab.memo;

import java.util.ArrayList;
import java.util.List;

import com.example.spring_lab.common.BaseEntity;
import com.example.spring_lab.memo.comment.Comment;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Memo extends BaseEntity {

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

    

    @OneToMany(mappedBy = "memo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    public List<Comment> getComments() {
        return comments;
    }

    public void addComment(Comment comment) {
        comments.add(comment);
        comment.assignMemo(this);
    }

    public void removeComment(Comment comment) {
        comments.remove(comment);
    }
}
