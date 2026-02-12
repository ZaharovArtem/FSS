FROM maven:3.9.2-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM gcr.io/distroless/java17-debian11

WORKDIR /app

COPY --from=build /app/target/fss-0.0.1-SNAPSHOT.jar app.jar

ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"

EXPOSE 8080

ENTRYPOINT ["java","-jar","app.jar"]
