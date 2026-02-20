FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY . .
RUN mvn -q -Dmaven.test.skip=true package -pl replay-control-plane -am

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/replay-control-plane/target/replay-control-plane-1.0.0-SNAPSHOT.jar app.jar
ENV JAVA_OPTS=""
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]

