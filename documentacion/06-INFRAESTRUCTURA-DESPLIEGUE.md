# Infraestructura y Despliegue
## Sistema de Gestión de Emergencias Médicas

### 🏗️ Arquitectura de Infraestructura

```mermaid
graph TB
    subgraph "Internet"
        USERS[Users/Clients]
    end
    
    subgraph "Load Balancer Layer"
        LB[Nginx Load Balancer<br/>SSL Termination]
    end
    
    subgraph "Application Layer"
        APP1[Spring Boot App 1<br/>Port 8080]
        APP2[Spring Boot App 2<br/>Port 8080]
        APP3[Spring Boot App 3<br/>Port 8080]
    end
    
    subgraph "Cache Layer"
        REDIS_MASTER[(Redis Master)]
        REDIS_SLAVE[(Redis Slave)]
    end
    
    subgraph "Database Layer"
        MYSQL_MASTER[(MySQL Master)]
        MYSQL_SLAVE1[(MySQL Slave 1)]
        MYSQL_SLAVE2[(MySQL Slave 2)]
    end
    
    subgraph "Message Queue"
        RABBITMQ[RabbitMQ Cluster]
    end
    
    subgraph "Monitoring"
        PROMETHEUS[Prometheus]
        GRAFANA[Grafana]
        ELK[ELK Stack]
    end
    
    USERS --> LB
    LB --> APP1
    LB --> APP2
    LB --> APP3
    
    APP1 --> REDIS_MASTER
    APP2 --> REDIS_MASTER
    APP3 --> REDIS_MASTER
    REDIS_MASTER --> REDIS_SLAVE
    
    APP1 --> MYSQL_MASTER
    APP2 --> MYSQL_MASTER
    APP3 --> MYSQL_MASTER
    MYSQL_MASTER --> MYSQL_SLAVE1
    MYSQL_MASTER --> MYSQL_SLAVE2
    
    APP1 --> RABBITMQ
    APP2 --> RABBITMQ
    APP3 --> RABBITMQ
    
    APP1 --> PROMETHEUS
    APP2 --> PROMETHEUS
    APP3 --> PROMETHEUS
    PROMETHEUS --> GRAFANA
    APP1 --> ELK
    APP2 --> ELK
    APP3 --> ELK
```

---

### 🐳 Dockerización

#### Estructura de Contenedores

```
emergency-system/
├── docker-compose.yml
├── docker-compose.prod.yml
├── .env
├── backend/
│   ├── Dockerfile
│   ├── Dockerfile.prod
│   └── src/
├── frontend/
│   ├── Dockerfile
│   ├── Dockerfile.prod
│   └── src/
├── nginx/
│   ├── Dockerfile
│   └── nginx.conf
└── scripts/
    ├── init-db.sh
    └── backup.sh
```

---

#### Dockerfile - Backend (Spring Boot)

**Desarrollo:**
```dockerfile
# Dockerfile
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

# Copiar archivos de configuración de Maven
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Descargar dependencias (cacheado)
RUN ./mvnw dependency:go-offline

# Copiar código fuente
COPY src ./src

# Compilar aplicación
RUN ./mvnw clean package -DskipTests

# Etapa de ejecución
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Crear usuario no-root
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

# Copiar JAR desde etapa de build
COPY --from=build /app/target/*.jar app.jar

# Exponer puerto
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8080/actuator/health || exit 1

# Comando de inicio
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
```

**Producción (Multi-stage optimizado):**
```dockerfile
# Dockerfile.prod
FROM eclipse-temurin:17-jdk-alpine AS build

WORKDIR /app

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

RUN ./mvnw dependency:go-offline

COPY src ./src

# Build con optimizaciones de producción
RUN ./mvnw clean package -DskipTests -Pprod

# Etapa de ejecución mínima
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Instalar herramientas de monitoreo
RUN apk add --no-cache curl

# Usuario no-root
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java", \
  "-server", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-XX:+UseG1GC", \
  "-XX:+UseStringDeduplication", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dspring.profiles.active=prod", \
  "-jar", "app.jar"]
```

---

#### Dockerfile - Frontend (React)

**Desarrollo:**
```dockerfile
# Dockerfile
FROM node:18-alpine

WORKDIR /app

# Copiar package files
COPY package*.json ./

# Instalar dependencias
RUN npm ci

# Copiar código fuente
COPY . .

# Exponer puerto de desarrollo
EXPOSE 3000

# Comando de desarrollo con hot reload
CMD ["npm", "run", "dev", "--", "--host", "0.0.0.0"]
```

**Producción:**
```dockerfile
# Dockerfile.prod
# Etapa de build
FROM node:18-alpine AS build

WORKDIR /app

COPY package*.json ./
RUN npm ci --only=production

COPY . .

# Build optimizado para producción
RUN npm run build

# Etapa de servicio con Nginx
FROM nginx:alpine

# Copiar configuración de Nginx
COPY nginx/nginx.conf /etc/nginx/conf.d/default.conf

# Copiar archivos estáticos desde build
COPY --from=build /app/dist /usr/share/nginx/html

# Exponer puerto
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost/health || exit 1

CMD ["nginx", "-g", "daemon off;"]
```

---

#### Docker Compose - Desarrollo

```yaml
# docker-compose.yml
version: '3.8'

services:
  # Base de datos MySQL
  mysql:
    image: mysql:8.0
    container_name: emergency-mysql
    restart: unless-stopped
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
      MYSQL_USER: ${MYSQL_USER}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./scripts/init-db.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - emergency-network
    command: --default-authentication-plugin=mysql_native_password
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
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
    command: redis-server --appendonly yes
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
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USER}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD}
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

  # Backend Application
  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: emergency-backend
    restart: unless-stopped
    environment:
      SPRING_PROFILES_ACTIVE: dev
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/${MYSQL_DATABASE}
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD}
      SPRING_REDIS_HOST: redis
      SPRING_REDIS_PORT: 6379
      SPRING_RABBITMQ_HOST: rabbitmq
      SPRING_RABBITMQ_USERNAME: ${RABBITMQ_USER}
      SPRING_RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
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
      - ./backend/src:/app/src
      - backend_logs:/app/logs
    networks:
      - emergency-network

  # Frontend Application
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
      - ./frontend/src:/app/src
      - /app/node_modules
    networks:
      - emergency-network

  # Adminer (Database Management)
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

networks:
  emergency-network:
    driver: bridge

volumes:
  mysql_data:
  redis_data:
  rabbitmq_data:
  backend_logs:
```

---

#### Docker Compose - Producción

```yaml
# docker-compose.prod.yml
version: '3.8'

services:
  # Nginx Load Balancer
  nginx:
    build:
      context: ./nginx
      dockerfile: Dockerfile
    container_name: emergency-nginx
    restart: always
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf:ro
      - ./nginx/ssl:/etc/nginx/ssl:ro
      - nginx_logs:/var/log/nginx
    depends_on:
      - backend-1
      - backend-2
      - frontend
    networks:
      - emergency-network

  # MySQL Master
  mysql-master:
    image: mysql:8.0
    container_name: emergency-mysql-master
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ${MYSQL_DATABASE}
      MYSQL_USER: ${MYSQL_USER}
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
      MYSQL_REPLICATION_MODE: master
    volumes:
      - mysql_master_data:/var/lib/mysql
      - ./mysql/master.cnf:/etc/mysql/conf.d/master.cnf:ro
    networks:
      - emergency-network
    command: --default-authentication-plugin=mysql_native_password

  # MySQL Slave
  mysql-slave:
    image: mysql:8.0
    container_name: emergency-mysql-slave
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_REPLICATION_MODE: slave
      MYSQL_MASTER_HOST: mysql-master
      MYSQL_MASTER_PORT: 3306
      MYSQL_MASTER_USER: ${MYSQL_REPLICATION_USER}
      MYSQL_MASTER_PASSWORD: ${MYSQL_REPLICATION_PASSWORD}
    volumes:
      - mysql_slave_data:/var/lib/mysql
      - ./mysql/slave.cnf:/etc/mysql/conf.d/slave.cnf:ro
    depends_on:
      - mysql-master
    networks:
      - emergency-network

  # Redis Master
  redis-master:
    image: redis:7-alpine
    container_name: emergency-redis-master
    restart: always
    volumes:
      - redis_master_data:/data
    networks:
      - emergency-network
    command: redis-server --appendonly yes --requirepass ${REDIS_PASSWORD}

  # Redis Slave
  redis-slave:
    image: redis:7-alpine
    container_name: emergency-redis-slave
    restart: always
    volumes:
      - redis_slave_data:/data
    depends_on:
      - redis-master
    networks:
      - emergency-network
    command: redis-server --slaveof redis-master 6379 --masterauth ${REDIS_PASSWORD} --requirepass ${REDIS_PASSWORD}

  # RabbitMQ Cluster
  rabbitmq:
    image: rabbitmq:3-management-alpine
    container_name: emergency-rabbitmq
    restart: always
    environment:
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USER}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD}
      RABBITMQ_ERLANG_COOKIE: ${RABBITMQ_ERLANG_COOKIE}
    volumes:
      - rabbitmq_data:/var/lib/rabbitmq
    networks:
      - emergency-network

  # Backend Instance 1
  backend-1:
    build:
      context: ./backend
      dockerfile: Dockerfile.prod
    container_name: emergency-backend-1
    restart: always
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql-master:3306/${MYSQL_DATABASE}
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD}
      SPRING_REDIS_HOST: redis-master
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      SPRING_RABBITMQ_HOST: rabbitmq
      SPRING_RABBITMQ_USERNAME: ${RABBITMQ_USER}
      SPRING_RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      SERVER_PORT: 8080
    depends_on:
      - mysql-master
      - redis-master
      - rabbitmq
    volumes:
      - backend_1_logs:/app/logs
    networks:
      - emergency-network
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M

  # Backend Instance 2
  backend-2:
    build:
      context: ./backend
      dockerfile: Dockerfile.prod
    container_name: emergency-backend-2
    restart: always
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql-master:3306/${MYSQL_DATABASE}
      SPRING_DATASOURCE_USERNAME: ${MYSQL_USER}
      SPRING_DATASOURCE_PASSWORD: ${MYSQL_PASSWORD}
      SPRING_REDIS_HOST: redis-master
      SPRING_REDIS_PASSWORD: ${REDIS_PASSWORD}
      SPRING_RABBITMQ_HOST: rabbitmq
      SPRING_RABBITMQ_USERNAME: ${RABBITMQ_USER}
      SPRING_RABBITMQ_PASSWORD: ${RABBITMQ_PASSWORD}
      JWT_SECRET: ${JWT_SECRET}
      SERVER_PORT: 8080
    depends_on:
      - mysql-master
      - redis-master
      - rabbitmq
    volumes:
      - backend_2_logs:/app/logs
    networks:
      - emergency-network
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M

  # Frontend
  frontend:
    build:
      context: ./frontend
      dockerfile: Dockerfile.prod
    container_name: emergency-frontend
    restart: always
    networks:
      - emergency-network

  # Prometheus
  prometheus:
    image: prom/prometheus:latest
    container_name: emergency-prometheus
    restart: always
    volumes:
      - ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml:ro
      - prometheus_data:/prometheus
    command:
      - '--config.file=/etc/prometheus/prometheus.yml'
      - '--storage.tsdb.path=/prometheus'
      - '--storage.tsdb.retention.time=30d'
    networks:
      - emergency-network

  # Grafana
  grafana:
    image: grafana/grafana:latest
    container_name: emergency-grafana
    restart: always
    environment:
      GF_SECURITY_ADMIN_USER: ${GRAFANA_USER}
      GF_SECURITY_ADMIN_PASSWORD: ${GRAFANA_PASSWORD}
    volumes:
      - grafana_data:/var/lib/grafana
      - ./monitoring/grafana/dashboards:/etc/grafana/provisioning/dashboards:ro
      - ./monitoring/grafana/datasources:/etc/grafana/provisioning/datasources:ro
    depends_on:
      - prometheus
    networks:
      - emergency-network

  # Elasticsearch
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.11.0
    container_name: emergency-elasticsearch
    restart: always
    environment:
      - discovery.type=single-node
      - "ES_JAVA_OPTS=-Xms512m -Xmx512m"
      - xpack.security.enabled=false
    volumes:
      - elasticsearch_data:/usr/share/elasticsearch/data
    networks:
      - emergency-network

  # Logstash
  logstash:
    image: docker.elastic.co/logstash/logstash:8.11.0
    container_name: emergency-logstash
    restart: always
    volumes:
      - ./monitoring/logstash/logstash.conf:/usr/share/logstash/pipeline/logstash.conf:ro
      - backend_1_logs:/logs/backend-1:ro
      - backend_2_logs:/logs/backend-2:ro
    depends_on:
      - elasticsearch
    networks:
      - emergency-network

  # Kibana
  kibana:
    image: docker.elastic.co/kibana/kibana:8.11.0
    container_name: emergency-kibana
    restart: always
    environment:
      ELASTICSEARCH_HOSTS: http://elasticsearch:9200
    depends_on:
      - elasticsearch
    networks:
      - emergency-network

networks:
  emergency-network:
    driver: bridge

volumes:
  mysql_master_data:
  mysql_slave_data:
  redis_master_data:
  redis_slave_data:
  rabbitmq_data:
  backend_1_logs:
  backend_2_logs:
  nginx_logs:
  prometheus_data:
  grafana_data:
  elasticsearch_data:
```

---

#### Archivo .env

```env
# MySQL Configuration
MYSQL_ROOT_PASSWORD=your_strong_root_password
MYSQL_DATABASE=emergency_system
MYSQL_USER=emergency_user
MYSQL_PASSWORD=your_strong_password
MYSQL_REPLICATION_USER=repl_user
MYSQL_REPLICATION_PASSWORD=repl_password

# Redis Configuration
REDIS_PASSWORD=your_redis_password

# RabbitMQ Configuration
RABBITMQ_USER=emergency_user
RABBITMQ_PASSWORD=your_rabbitmq_password
RABBITMQ_ERLANG_COOKIE=your_erlang_cookie

# Application Configuration
JWT_SECRET=your_jwt_secret_key_min_256_bits
ENCRYPTION_KEY=your_encryption_key

# Monitoring
GRAFANA_USER=admin
GRAFANA_PASSWORD=your_grafana_password

# Environment
NODE_ENV=production
SPRING_PROFILES_ACTIVE=prod
```

---

### 🚀 Comandos de Despliegue

#### Desarrollo Local

```bash
# Iniciar todos los servicios
docker-compose up -d

# Ver logs
docker-compose logs -f backend

# Detener servicios
docker-compose down

# Reconstruir imágenes
docker-compose up -d --build

# Ejecutar migraciones
docker-compose exec backend ./mvnw flyway:migrate

# Acceder a MySQL
docker-compose exec mysql mysql -u emergency_user -p emergency_system
```

#### Producción

```bash
# Build de imágenes de producción
docker-compose -f docker-compose.prod.yml build

# Iniciar en producción
docker-compose -f docker-compose.prod.yml up -d

# Escalar backend
docker-compose -f docker-compose.prod.yml up -d --scale backend=3

# Ver estado de servicios
docker-compose -f docker-compose.prod.yml ps

# Backup de base de datos
docker-compose -f docker-compose.prod.yml exec mysql-master \
  mysqldump -u root -p emergency_system > backup_$(date +%Y%m%d).sql

# Restaurar backup
docker-compose -f docker-compose.prod.yml exec -T mysql-master \
  mysql -u root -p emergency_system < backup_20241125.sql
```

---

### 📊 Configuración de Nginx

```nginx
# nginx/nginx.conf
upstream backend {
    least_conn;
    server backend-1:8080 max_fails=3 fail_timeout=30s;
    server backend-2:8080 max_fails=3 fail_timeout=30s;
}

# Redirect HTTP to HTTPS
server {
    listen 80;
    server_name emergency.example.com;
    return 301 https://$server_name$request_uri;
}

# HTTPS Server
server {
    listen 443 ssl http2;
    server_name emergency.example.com;

    # SSL Configuration
    ssl_certificate /etc/nginx/ssl/cert.pem;
    ssl_certificate_key /etc/nginx/ssl/key.pem;
    ssl_protocols TLSv1.2 TLSv1.3;
    ssl_ciphers HIGH:!aNULL:!MD5;
    ssl_prefer_server_ciphers on;

    # Security Headers
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
    add_header X-Frame-Options "SAMEORIGIN" always;
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-XSS-Protection "1; mode=block" always;

    # Gzip Compression
    gzip on;
    gzip_vary on;
    gzip_min_length 1024;
    gzip_types text/plain text/css text/xml text/javascript application/json application/javascript application/xml+rss;

    # Frontend (React)
    location / {
        root /usr/share/nginx/html;
        try_files $uri $uri/ /index.html;
        expires 1h;
        add_header Cache-Control "public, must-revalidate";
    }

    # Backend API
    location /api/ {
        proxy_pass http://backend/api/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # Timeouts
        proxy_connect_timeout 60s;
        proxy_send_timeout 60s;
        proxy_read_timeout 60s;
        
        # Buffer settings
        proxy_buffering on;
        proxy_buffer_size 4k;
        proxy_buffers 8 4k;
    }

    # WebSocket
    location /ws/ {
        proxy_pass http://backend/ws/;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        
        # WebSocket timeouts
        proxy_read_timeout 3600s;
        proxy_send_timeout 3600s;
    }

    # Health Check
    location /health {
        access_log off;
        return 200 "healthy\n";
        add_header Content-Type text/plain;
    }

    # Static Assets
    location ~* \.(jpg|jpeg|png|gif|ico|css|js|svg|woff|woff2|ttf|eot)$ {
        root /usr/share/nginx/html;
        expires 1y;
        add_header Cache-Control "public, immutable";
    }
}
```

---

### 📈 Monitoreo - Prometheus

```yaml
# monitoring/prometheus.yml
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: 'spring-boot'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets: 
        - 'backend-1:8080'
        - 'backend-2:8080'
    
  - job_name: 'mysql'
    static_configs:
      - targets: ['mysql-exporter:9104']
    
  - job_name: 'redis'
    static_configs:
      - targets: ['redis-exporter:9121']
    
  - job_name: 'nginx'
    static_configs:
      - targets: ['nginx-exporter:9113']
```

---

### 🔐 Seguridad en Producción

#### 1. Secrets Management

```bash
# Usar Docker Secrets
echo "my_secret_password" | docker secret create mysql_root_password -

# Actualizar docker-compose.prod.yml
services:
  mysql-master:
    secrets:
      - mysql_root_password
    environment:
      MYSQL_ROOT_PASSWORD_FILE: /run/secrets/mysql_root_password

secrets:
  mysql_root_password:
    external: true
```

#### 2. Network Isolation

```yaml
networks:
  frontend-network:
    driver: bridge
  backend-network:
    driver: bridge
    internal: true  # No external access
```

#### 3. Resource Limits

```yaml
deploy:
  resources:
    limits:
      cpus: '2.0'
      memory: 2G
    reservations:
      cpus: '1.0'
      memory: 1G
```

---

### 📦 CI/CD Pipeline

#### GitHub Actions

```yaml
# .github/workflows/deploy.yml
name: Deploy to Production

on:
  push:
    branches: [ main ]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      
      - name: Run Tests
        run: ./mvnw test
      
      - name: Run Integration Tests
        run: ./mvnw verify

  build-and-push:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Login to Docker Hub
        uses: docker/login-action@v2
        with:
          username: ${{ secrets.DOCKER_USERNAME }}
          password: ${{ secrets.DOCKER_PASSWORD }}
      
      - name: Build and Push Backend
        run: |
          docker build -t emergency-backend:${{ github.sha }} -f backend/Dockerfile.prod backend/
          docker tag emergency-backend:${{ github.sha }} emergency-backend:latest
          docker push emergency-backend:${{ github.sha }}
          docker push emergency-backend:latest
      
      - name: Build and Push Frontend
        run: |
          docker build -t emergency-frontend:${{ github.sha }} -f frontend/Dockerfile.prod frontend/
          docker tag emergency-frontend:${{ github.sha }} emergency-frontend:latest
          docker push emergency-frontend:${{ github.sha }}
          docker push emergency-frontend:latest

  deploy:
    needs: build-and-push
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to Production
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.PROD_HOST }}
          username: ${{ secrets.PROD_USER }}
          key: ${{ secrets.PROD_SSH_KEY }}
          script: |
            cd /opt/emergency-system
            docker-compose -f docker-compose.prod.yml pull
            docker-compose -f docker-compose.prod.yml up -d
            docker system prune -f
```

---

### 🔄 Backup y Recuperación

#### Script de Backup Automático

```bash
#!/bin/bash
# scripts/backup.sh

BACKUP_DIR="/backups"
DATE=$(date +%Y%m%d_%H%M%S)
MYSQL_CONTAINER="emergency-mysql-master"
RETENTION_DAYS=30

# Backup MySQL
docker exec $MYSQL_CONTAINER mysqldump \
  -u root -p${MYSQL_ROOT_PASSWORD} \
  --all-databases \
  --single-transaction \
  --quick \
  --lock-tables=false \
  > $BACKUP_DIR/mysql_backup_$DATE.sql

# Comprimir
gzip $BACKUP_DIR/mysql_backup_$DATE.sql

# Eliminar backups antiguos
find $BACKUP_DIR -name "mysql_backup_*.sql.gz" -mtime +$RETENTION_DAYS -delete

# Upload to S3 (opcional)
# aws s3 cp $BACKUP_DIR/mysql_backup_$DATE.sql.gz s3://emergency-backups/

echo "Backup completed: mysql_backup_$DATE.sql.gz"
```

#### Cron Job para Backups

```bash
# Ejecutar backup diario a las 2 AM
0 2 * * * /opt/emergency-system/scripts/backup.sh >> /var/log/backup.log 2>&1
```

---

### 📊 Estimación de Recursos

#### Servidor de Producción (Recomendado)

**Especificaciones Mínimas:**
- CPU: 8 cores
- RAM: 16 GB
- Disco: 500 GB SSD
- Red: 1 Gbps

**Distribución de Recursos:**
- MySQL: 4 GB RAM, 2 CPUs
- Redis: 2 GB RAM, 1 CPU
- Backend (x2): 2 GB RAM cada uno, 1 CPU cada uno
- Frontend/Nginx: 1 GB RAM, 1 CPU
- RabbitMQ: 2 GB RAM, 1 CPU
- Monitoring: 3 GB RAM, 2 CPUs

---

### 🌐 Opciones de Hosting

#### 1. AWS
- EC2 instances
- RDS for MySQL
- ElastiCache for Redis
- ECS/EKS for containers
- S3 for backups
- CloudWatch for monitoring

#### 2. Google Cloud Platform
- Compute Engine
- Cloud SQL
- Memorystore for Redis
- GKE for Kubernetes
- Cloud Storage
- Cloud Monitoring

#### 3. DigitalOcean
- Droplets
- Managed Databases
- Managed Kubernetes
- Spaces for storage
- Cost-effective para startups

#### 4. On-Premise
- Mayor control
- Cumplimiento regulatorio
- Inversión inicial alta
- Mantenimiento propio
