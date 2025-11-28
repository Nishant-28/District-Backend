# === BUILD STAGE ===
FROM eclipse-temurin:21-jdk AS Bob_the_builder

WORKDIR /app

RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

COPY pom.xml .
COPY src ./src

RUN mvn -q -e -DskipTests package

# === RUNTIME STAGE ===
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=Bob_the_builder /app/target/*.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]