FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY src ./src
COPY web ./web

RUN mkdir out && javac -encoding UTF-8 -d out src/*.java

EXPOSE 10000

CMD ["java", "-Duser.timezone=America/Sao_Paulo", "-cp", "out", "Main"]