package com.example.spring_lab.memo;

import java.util.List;
import org.springframework.web.bind.annotation.*;

import com.example.spring_lab.memo.dto.MemoRequest;
import com.example.spring_lab.memo.dto.MemoResponse;


@RestController
public class MemoController {
    // private final MemoRepository memoRepository;
    private final MemoService memoService;

    // public MemoController(MemoRepository memoRepository) {
    //     this.memoRepository = memoRepository;
    // }
    public MemoController(MemoService memoService) {
        this.memoService = memoService;
    }

    @PostMapping("/memos")
    public MemoResponse createMemo(@RequestBody MemoRequest request) {
        return memoService.createMemo(request);
    }

    @GetMapping("/memos")
    public List<MemoResponse> getMemos() {
        return memoService.findAll();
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
    
}
