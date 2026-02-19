# Imagen base oficial y mantenida de Eclipse Temurin con JDK para compilar
FROM eclipse-temurin:17-jdk-jammy AS builder

WORKDIR /app

# Copiar archivos de Maven
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Dar permisos de ejecución al wrapper de Maven
RUN chmod +x mvnw

# Descargar dependencias (aprovecha caché)
RUN ./mvnw dependency:go-offline -B

# Copiar el código fuente
COPY src src

# Compilar la aplicación y generar el JAR
RUN ./mvnw package -DskipTests

# Segunda etapa: imagen más ligera solo para ejecutar
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

# Crear usuario no-root
RUN addgroup --system --gid 1001 appuser && \
    adduser --system --uid 1001 --gid 1001 appuser

# Copiar el JAR desde la etapa builder
COPY --from=builder /app/target/*.jar app.jar

# Cambiar al usuario no-root
USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]