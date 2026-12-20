# ==========================================
# 1. Etapa de compilación (Maven + JDK 21)
# ==========================================
FROM eclipse-temurin:21-jdk AS builder
WORKDIR /workspace

# Copiamos primero el wrapper de Maven y pom.xml para aprovechar la caché de capas
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# Copiamos el código fuente y recursos (incluye src/main/resources/libros.csv)
COPY src ./src

# Empaquetamos el JAR (puedes quitar -DskipTests si quieres correr tests en el build)
RUN ./mvnw clean package -DskipTests -B

# ==========================================
# 2. Etapa de ejecución (JRE 21 ligero)
# ==========================================
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

# Creamos un usuario sin privilegios por buena práctica
RUN addgroup --system spring && adduser --system spring --ingroup spring
USER spring:spring

# Copiamos el ejecutable generado desde la etapa anterior
COPY --from=builder /workspace/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]