# ---------- Estágio 1: compila o projeto com Maven + JDK 21 ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copia só o pom primeiro: o download das dependências fica em cache
# e só é refeito quando o pom.xml muda.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q clean package -DskipTests

# ---------- Estágio 2: imagem final, só com o JRE ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Roda como usuário sem privilégios
RUN useradd --system --no-create-home hermes
USER hermes

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
