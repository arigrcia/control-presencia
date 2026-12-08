FROM maven:3.9-eclipse-temurin-26 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q package -DskipTests dependency:copy-dependencies -DoutputDirectory=target/dependency

FROM eclipse-temurin:26-jre
WORKDIR /app
COPY --from=build /build/target/classes ./classes
COPY --from=build /build/target/dependency ./dependency
COPY docker/configuration.json ./config/configuration.json
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "config:classes:dependency/*", "software.ulpgc.attendance.attendanceservice.infrastructure.Main"]