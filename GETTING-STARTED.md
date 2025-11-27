# 🚀 Guía de Inicio - Emergency Management System

## ✅ Sistema Listo para Ejecutar

Todo el sistema está configurado y listo para iniciar con un solo comando.

---

## 📋 Requisitos Previos

- **Docker Desktop** instalado y corriendo
- **Git** instalado
- **8GB RAM** mínimo disponible
- **Puertos libres**: 3000, 5005, 5672, 6379, 8080, 8081, 15672

---

## 🚀 Inicio Rápido (3 Pasos)

### 1. Copiar Variables de Entorno

```bash
cp .env.example .env
```

### 2. Iniciar Todo el Sistema

```bash
docker-compose up -d
```

### 3. Verificar que Todo Esté Corriendo

```bash
docker-compose ps
```

**Deberías ver 6 servicios corriendo:**
- ✅ emergency-mysql
- ✅ emergency-redis
- ✅ emergency-rabbitmq
- ✅ emergency-backend
- ✅ emergency-frontend
- ✅ emergency-adminer

---

## 🌐 Acceso a Servicios

Una vez que todos los servicios estén corriendo:

| Servicio | URL | Credenciales |
|----------|-----|--------------|
| **Frontend** | http://localhost:3000 | - |
| **Backend API** | http://localhost:8080/api/v1 | - |
| **Swagger UI** | http://localhost:8080/swagger-ui.html | - |
| **Health Check** | http://localhost:8080/actuator/health | - |
| **Adminer (DB UI)** | http://localhost:8081 | Server: mysql<br>User: emergency_user<br>Pass: emergency_pass |
| **RabbitMQ** | http://localhost:15672 | User: admin<br>Pass: admin123 |

---

## 👤 Usuario Inicial

El sistema viene con un usuario administrador pre-configurado:

- **Username**: `admin`
- **Email**: `admin@emergency.com`
- **Password**: `Admin123!`

---

## 📊 Verificación del Sistema

### Ver Logs en Tiempo Real

```bash
# Todos los servicios
docker-compose logs -f

# Solo backend
docker-compose logs -f backend

# Solo frontend
docker-compose logs -f frontend
```

### Verificar Base de Datos

1. Abrir http://localhost:8081
2. Login con:
   - Sistema: MySQL
   - Servidor: mysql
   - Usuario: emergency_user
   - Contraseña: emergency_pass
   - Base de datos: emergency_system
3. Verificar que existan las tablas

### Verificar Backend

```bash
curl http://localhost:8080/actuator/health
```

Deberías ver: `{"status":"UP"}`

---

## 🛠️ Comandos Útiles

### Gestión de Servicios

```bash
# Iniciar servicios
docker-compose up -d

# Detener servicios
docker-compose down

# Reiniciar un servicio
docker-compose restart backend

# Ver estado
docker-compose ps

# Ver logs
docker-compose logs -f
```

### Desarrollo

```bash
# Reconstruir imágenes (después de cambios en Dockerfile o dependencias)
docker-compose up -d --build

# Reconstruir solo backend
docker-compose up -d --build backend

# Ejecutar comandos dentro de contenedores
docker-compose exec backend bash
docker-compose exec frontend sh
```

### Limpieza

```bash
# Detener y eliminar contenedores
docker-compose down

# Detener y eliminar contenedores + volúmenes (⚠️ BORRA DATOS)
docker-compose down -v

# Limpiar imágenes no usadas
docker image prune
```

---

## 🐛 Troubleshooting

### Puerto ya en uso

**Error**: `Bind for 0.0.0.0:8080 failed: port is already allocated`

**Solución**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8080
kill -9 <PID>
```

### Backend no inicia

**Verificar logs**:
```bash
docker-compose logs backend
```

**Problemas comunes**:
- MySQL no está listo → Esperar 30 segundos y reintentar
- Error de conexión a BD → Verificar credenciales en `.env`

### Frontend no carga

**Verificar**:
1. Backend está corriendo: http://localhost:8080/actuator/health
2. Ver logs: `docker-compose logs frontend`
3. Limpiar caché del navegador

### Base de datos vacía

**Ejecutar scripts manualmente**:
```bash
docker-compose exec mysql mysql -u emergency_user -p emergency_system < scripts/init-db.sql
docker-compose exec mysql mysql -u emergency_user -p emergency_system < scripts/seed-data.sql
```

---

## 🔄 Hot Reload

El sistema está configurado con hot reload:

### Backend
- Cambios en archivos `.java` se recompilan automáticamente
- Spring Boot DevTools activo

### Frontend
- Cambios en archivos `.tsx`, `.ts`, `.css` se reflejan inmediatamente
- Vite HMR activo

---

## 🧪 Testing

### Backend
```bash
# Dentro del contenedor
docker-compose exec backend mvn test

# Localmente (requiere Maven)
cd backend
mvn test
```

### Frontend
```bash
# Dentro del contenedor
docker-compose exec frontend npm test

# Localmente (requiere Node.js)
cd frontend
npm test
```

---

## 📚 Próximos Pasos

1. ✅ **Sistema corriendo** - Verificar que todo funciona
2. 📖 **Leer documentación** - Ver `/documentacion` y `/planning`
3. 🔐 **Implementar autenticación** - Sprint 1 (US-007 a US-010)
4. 🚑 **Gestión de emergencias** - Sprint 2 (US-013 a US-022)
5. 🚗 **Gestión de ambulancias** - Sprint 4 (US-023 a US-030)

---

## 📞 Soporte

- **Documentación Técnica**: `/documentacion`
- **Planning**: `/planning`
- **Issues**: GitHub Issues
- **Equipo**: @luthors, @Emaj0221, @Lazarillo777, @marvalsar

---

## ⚠️ Notas Importantes

- **No commitear `.env`** - Contiene credenciales
- **Cambiar JWT_SECRET** en producción
- **Cambiar passwords** por defecto en producción
- **Backup regular** de la base de datos

---

**¡Listo para desarrollar! 🎉**
