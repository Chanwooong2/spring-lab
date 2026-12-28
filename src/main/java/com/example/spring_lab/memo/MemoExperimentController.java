package com.example.spring_lab.memo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/experiments")
public class MemoExperimentController {

    private final MemoExperimentService service;

    public MemoExperimentController(MemoExperimentService service) {
        this.service = service;
    }

    @GetMapping("/cache/{id}")
    public String cache(@PathVariable("id") Long id) {
        return service.firstLevelCache(id);
    }

    @PostMapping("/dirty/{id}")
    public void dirty(@PathVariable("id") Long id, @RequestParam("content") String content) {
        service.dirtyChecking(id, content);
    }

    @PostMapping("/write-behind")
    public void writeBehind() {
        service.writeBehind();
    }

    @PostMapping("/no-tx/{id}")
    public void noTx(@PathVariable("id") Long id, @RequestParam("content") String content) {
        service.noTransaction(id, content);
    }

    @PostMapping("/read-only/{id}")
    public void readOnly(@PathVariable("id") Long id, @RequestParam("content") String content) {
        service.readOnlyChange(id, content);
    }

    @PostMapping("/copy-memo/{id}")
    public void copyMemo(@PathVariable("id") Long id) {
        service.copyMemo(id);
    }

    @GetMapping("/relation")
    public String relation() {
        return service.relation();
    }
    @PostMapping("/lazyLoading/{id}")
    public void lazyLoading(@PathVariable("id") Long id) {
        service.lazyLoading(id);
    }

    @GetMapping("/proxy/{id}")
    public String proxyCheck(@PathVariable("id") Long id) {
        return service.proxyCheck(id);
    }
    

    @GetMapping("/cascadeSaveMemo")
    public Long cascadeSaveMemo() {
        return service.cascadeSave();
    }
    @GetMapping("/removeFirstComment/{id}")
    public void removeFirstComment(@PathVariable("id") Long id) {
        service.removeFirstComment(id);
    }
    @GetMapping("/deleteMemo/{id}")
    public void deleteMemo(@PathVariable("id") Long id) {
        service.deleteMemo(id);
    }

    @GetMapping("/make-test-data")
    public void makeTestData() {
        service.seedForNPlusOne();
    }

    @GetMapping("/make-test-data-reply")
    public void makeTestDataReply() {
        service.addReplyForBatchSize();
    }

    @GetMapping("/addMillionMemos")
    public void addMillionMemos() {
        service.addMemo();
    }
    
    
}
