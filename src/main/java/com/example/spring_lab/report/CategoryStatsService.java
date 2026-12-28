package com.example.spring_lab.report;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import com.example.spring_lab.memo.MemoRepository;
import com.example.spring_lab.memo.dto.report.CategoryStats;

@Service
public class CategoryStatsService {
    private static final String LOCK_KEY = "lock:categoryStats";
    private static final RedisScript<Long> UNLOCK = new DefaultRedisScript<>("""
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            end
            return 0
            """, Long.class);

    private final MemoRepository memoRepository;
    private final StringRedisTemplate redis;
    private final Cache cache;

    public CategoryStatsService(MemoRepository memoRepository, StringRedisTemplate redis, CacheManager cacheManager) {
        this.memoRepository = memoRepository;
        this.redis = redis;
        this.cache = cacheManager.getCache("categoryStats");
    }

    public CategoryStats get() throws InterruptedException {
        for (int i = 0; i < 60; i++) { // 최대 약 3초 대기
            CategoryStats cached = cache.get("all", CategoryStats.class);
            if (cached != null)
                return cached;

            String token = UUID.randomUUID().toString();
            if (Boolean.TRUE.equals(redis.opsForValue()
                    .setIfAbsent(LOCK_KEY, token, Duration.ofSeconds(5)))) {
                try {
                    cached = cache.get("all", CategoryStats.class); // 다시 확인
                    if (cached != null)
                        return cached;

                    CategoryStats stats = load();
                    cache.putIfAbsent("all", stats);
                    return stats;
                } finally {
                    redis.execute(UNLOCK, List.of(LOCK_KEY), token);
                }
            }
            Thread.sleep(50);
        }
        return load(); // 끝내 못 받으면 직접 조회
    }

    private CategoryStats load() {
        System.out.println(">>> DB 조회: " + Thread.currentThread().getName());
        return new CategoryStats(memoRepository.countByCategory());
    }
}
