# =====================================================================
# UAI GLOBAL - Dockerfile Multi-Stage (Maven + Eclipse Temurin 21 JRE)
# =====================================================================

# Etapa 1: Compilacion y empaquetado con Maven y JDK 21
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copiar POM y descargar dependencias primero (aprovecha cache de Docker)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copiar codigo fuente y construir JAR ejecutable
COPY src ./src
RUN mvn clean package -DskipTests -B

# Etapa 2: Imagen liviana de ejecucion con Eclipse Temurin 21 JRE Alpine
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Usuario no-root por seguridad
RUN addgroup -S uai && adduser -S uai -G uai
RUN mkdir -p /app/uploads/expedientes && chown -R uai:uai /app
USER uai

# Copiar JAR generado desde la etapa de compilacion
COPY --from=build /app/target/uai-global-*.jar /app/app.jar

# Render inyecta PORT dinamicamente; perfil prod activado por defecto (Supabase PostgreSQL)
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=prod
ENV JAVA_OPTS="-Dfile.encoding=UTF-8 -XX:MaxRAMPercentage=75.0"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=$PORT -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod} -jar /app/app.jar"]
