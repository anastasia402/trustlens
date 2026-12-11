FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY .mvn .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw
RUN ./mvnw -B dependency:go-offline

COPY src src

RUN ./mvnw -B clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN groupadd --system trustlens \
    && useradd --system --gid trustlens trustlens

COPY --from=build /app/target/auth-service-*.jar app.jar

RUN chown -R trustlens:trustlens /app

USER trustlens

EXPOSE 8081

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=70.0", "-jar", "app.jar"]
