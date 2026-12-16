# spring-lab

Spring Boot 프로젝트 하나에 Docker → JPA → Redis를 차례로 얹어 보는 실습 저장소입니다.

- Spring Boot 4.2 / Java 17 / Gradle Kotlin DSL
- PostgreSQL 18 (Docker Compose)

## 실행

```bash
cp .env.example .env   # 값 채우기
docker compose up --build
```

```bash
curl -X POST "localhost:8080/memos?content=hello"
curl localhost:8080/memos
```

## 단계별 기록

| 단계 | 내용 | 결과 |
|---|---|---|
| 1. Docker | 멀티 스테이지 Dockerfile(JDK 빌드 → JRE 실행) + Compose(앱 + PostgreSQL) | 이미지 전송 크기 426MB → 128MB (약 70% 감소) |
| 2. JPA | MyBatis 쿼리 일부를 JPA로 전환, N+1 해결 | |
| 3. Redis | 조회 캐싱, 분산 락 | 응답 시간: 적용 전 ___ms → 적용 후 ___ms |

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

## 트러블슈팅

### 오래된 JDBC 드라이버의 SCRAM 인증 실패 (사전 실습에서 경험)
- **문제**: 레거시 war + PostgreSQL 18에서 `The authentication type 10 is not supported`
- **원인**: 42.2.0 미만 PostgreSQL JDBC 드라이버가 SCRAM-SHA-256 미지원 (오류 메시지는 pg_hba를 가리켰음)
- **해결/비교**: 이 프로젝트는 Spring Boot 의존성 관리가 최신 드라이버를 넣어 줘서 발생하지 않음
