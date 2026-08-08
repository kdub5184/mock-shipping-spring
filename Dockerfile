FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src src
RUN mvn -q test package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /src/target/mock-shipping-spring-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
HEALTHCHECK --interval=3s --timeout=2s --retries=15 CMD bash -c 'exec 3<>/dev/tcp/127.0.0.1/8080; printf "GET /health HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n\r\n" >&3; grep -q UP <&3' || exit 1
ENTRYPOINT ["java","-jar","/app/app.jar"]
