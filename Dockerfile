# ---- 1단계: 빌드 ----
# Gradle 프로젝트 기준. Maven이면 아래 주석 참고.
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# 의존성 파일을 먼저 복사해서 소스만 바뀌었을 때 의존성 레이어 캐시를 재사용
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# Maven이면 위 내용 대신:
# COPY mvnw pom.xml ./
# COPY .mvn .mvn
# RUN ./mvnw dependency:go-offline
# COPY src src
# RUN ./mvnw package -DskipTests

# ---- 2단계: 실행 ----
# JDK가 아닌 JRE만 넣어서 이미지 크기를 줄임
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar app.jar
# Maven이면: COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
