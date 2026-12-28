package com.example.spring_lab.memo;

import java.util.List;

import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import com.example.spring_lab.exception.MemoNotFoundException;
import com.example.spring_lab.memo.comment.Comment;

@Service
public class MemoExperimentService {

    private final MemoRepository memoRepository;
    private final CategoryRepository categoryRepository;

    public MemoExperimentService(MemoRepository memoRepository, CategoryRepository categoryRepository) {
        this.memoRepository = memoRepository;
        this.categoryRepository = categoryRepository;
    }

    // Test 1: 1차 캐시 + 동일성 보장
    @Transactional(readOnly = true)
    public String firstLevelCache(Long id) {
        System.out.println("1st called");
        Memo a = memoRepository.findById(id).orElseThrow();
        System.out.println("2nd called");
        Memo b = memoRepository.findById(id).orElseThrow();

        return "a == b : " + (a == b);
    }

    // Test 2: 변경 감지
    @Transactional
    public void dirtyChecking(Long id, String content) {
        Memo memo = memoRepository.findById(id).orElseThrow(() -> new MemoNotFoundException(id));
        System.out.println(" ==== 값 변경 (save 호출 안 함) ====");
        memo.changeContent(content);
        System.out.println(" ==== 메서드 끝 ====");
    }

    // Test 3: 쓰기 지연
    @Transactional
    public void writeBehind() {
        System.out.println(" ==== save 1 ====");
        memoRepository.save(new Memo("Write-behind-1"));
        System.out.println(" ==== save 2 ====");
        memoRepository.save(new Memo("Write-behind-2"));
        System.out.println(" ==== 메서드 끝 ====");
    }

    // Test 4: 트랜잭션 없이 변경
    public void noTransaction(Long id, String content) {
        Memo memo = memoRepository.findById(id).orElseThrow();
        memo.changeContent(content);
        System.out.println(" ==== 메서드 끝(트랜잭션 없음) ====");
    }

    // Test 5: 읽기 전용 트랜잭션에서 변경
    @Transactional(readOnly = true)
    public void readOnlyChange(Long id, String content) {
        Memo memo = memoRepository.findById(id).orElseThrow();
        memo.changeContent(content);
        System.out.println(" ==== 메서드 끝(읽기 전용 트랜잭션) ====");
    }

    @Transactional
    public void copyMemo(Long id) {
        memoRepository.save(new Memo("Copy Memo !"));
        try {
            Memo memo = memoRepository.findById(id).orElseThrow(() -> new MemoNotFoundException(id));
        } catch (MemoNotFoundException e) {
            System.out.println(e.getMessage() + " => 로그만 찍고 끝 -> 저장이 됐을 껄? 제대로 메서드가 끝났으니");
        }
    }

    @Transactional
    public String relation() {
        Category category = new Category("Study");
        categoryRepository.save(category);
        Memo memo = memoRepository.save(new Memo("JPA 연관 관계", category));
        return memo.getCategory().getName();
    }

    @Transactional(readOnly = true)
    public String lazyLoading(Long memoId) {
        System.out.println(" ==== 메모 조회 ====");
        Memo memo = memoRepository.findById(memoId).orElseThrow();
        System.out.println(" ==== 카테고리 이름 사용 ====");
        return memo.getCategory().getName();
    }

    @Transactional(readOnly = true)
    public String proxyCheck(Long memoId) {
        Memo memo = memoRepository.findById(memoId).orElseThrow();
        Category category = memo.getCategory();

        System.out.println(" ==== 클래스: " + category.getClass().getSimpleName() + " ====");
        System.out.println(" ==== 초기화 여부: " + Hibernate.isInitialized(category) + " ====");

        System.out.println(" ==== getId() 호출 ====");
        Long id = category.getId();
        System.out.println(" ==== 초기화 여부: " + Hibernate.isInitialized(category) + " ====");

        System.out.println(" ==== getName() 호출 ====");
        String name = category.getName();
        System.out.println(" ==== 초기화 여부: " + Hibernate.isInitialized(category) + " ====");

        return name;
    }

    // 테스트 1: 부모만 저장
    @Transactional
    public Long cascadeSave() {
        Memo memo = new Memo("댓글 테스트");
        memo.addComment(new Comment("댓글 1"));
        memo.addComment(new Comment("댓글 2"));
        memoRepository.save(memo);
        return memo.getId();
    }

    // 테스트 2: 컬렉션에서 하나 빼기
    @Transactional
    public void removeFirstComment(Long memoId) {
        Memo memo = memoRepository.findById(memoId).orElseThrow();
        memo.removeComment(memo.getComments().get(0));
    }

    // 테스트 3: 부모 삭제
    @Transactional
    public void deleteMemo(Long memoId) {
        Memo memo = memoRepository.findById(memoId).orElseThrow();
        memoRepository.delete(memo);
    }

    // N+1 테스트
    @Transactional
    public void seedForNPlusOne() {
        for (int i = 1; i <= 10; i++) {
            Category category = categoryRepository.save(new Category("카테고리" + i));
            for (int j = 1; j <= 3; j++) {
                Memo memo = new Memo("메모" + i + "-" + j);
                memo.changeCategory(category);
                memoRepository.save(memo);
            }
        }
    }

    // N+1 테스트
    @Transactional
    public void addReplyForBatchSize() {
        List<Memo> memos = memoRepository.findAll();
        // memos.forEach(memo -> {
        // for(int j = 1; j <= 3; j++){
        // Comment comment = new Comment("댓글" + i + "-" + j);
        // memo.addComment(comment);
        // // memoRepository.save(memo);
        // }
        // });
        for (Memo memo : memos) {
            for (int i = 1; i <= 3; i++) {
                Comment comment = new Comment("메모id:" + memo.getId() + " 댓글" + i);
                memo.addComment(comment);
                // memoRepository.save(memo);
            }
        }
        ;
    }

    // 캐시 응답 시간 측정 TEST
    @Transactional
    public void addMemo(){
        for(int i = 0; i < 1000000; i++){
            Memo memo = new Memo("테스트메모" + i);
            memo.changeCategory(categoryRepository.getById(1L));
            memoRepository.save(memo);
        }
    }
}
