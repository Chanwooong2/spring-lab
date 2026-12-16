package com.example.spring_lab.memo;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
public class MemoController {
    private final MemoRepository memoRepository;

    public MemoController(MemoRepository memoRepository) {
        this.memoRepository = memoRepository;
    }

    @PostMapping("/memos")
    public Memo createMemo(@RequestParam String content) {
        Memo memo = new Memo(content);
        return memoRepository.save(memo);
    }

    @GetMapping("/memos")
    public List<Memo> getMemos() {
        return memoRepository.findAll();
    }
}
