# Build stage
FROM docker.io/library/maven:3-openjdk-18 as build
WORKDIR /app
COPY src /app/src
COPY pom.xml /app
RUN mvn -f /app/pom.xml clean install

# Package stage
FROM openjdk:18
COPY --from=build /app/target/Backend-0.0.1-SNAPSHOT.jar /usr/local/lib/Backend-0.0.1-SNAPSHOT.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/usr/local/lib/Backend-0.0.1-SNAPSHOT.jar"]
