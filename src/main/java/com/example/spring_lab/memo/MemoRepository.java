package com.example.spring_lab.memo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemoRepository extends JpaRepository<Memo, Long> {
    List<Memo> findByCategoryId(Long categoryId);

    List<Memo> findByContentContaining(String content);

    List<Memo> findByCategoryName(String categoryName);

    List<Memo> findTop7ByOrderByIdDesc();

    long countByCategoryId(Long categoryId);

    boolean existsByContent(String content);
}
