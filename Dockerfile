FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY src ./src
RUN mkdir -p out && javac -d out $(find src/main/java -name '*.java')
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/out ./out
ENTRYPOINT ["java", "-cp", "/app/out"]
