# spring-lab

Spring Boot 프로젝트 하나에 Docker → JPA → Redis를 차례로 얹어 보는 실습 저장소입니다.

## 실행

```bash
docker compose up --build
```

## 단계별 기록

| 단계 | 내용 | 결과 |
|---|---|---|
| 1. Docker | Dockerfile(멀티 스테이지) + Compose(앱 + PostgreSQL) | |
| 2. JPA | MyBatis 쿼리 일부를 JPA로 전환, N+1 해결 | |
| 3. Redis | 조회 캐싱, 분산 락 | 응답 시간: 적용 전 ___ms → 적용 후 ___ms |

## 기술 선택 이유와 트레이드오프

- 

## 트러블슈팅

### 문제 제목
- **문제**: 
- **원인**: 
- **해결**: 
