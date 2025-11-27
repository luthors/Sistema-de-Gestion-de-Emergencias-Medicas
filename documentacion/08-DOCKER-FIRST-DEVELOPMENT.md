# Enfoque de Desarrollo Docker-First
## Sistema de Gestión de Emergencias Médicas

### 🐳 Filosofía Docker-First

**Principio fundamental**: Todo el desarrollo se realiza dentro de contenedores Docker desde el día 1.

**Beneficios**:
- ✅ Entorno consistente entre desarrolladores
- ✅ No requiere instalación local de MySQL, Redis, etc.
- ✅ Fácil onboarding de nuevos desarrolladores
- ✅ Paridad entre desarrollo y producción
- ✅ Aislamiento de dependencias

---

## 🚀 Setup Inicial Rápido

### Prerrequisitos

Solo necesitas instalar:
1. **Docker Desktop** (incluye Docker y Docker Compose)
2. **Git**
3. **Editor de código** (VS Code recomendado)

### Primer Inicio (3 comandos)

```bash
# 1. Clonar repositorio
git clone https://github.com/luthors/Sistema-de-Gestion-de-Emergencias-Medicas.git
cd Sistema-de-Gestion-de-Emergencias-Medicas

# 2. Copiar variables de entorno
cp .env.example .env

# 3. Iniciar todo el stack
docker-compose up -d
```

**¡Listo!** El sistema completo está corriendo:
- Backend: http://localhost:8080
- Frontend: http://localhost:3000
- MySQL: localhost:3306
- Redis: localhost:6379
- RabbitMQ Management: http://localhost:15672

---

## 📁 Estructura del Proyecto

```
Sistema-de-Gestion-de-Emergencias-Medicas/
├── docker-compose.yml          # Orquestación de servicios
├── .env.example                # Template de variables
├── .env                        # Variables locales (git ignored)
├── .dockerignore              # Archivos a ignorar
│
├── backend/
│   ├── Dockerfile             # Imagen de desarrollo
│   ├── Dockerfile.prod        # Imagen de producción
│   ├── pom.xml               # Dependencias Maven
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│
├── frontend/
│   ├── Dockerfile             # Imagen de desarrollo
│   ├── Dockerfile.prod        # Imagen de producción
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── components/
│       ├── pages/
│       ├── services/
│       └── App.tsx
│
├── nginx/
│   ├── Dockerfile
│   └── nginx.conf
│
├── scripts/
│   ├── init-db.sql           # Script inicial de BD
│   └── seed-data.sql         # Datos de prueba
│
└── documentacion/
    └── ...
```

---

## 🐳 Docker Compose - Desarrollo

```yaml
version: '3.8'

services:
  # MySQL Database
  mysql:
    image: mysql:8.0
    container_name: emergency-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD:-root123}
      MYSQL_DATABASE: ${MYSQL_DATABASE:-emergency_system}
      MYSQL_USER: ${MYSQL_USER:-emergency_user}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD:-emergency_pass}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./scripts/init-db.sql:/docker-entrypoint-initdb.d/01-init.sql
      - ./scripts/seed-data.sql:/docker-entrypoint-initdb.d/02-seed.sql
    networks:
      - emergency-network
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost", "-u", "root", "-p${MYSQL_ROOT_PASSWORD:-root123}"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Redis Cache
  redis:
    image: redis:7-alpine
    container_name: emergency-redis
    restart: unless-stopped
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - emergency-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 3s
      retries: 5

  # RabbitMQ
  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: emergency-rabbitmq
    restart: unless-stopped
    environment:
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USER:-admin}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD:-admin123}
    ports:
      - "5672:5672"   # AMQP
      - "15672:15672" # Management UI
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
    networks:
      - emergency-network
    healthcheck:
      test: ["CMD", "rabbitmq-diagnostics", "ping"]
      interval: 30s
      timeout: 10s
      retries: 5

  # Backend (Spring Boot)
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: emergency-backend
    restart: unless-stopped
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/${MYSQL_DATABASE:-emergency_system}?useSSL=false&allowPublicKeyRetrieval=true
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER:-emergency_user}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD:-emergency_pass}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
      SPRING_RABBITMQ_HOST: rabbitmq
      SPRING_RABBITMQ_PORT: 5672
      SPRING_RABBITMQ_USERNAME: ${RABBITMQ_USER:-admin}
      SPRING_RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD:-admin123}
      JWT_SECRET: ${JWT_SECRET:-your-secret-key-change-in-production}
    ports:
      - "8080:8080"
    depends_on:
      mysql:
        condition: service_healthy
      redis:
        condition: service_healthy
      rabbitmq:
        condition: service_healthy
    volumes:
      # Hot reload - montar código fuente
      - ./backend/src:/app/src
      - backend_m2:/root/.m2
    networks:
      - emergency-network

  # Frontend (React + Vite)
  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile
    container_name: emergency-frontend
    restart: unless-stopped
    environment:
      VITE_API_URL: http://localhost:8080/api
      VITE_WS_URL: ws://localhost:8080/ws
    ports:
      - "3000:3000"
    depends_on:
      - backend
    volumes:
      # Hot reload - montar código fuente
      - ./frontend/src:/app/src
      - ./frontend/public:/app/public
      - /app/node_modules  # Evitar sobrescribir node_modules
    networks:
      - emergency-network

  # Adminer (Database UI)
  adminer:
    image: adminer:latest
    container_name: emergency-adminer
    restart: unless-stopped
    ports:
      - "8081:8080"
    depends_on:
      - mysql
    networks:
      - emergency-network
    environment:
      ADMINER_DEFAULT_SERVER: mysql

networks:
  emergency-network:
    driver: bridge

volumes:
  mysql_data:
  redis_data:
  rabbitmq_data:
  backend_m2:  # Cache de Maven
```

---

## 🔧 Dockerfiles

### Backend Dockerfile (Desarrollo)

```dockerfile
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Instalar Maven
RUN apk add --no-cache maven

# Copiar archivos de proyecto
COPY pom.xml .
COPY src ./src

# Descargar dependencias (se cachea si pom.xml no cambia)
RUN mvn dependency:go-offline -B

# Exponer puerto
EXPOSE 8080

# Desarrollo con hot reload usando Spring Boot DevTools
CMD ["mvn", "spring-boot:run", "-Dspring-boot.run.jvmArguments=-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"]
```

### Frontend Dockerfile (Desarrollo)

```dockerfile
FROM node:18-alpine

WORKDIR /app

# Copiar package files
COPY package*.json ./

# Instalar dependencias
RUN npm ci

# Copiar código fuente
COPY . .

# Exponer puerto de Vite
EXPOSE 3000

# Desarrollo con hot reload
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0", "--port", "3000"]
```

---

## 🎯 Comandos Útiles

### Gestión de Servicios

```bash
# Iniciar todos los servicios
docker-compose up -d

# Ver logs en tiempo real
docker-compose logs -f

# Ver logs de un servicio específico
docker-compose logs -f backend
docker-compose logs -f frontend

# Detener todos los servicios
docker-compose down

# Detener y eliminar volúmenes (⚠️ borra datos)
docker-compose down -v

# Reiniciar un servicio
docker-compose restart backend

# Ver estado de servicios
docker-compose ps
```

### Desarrollo

```bash
# Reconstruir imágenes después de cambios en Dockerfile
docker-compose up -d --build

# Reconstruir solo un servicio
docker-compose up -d --build backend

# Ejecutar comandos dentro de contenedores
docker-compose exec backend bash
docker-compose exec frontend sh
docker-compose exec mysql mysql -u emergency_user -p

# Ver logs de errores
docker-compose logs --tail=100 backend
```

### Base de Datos

```bash
# Acceder a MySQL
docker-compose exec mysql mysql -u emergency_user -p emergency_system

# Ejecutar script SQL
docker-compose exec -T mysql mysql -u root -p < scripts/migration.sql

# Backup de base de datos
docker-compose exec mysql mysqldump -u root -p emergency_system > backup.sql

# Restaurar backup
docker-compose exec -T mysql mysql -u root -p emergency_system < backup.sql

# Ver tablas
docker-compose exec mysql mysql -u emergency_user -p -e "SHOW TABLES;" emergency_system
```

### Limpieza

```bash
# Limpiar contenedores detenidos
docker container prune

# Limpiar imágenes no usadas
docker image prune

# Limpiar todo (⚠️ cuidado)
docker system prune -a

# Ver uso de espacio
docker system df
```

---

## 🔍 Debugging

### Backend (Java)

El backend expone el puerto 5005 para debugging remoto:

**VS Code (launch.json)**:
```json
{
  "type": "java",
  "name": "Attach to Backend",
  "request": "attach",
  "hostName": "localhost",
  "port": 5005
}
```

**IntelliJ IDEA**:
1. Run → Edit Configurations
2. Add New → Remote JVM Debug
3. Host: localhost, Port: 5005

### Frontend (React)

El frontend usa Vite con HMR (Hot Module Replacement) automático.

**Chrome DevTools**:
- React Developer Tools extension
- Redux DevTools (si usas Redux)

---

## 🌐 Acceso a Servicios

| Servicio | URL | Credenciales |
|----------|-----|--------------|
| **Frontend** | http://localhost:3000 | - |
| **Backend API** | http://localhost:8080/api | - |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | - |
| **MySQL** | localhost:3306 | user: emergency_user<br>pass: emergency_pass |
| **Adminer** | http://localhost:8081 | Sistema: MySQL<br>Servidor: mysql<br>Usuario: emergency_user |
| **RabbitMQ** | http://localhost:15672 | user: admin<br>pass: admin123 |
| **Redis** | localhost:6379 | sin password |

---

## 📝 Variables de Entorno

### .env.example

```env
# MySQL
MYSQL_ROOT_PASSWORD=root123
MYSQL_DATABASE=emergency_system
MYSQL_USER=emergency_user
MYSQL_PASSWORD=emergency_pass

# Redis
REDIS_PASSWORD=

# RabbitMQ
RABBITMQ_USER=admin
RABBITMQ_PASSWORD=admin123

# Application
JWT_SECRET=your-secret-key-change-in-production-min-256-bits
NODE_ENV=development
SPRING_PROFILES_ACTIVE=dev

# Frontend
VITE_API_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws
```

---

## 🚀 Workflow de Desarrollo

### 1. Primer día (Setup)

```bash
# Clonar y configurar
git clone <repo-url>
cd Sistema-de-Gestion-de-Emergencias-Medicas
cp .env.example .env

# Iniciar stack completo
docker-compose up -d

# Verificar que todo está corriendo
docker-compose ps
```

### 2. Desarrollo diario

```bash
# Iniciar servicios (si no están corriendo)
docker-compose up -d

# Ver logs mientras desarrollas
docker-compose logs -f backend frontend

# Hacer cambios en código (hot reload automático)
# - Backend: Spring Boot DevTools recarga automáticamente
# - Frontend: Vite HMR actualiza en el navegador

# Detener al final del día
docker-compose down
```

### 3. Cambios en dependencias

```bash
# Si cambias pom.xml (backend)
docker-compose up -d --build backend

# Si cambias package.json (frontend)
docker-compose up -d --build frontend
```

### 4. Reset completo

```bash
# Si algo sale mal, reset completo
docker-compose down -v
docker-compose up -d --build
```

---

## 🎓 Ventajas del Enfoque Docker-First

### Para Desarrolladores

✅ **No más "funciona en mi máquina"**
- Mismo entorno para todos
- Versiones consistentes de dependencias

✅ **Setup en minutos**
- Nuevo desarrollador productivo en < 10 minutos
- No necesita instalar MySQL, Redis, etc.

✅ **Desarrollo aislado**
- Múltiples proyectos sin conflictos
- Fácil cambiar entre versiones

### Para el Proyecto

✅ **Paridad dev/prod**
- Mismo Docker Compose con pequeños ajustes
- Menos bugs relacionados con entorno

✅ **CI/CD simplificado**
- Mismas imágenes en todos los ambientes
- Testing en contenedores

✅ **Documentación viva**
- docker-compose.yml es documentación ejecutable
- Siempre actualizada

---

## 🔒 Seguridad

### Desarrollo

- ✅ Passwords en `.env` (no en código)
- ✅ `.env` en `.gitignore`
- ✅ Usar `.env.example` como template

### Producción

- ✅ Usar Docker Secrets
- ✅ Variables de entorno del host
- ✅ Vault para secretos sensibles
- ✅ No exponer puertos innecesarios

---

## 📚 Recursos

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot with Docker](https://spring.io/guides/gs/spring-boot-docker/)
- [Vite Docker Setup](https://vitejs.dev/guide/)

---

## 🆘 Troubleshooting

### Puerto ya en uso

```bash
# Ver qué está usando el puerto
netstat -ano | findstr :8080  # Windows
lsof -i :8080                 # Mac/Linux

# Cambiar puerto en docker-compose.yml
ports:
  - "8081:8080"  # Usar 8081 en lugar de 8080
```

### Contenedor no inicia

```bash
# Ver logs detallados
docker-compose logs backend

# Ver logs en tiempo real
docker-compose logs -f backend

# Entrar al contenedor para debug
docker-compose exec backend sh
```

### Base de datos no conecta

```bash
# Verificar que MySQL está healthy
docker-compose ps

# Verificar logs de MySQL
docker-compose logs mysql

# Probar conexión manual
docker-compose exec mysql mysql -u emergency_user -p
```

### Hot reload no funciona

```bash
# Verificar que los volúmenes están montados
docker-compose config

# Reiniciar servicio
docker-compose restart frontend

# Reconstruir si es necesario
docker-compose up -d --build frontend
```

---

**¡Todo listo para empezar a desarrollar! 🚀**
