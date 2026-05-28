FROM maven:3.9.6-eclipse-temurin-21-jammy AS build
WORKDIR /app

COPY .mvn/ .mvn
COPY mvnw ./
RUN chmod +x mvnw

COPY pom.xml ./pom.xml

RUN ./mvnw dependency:go-offline -B

COPY src ./src

RUN ./mvnw clean package -DskipTests -Dcheckstyle.skip

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

RUN useradd -ms /bin/bash javauser
USER javauser

COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["java", \
            "-XX:+UseContainerSupport", \
            "-XX:MaxRAMPercentage=40.0", \
            "-Dspring.profiles.active=basic", \
            "-jar", "app.jar"]

EXPOSE 8081
