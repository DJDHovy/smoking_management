# === builder ===
FROM gradle:8.8-jdk17 AS builder
WORKDIR /app

# 의존성 캐시 최적화
COPY build.gradle settings.gradle ./
RUN gradle --version
# 일부 플러그인이 없으면 실패할 수 있어도 캐시 이득은 남기도록 처리
RUN gradle dependencies --no-daemon || true

# 소스 복사 후 빌드
COPY src ./src
RUN gradle clean bootJar -x test --no-daemon

# === runner ===
FROM eclipse-temurin:17-jre
WORKDIR /app

ENV SPRING_PROFILES_ACTIVE=k8s \
    SERVER_PORT=8080

COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh","-c","java -Dserver.port=${SERVER_PORT:-8080} -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-k8s} -jar app.jar"]
