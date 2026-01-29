FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /workspace

COPY springboot-client/pom.xml springboot-client/pom.xml
COPY proto proto

RUN mvn -f springboot-client/pom.xml -DskipTests dependency:go-offline

COPY springboot-client/src springboot-client/src

RUN mvn -f springboot-client/pom.xml -DskipTests package

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /workspace/springboot-client/target/grpc-demo-client-0.0.1-SNAPSHOT.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
