
# ========================================
# Etapa 1: Compilacion
# ========================================
FROM eclipse-temurin:25-jdk-noble AS build

WORKDIR /build

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

RUN ./mvnw -B dependency:go-offline

COPY src/ src/

RUN ./mvnw -B clean package -DskipTests

# ========================================
# Etapa 2: Ejecucion
# ========================================
FROM eclipse-temurin:25-jre-noble AS runtime

WORKDIR /app

RUN groupadd --system stockflow && \
    useradd --system --gid stockflow --no-create-home stockflow

COPY --from=build --chown=stockflow:stockflow \
    /build/target/stockflow-0.0.1-SNAPSHOT.jar \
    /app/stockflow.jar

USER stockflow

ENV PORT=8091

EXPOSE 8091

ENTRYPOINT ["java", "-jar", "/app/stockflow.jar"]
