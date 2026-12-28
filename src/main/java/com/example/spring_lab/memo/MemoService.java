package com.example.spring_lab.memo;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.spring_lab.exception.MemoNotFoundException;
import com.example.spring_lab.memo.dto.MemoRequest;
import com.example.spring_lab.memo.dto.MemoResponse;
import com.example.spring_lab.memo.dto.MemoUpdateRequest;
import com.example.spring_lab.memo.dto.report.CategoryMemoCount;
import com.example.spring_lab.memo.dto.report.CategoryStats;
import com.example.spring_lab.memo.dto.report.DailyMemoCount;

@Service
public class MemoService {
    private final CategoryRepository categoryRepository;
    private final MemoRepository memoRepository;

    public MemoService(MemoRepository memoRepository, CategoryRepository categoryRepository) {
        this.memoRepository = memoRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<MemoResponse> findAll() {
        return memoRepository.findAll().stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MemoResponse> findAllWithCategory() {
        return memoRepository.findAllWithCategory().stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MemoResponse> findAllWithCategoryGraph() {
        return memoRepository.findAllWithCategoryGraph().stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional
    public Page<MemoResponse> findPageWithComments(Pageable pageable) {
        return memoRepository.findPageWithComments(pageable).map(MemoResponse::from);
    }

    @Transactional
    public Page<MemoResponse> findPageWithCategory(Pageable pageable) {
        return memoRepository.findPageWithCategory(pageable).map(MemoResponse::from);
    }

    @Transactional(readOnly = true)
    public List<MemoResponse> findMemosByCategory(Long categoryId) {
        return memoRepository.findByCategoryId(categoryId).stream()
                .map(MemoResponse::from)
                .toList();
    }

    // @Transactional
    // public String ownerMistake(){
    // Category category = new Category("Mistake Test");
    // categoryRepository.save(category);

    // Memo memo = new Memo("주인이 아닌쪽에만 추가");
    // memoRepository.save(memo);

    // category.getMemos().add(memo);

    // return "memoId=" + memo.getId();
    // }

    // @Transactional
    // public String ownerMistakeSolution(){
    // Category category = new Category("Mistake Test2");
    // categoryRepository.save(category);

    // Memo memo = new Memo("주인이 아닌쪽에만 추가 + 연관관계 편의 메서드 사용");
    // memo.changeCategory(category);
    // memoRepository.save(memo);

    // category.getMemos().add(memo);

    // return "memoId=" + memo.getId();
    // }

    @Transactional
    public List<MemoResponse> findByContentContaining(String content) {
        return memoRepository.findByContentContaining(content).stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional
    public List<MemoResponse> findByCategoryName(String categoryName) {
        return memoRepository.findByCategoryName(categoryName).stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional
    public List<MemoResponse> findTop7ByOrderByIdDesc() {
        return memoRepository.findTop7ByOrderByIdDesc().stream()
                .map(MemoResponse::from)
                .toList();
    }

    @Transactional
    public long countByCategoryId(Long categoryId) {
        return memoRepository.countByCategoryId(categoryId);
    }

    @Transactional
    public boolean existsByContent(String content) {
        return memoRepository.existsByContent(content);
    }

    @CacheEvict(cacheNames = "categoryStats", key = "'all'")
    @Transactional
    public MemoResponse createMemo(MemoRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + request.categoryId()));
        Memo memo = new Memo(request.content(), category);
        return MemoResponse.from(memoRepository.save(memo));
    }

    @Transactional
    public Page<MemoResponse> findPage(Long categoryId, Pageable pageable) {
        return memoRepository.findByCategoryId(categoryId, pageable).map(MemoResponse::from);
    }

    // @Transactional
    // public List<CategoryMemoCount> countByCategory() {
    // return memoRepository.countByCategory();
    // }

    @Transactional
    public List<DailyMemoCount> countByDay() {
        return memoRepository.countByDay();
    }

    @Cacheable(cacheNames = "memo", key = "#p0")
    @Transactional(readOnly = true)
    public MemoResponse findById(Long id) {
        return memoRepository.findById(id)
                .map(MemoResponse::from)
                .orElseThrow(() -> new MemoNotFoundException(id));
    }

    @CacheEvict(cacheNames = "memo", key = "#p0")
    @Transactional
    public void updateMemo(Long id, MemoUpdateRequest request) {
        Memo memo = memoRepository.findById(id).orElseThrow(() -> new MemoNotFoundException(id));

        memo.changeContent(request.content());
    }

    // MemoService
    @Cacheable(cacheNames = "categoryStats", key = "'all'")
    @Transactional(readOnly = true)
    public CategoryStats countByCategory() {
        System.out.println(">>> DB 조회: " + Thread.currentThread().getName());
        return new CategoryStats(memoRepository.countByCategory());
    }

}
