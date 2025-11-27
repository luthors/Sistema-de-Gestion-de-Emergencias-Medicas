# Backend - Emergency Management System

Sistema de gestión de emergencias médicas desarrollado con Spring Boot 3.2, Java 17.

## 🚀 Inicio Rápido

### Con Docker (Recomendado)

```bash
# Desde la raíz del proyecto
docker-compose up -d

# El backend estará disponible en:
# - API: http://localhost:8080/api/v1
# - Swagger: http://localhost:8080/swagger-ui.html
# - Health: http://localhost:8080/actuator/health
```

### Sin Docker (Desarrollo Local)

```bash
# Requisitos:
# - Java 17+
# - Maven 3.8+
# - MySQL 8.0+ corriendo
# - Redis 7+ corriendo

# Compilar
mvn clean install

# Ejecutar
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## 📁 Estructura del Proyecto

```
backend/
├── src/
│   ├── main/
│   │   ├── java/com/emergency/system/
│   │   │   ├── EmergencySystemApplication.java   # Clase principal
│   │   │   ├── config/                            # Configuraciones
│   │   │   ├── controller/                        # REST Controllers
│   │   │   ├── service/                           # Lógica de negocio
│   │   │   ├── repository/                        # Acceso a datos
│   │   │   ├── model/
│   │   │   │   ├── entity/                        # Entidades JPA
│   │   │   │   └── dto/                           # DTOs
│   │   │   ├── exception/                         # Excepciones custom
│   │   │   ├── security/                          # JWT, Auth
│   │   │   └── util/                              # Utilidades
│   │   └── resources/
│   │       ├── application.yml                    # Config principal
│   │       ├── application-dev.yml                # Config desarrollo
│   │       └── application-prod.yml               # Config producción
│   └── test/                                      # Tests
├── pom.xml                                        # Dependencias Maven
├── Dockerfile                                     # Docker para desarrollo
└── README.md                                      # Este archivo
```

## 🛠️ Tecnologías

- **Java 17** - Lenguaje de programación
- **Spring Boot 3.2** - Framework principal
- **Spring Data JPA** - Persistencia
- **Spring Security** - Seguridad
- **MySQL 8.0** - Base de datos
- **Redis 7** - Caché
- **JWT** - Autenticación
- **Lombok** - Reducción de boilerplate
- **MapStruct** - Mapeo de objetos
- **Swagger/OpenAPI** - Documentación de API

## 📝 Configuración

### Variables de Entorno

Crear archivo `.env` en la raíz del proyecto:

```env
# Database
DB_HOST=mysql
DB_PORT=3306
DB_NAME=emergency_system
DB_USER=emergency_user
DB_PASSWORD=emergency_pass

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# JWT
JWT_SECRET=your-secret-key-min-256-bits

# Application
SPRING_PROFILES_ACTIVE=dev
```

### Profiles

- **dev**: Desarrollo local con Docker
- **prod**: Producción

## 🔌 API Endpoints

### Autenticación
- `POST /api/v1/auth/register` - Registrar usuario
- `POST /api/v1/auth/login` - Iniciar sesión
- `POST /api/v1/auth/refresh` - Refrescar token
- `POST /api/v1/auth/logout` - Cerrar sesión

### Emergencias
- `GET /api/v1/emergencies` - Listar emergencias
- `POST /api/v1/emergencies` - Crear emergencia
- `GET /api/v1/emergencies/{id}` - Obtener emergencia
- `PUT /api/v1/emergencies/{id}` - Actualizar emergencia
- `DELETE /api/v1/emergencies/{id}` - Cancelar emergencia

Ver documentación completa en: http://localhost:8080/swagger-ui.html

## 🧪 Testing

```bash
# Ejecutar todos los tests
mvn test

# Ejecutar tests con cobertura
mvn test jacoco:report

# Ver reporte de cobertura
open target/site/jacoco/index.html
```

## 🐛 Debug

### IntelliJ IDEA
1. Run → Edit Configurations
2. Add New → Remote JVM Debug
3. Host: localhost, Port: 5005

### VS Code
Agregar a `.vscode/launch.json`:
```json
{
  "type": "java",
  "name": "Attach to Backend",
  "request": "attach",
  "hostName": "localhost",
  "port": 5005
}
```

## 📊 Monitoreo

- **Health Check**: http://localhost:8080/actuator/health
- **Metrics**: http://localhost:8080/actuator/metrics
- **Prometheus**: http://localhost:8080/actuator/prometheus

## 🔒 Seguridad

- Autenticación con JWT
- Autorización basada en roles (RBAC)
- Passwords hasheados con BCrypt
- CORS configurado
- Rate limiting (TODO)

## 📚 Documentación

- **JavaDoc**: Generado en `target/site/apidocs`
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs JSON**: http://localhost:8080/api-docs

## 🤝 Contribuir

Ver [CONTRIBUTING.md](../CONTRIBUTING.md) para guías de contribución.

## 📄 Licencia

Este proyecto es privado y confidencial.

---

**Equipo de Desarrollo**: @luthors, @Emaj0221, @Lazarillo777, @marvalsar
