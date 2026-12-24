package com.example.spring_lab.memo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.spring_lab.memo.dto.report.CategoryMemoCount;
import com.example.spring_lab.memo.dto.report.DailyMemoCount;

public interface MemoRepository extends JpaRepository<Memo, Long> {
    List<Memo> findByCategoryId(Long categoryId);

    List<Memo> findByContentContaining(String content);

    List<Memo> findByCategoryName(String categoryName);

    List<Memo> findTop7ByOrderByIdDesc();

    long countByCategoryId(Long categoryId);

    boolean existsByContent(String content);

    Page<Memo> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("""
            select new com.example.spring_lab.memo.dto.report.CategoryMemoCount(c.name, count(m))
            from Memo m join m.category c
            group by c.name
            order by count(m) desc
            """)
            //join 의 on 절은 jpa가 알아서 생성해준다고 함
    List<CategoryMemoCount> countByCategory();

    @Query(value = """
            select cast(created_at as date) as day, count(*) as cnt
            from memo
            where created_at is not null
            group by 1
            order by 1
            """, nativeQuery = true)
    List<DailyMemoCount> countByDay();

    @Query("select m from Memo m join fetch m.category")
    List<Memo> findAllWithCategory();

    @EntityGraph(attributePaths = "category")
    @Query("select m from Memo m")
    List<Memo> findAllWithCategoryGraph();

    @Query(value = "select m from Memo m join fetch m.comments",
    countQuery = "select count(m) from Memo m")
    Page<Memo> findPageWithComments(Pageable pageable);

    @Query(value = "select m from Memo m left join fetch m.category",
    countQuery = "select count(m) from Memo m")
    Page<Memo> findPageWithCategory(Pageable pageable);

}
