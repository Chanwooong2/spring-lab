package com.example.spring_lab.memo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import com.example.spring_lab.memo.dto.MemoRequest;
import com.example.spring_lab.memo.dto.MemoResponse;
import com.example.spring_lab.memo.dto.MemoUpdateRequest;
import com.example.spring_lab.memo.dto.report.CategoryMemoCount;
import com.example.spring_lab.memo.dto.report.CategoryStats;
import com.example.spring_lab.memo.dto.report.DailyMemoCount;
import com.example.spring_lab.report.CategoryStatsService;





@RestController
public class MemoController {
    // private final MemoRepository memoRepository;
    private final MemoService memoService;
    private final CategoryStatsService categoryStatsService;

    // public MemoController(MemoRepository memoRepository) {
    //     this.memoRepository = memoRepository;
    // }
    public MemoController(MemoService memoService, CategoryStatsService categoryStatsService) {
        this.memoService = memoService;
        this.categoryStatsService = categoryStatsService;
    }

    @PostMapping("/memos")
    public MemoResponse createMemo(@RequestBody MemoRequest request) {
        return memoService.createMemo(request);
    }

    @GetMapping("/memos")
    public List<MemoResponse> getMemos() {
        return memoService.findAll();
    }
    @GetMapping("/memos/fetch-join")
    public List<MemoResponse> getMemosFetchJoin() {
        return memoService.findAllWithCategory();
    }
    @GetMapping("/memos/entity-graph")
    public List<MemoResponse> getMemosEntityGraph() {
        return memoService.findAllWithCategoryGraph();
    }
    @GetMapping("/find-page-with-comment")
    public Page<MemoResponse> findPageWithComments(
        @PageableDefault(size = 3, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

        return memoService.findPageWithComments(pageable);
    }
    @GetMapping("/find-page-with-category")
    public Page<MemoResponse> findPageWithCategory(
        @PageableDefault(size = 3, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

        return memoService.findPageWithCategory(pageable);
    }

    // @GetMapping("/owner-mistake")
    // public String getOwnerMistake() {
    //     return memoService.ownerMistake();
    // }

    // @GetMapping("/owner-mistake-solution")
    // public String getOwnerMistakeSolution() {
    //     return memoService.ownerMistakeSolution();
    // }

    @GetMapping("/memos-by-category/{id}")
    public List<MemoResponse> getMemosByCategory(@PathVariable("id") Long id) {
        return memoService.findMemosByCategory(id);
    }
    
    @GetMapping("/memos-test-method/{value}")
    public List<MemoResponse> memoTestMethod(@PathVariable("value") String value) {
        // return memoService.findByCategoryName(value);
        System.out.println(memoService.countByCategoryId(2L));
        System.out.println(memoService.existsByContent("test"));
        // return memoService.findByContentContaining(value);
        return memoService.findTop7ByOrderByIdDesc();
    }
    

    @GetMapping("/categories/{id}/memos")
    public Page<MemoResponse> page(
        @PathVariable("id") Long id, 
        @PageableDefault(size = 3, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {

        return memoService.findPage(id, pageable);
    }

    @GetMapping("/countByCategory")
    public CategoryStats countByCategory() throws InterruptedException {
        // return memoService.countByCategory();
        return categoryStatsService.get();
    }

    @GetMapping("countByDay")
    public List<DailyMemoCount> countByDay() {
        return memoService.countByDay();
    }

    @GetMapping("/memos/{id}")
    public MemoResponse getMemo(@PathVariable("id") Long id) {
        return memoService.findById(id);
    }

    @PatchMapping("/memos/{id}")
    public void updateMemo(@PathVariable("id") Long id, @RequestBody MemoUpdateRequest request){
        memoService.updateMemo(id, request);
    }
    
    
}
