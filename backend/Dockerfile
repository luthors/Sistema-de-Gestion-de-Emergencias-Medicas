# Backend Dockerfile - Development
# Emergency Management System
# 
# Este Dockerfile está optimizado para desarrollo con hot reload
# usando Spring Boot DevTools

FROM eclipse-temurin:17-jdk-alpine

# Metadata
LABEL maintainer="Emergency System Team"
LABEL description="Backend del Sistema de Gestión de Emergencias Médicas"
LABEL version="1.0.0"

# Instalar Maven
RUN apk add --no-cache maven

# Directorio de trabajo
WORKDIR /app

# Copiar archivos de configuración de Maven primero (para cachear dependencias)
COPY pom.xml .

# Descargar dependencias (se cachea si pom.xml no cambia)
RUN mvn dependency:go-offline -B

# Copiar código fuente
COPY src ./src

# Exponer puerto de la aplicación
EXPOSE 8080

# Exponer puerto de debug remoto
EXPOSE 5005

# Comando para desarrollo con hot reload y debug remoto
CMD ["mvn", "spring-boot:run", \
     "-Dspring-boot.run.profiles=dev", \
     "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"]
