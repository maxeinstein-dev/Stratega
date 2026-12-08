# O estagio de build roda na arquitetura de quem compila (o .jar nao depende de CPU):
# um build para outra plataforma nao passa o Maven por emulador.
FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src
RUN chmod +x ./mvnw
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/target/Stratega-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
# JAVA_OPTS permite limitar a memoria por ambiente, ex.: -Xmx256m -XX:MaxMetaspaceSize=128m
ENV JAVA_OPTS=""
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
