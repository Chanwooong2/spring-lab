# spring-lab

Spring Boot 프로젝트 하나에 Docker → JPA → Redis를 차례로 얹어 보는 실습 저장소입니다.

- Spring Boot 4.2 / Java 17 / Gradle Kotlin DSL
- PostgreSQL 18, Redis 7 (Docker Compose)

## 실행

```bash
cp .env.example .env   # 값 채우기
docker compose up --build
```

```http
### 메모 생성 (categoryId는 있는 카테고리로)
POST http://localhost:8080/memos
Content-Type: application/json

{ "content": "hello", "categoryId": 1 }

### 메모 상세 (캐시 적용)
GET http://localhost:8080/memos/1

### 카테고리별 메모 수 (캐시 + 분산 락)
GET http://localhost:8080/countByCategory
```

## 단계별 기록

| 단계 | 내용 | 결과 |
|---|---|---|
| 1. Docker | 멀티 스테이지 Dockerfile(JDK 빌드 → JRE 실행) + Compose(앱 + PostgreSQL) | 이미지 전송 크기 426MB → 128MB (약 70% 감소) |
| 2. JPA | 연관관계, 페이징, 통계 쿼리, N+1 해결 | N+1 재현(쿼리 11번) 후 fetch join·batch size 적용 |
| 3. Redis | 조회 캐싱, 분산 락 | 통계 조회 136ms → 캐시 적중 시 4.8ms, 동시 요청 50개의 DB 조회 33번 → 1번 |

## 기술 선택 이유와 트레이드오프

### 멀티 스테이지 빌드

| 방식 | 디스크 용량 | 전송 크기 | 이미지 안의 /app |
|---|---|---|---|
| 싱글 스테이지 (JDK) | 1.19GB | 426MB | src, build, gradle, gradlew, app.jar |
| 멀티 스테이지 (JRE) | 466MB | 128MB | app.jar |

- Docker 안에서 빌드해서 어느 환경에서든 같은 결과를 얻고, 최종 이미지에는 실행에 필요한 JRE와 jar만 남김
- 빌드 도구와 소스 코드가 없어 배포가 빠르고 보안상 안전함
- 트레이드오프: Dockerfile이 조금 길어짐. 빌드 설정 파일을 소스보다 먼저 복사해 레이어 캐시를 활용

### 설정 주입

- DB 접속 정보는 이미지에 넣지 않고 Compose 환경 변수(`.env`)로 주입
- 같은 이미지를 로컬(`localhost`)과 컨테이너(`db`) 환경에서 그대로 사용

### 통계 조회 캐시

- 카테고리별 메모 수는 매번 전체 메모를 집계하지만 자주 바뀌지 않아도 되는 값이라 1분간 캐시

| | 응답 시간 (중앙값) |
|---|---|
| 캐시 없음 | 136ms |
| 캐시 적중 | 4.8ms |

- 측정 조건: 메모 100만 건, 로컬 PC, 순차 요청 20회 중 앞 5회 제외
- 트레이드오프: 최대 1분간 옛 값이 보일 수 있음. 메모를 생성하면 캐시를 바로 지움

### 캐시 스탬피드와 분산 락

- 캐시가 비는 순간 동시에 들어온 요청이 모두 DB로 가는 문제를 재현하고, Redis 락으로 한 요청만 조회하게 함

| 동시 요청 50개 | 락 적용 전 | 락 적용 후 |
|---|---|---|
| DB 조회 횟수 | 33번 | 1번 |
| 응답 시간 중앙값 | 1.95초 | 0.27초 |
| 가장 느린 응답 | 3.0초 | 0.27초 |

- 측정 조건: 메모 100만 건, 로컬 PC, 캐시를 비운 직후
- `synchronized` 대신 Redis 락을 쓴 이유: 서버가 여러 대여도 동작하게 하려고
- 트레이드오프: 기다리는 요청이 스레드를 차지하고, Redis 장애에 대한 대비가 추가로 필요함

## 트러블슈팅

### 오래된 JDBC 드라이버의 SCRAM 인증 실패 (사전 실습에서 경험)
- **문제**: 레거시 war + PostgreSQL 18에서 `The authentication type 10 is not supported`
- **원인**: 42.2.0 미만 PostgreSQL JDBC 드라이버가 SCRAM-SHA-256 미지원 (오류 메시지는 pg_hba를 가리켰음)
- **해결/비교**: 이 프로젝트는 Spring Boot 의존성 관리가 최신 드라이버를 넣어 줘서 발생하지 않음
