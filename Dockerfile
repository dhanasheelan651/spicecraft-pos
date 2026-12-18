@"
FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY src ./src
COPY web ./web
RUN mkdir -p bin && javac -d bin src/SimplePOS.java
EXPOSE 8080
CMD ["java", "-cp", "bin", "SimplePOS"]
"@ | Set-Content -Path Dockerfile -Encoding Ascii