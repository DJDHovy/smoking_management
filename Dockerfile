# === 빌드 단계 ===
FROM gradle:8.8-jdk17-alpine AS builder
WORKDIR /app
COPY . .
# wrapper가 있으면 wrapper로, 없으면 gradle로 빌드 (테스트 제외는 선택)
RUN [ -f ./gradlew ] && chmod +x ./gradlew && ./gradlew clean bootJar -x test --no-daemon \
    || gradle clean bootJar -x test --no-daemon

# === 런타임 단계 ===
FROM eclipse-temurin:17-jre
WORKDIR /app

# 컨테이너 기본값 (K8s에서 덮어씀)
ENV SPRING_PROFILES_ACTIVE=k8s \
    SERVER_PORT=8080

# 빌드된 JAR 복사
COPY --from=builder /app/build/libs/*.jar app.jar

EXPOSE 8080

# 💡 SPRING_PROFILES_ACTIVE 우선 사용 + server.port도 ENV 반영
ENTRYPOINT ["sh","-c","java -Dserver.port=${SERVER_PORT:-8080} -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-k8s} -jar app.jar"]