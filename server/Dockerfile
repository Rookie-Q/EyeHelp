FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew gradlew
COPY gradle gradle
COPY server server
RUN chmod +x gradlew && ./gradlew -p server bootJar --no-daemon

FROM eclipse-temurin:25-jre
WORKDIR /app
# 头像落盘目录（EYEHELP_AVATAR_DIR），由 infra/docker-compose.yml 挂载卷持久化
RUN mkdir -p /app/data/avatars
COPY --from=build /workspace/server/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
