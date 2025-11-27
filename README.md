# Sistema de Gestión de Emergencias Médicas

Sistema completo de gestión de emergencias médicas con concurrencia, desarrollado con Spring Boot, React, MySQL, y Docker.

## 🚀 Inicio Rápido

```bash
# 1. Copiar variables de entorno
cp .env.example .env

# 2. Iniciar todo el sistema
docker-compose up -d

# 3. Acceder a:
# - Frontend: http://localhost:3000
# - Backend: http://localhost:8080
# - Swagger: http://localhost:8080/swagger-ui.html
# - Adminer: http://localhost:8081
```

Ver [GETTING-STARTED.md](./GETTING-STARTED.md) para guía completa.

## 📁 Estructura del Proyecto

```
Sistema-de-Gestion-de-Emergencias-Medicas/
├── backend/              # Spring Boot 3.2 + Java 17
├── frontend/             # React 18 + TypeScript + Vite
├── scripts/              # Scripts SQL (init + seed)
├── documentacion/        # Documentación técnica completa
├── planning/             # Épicas, historias de usuario, sprints
├── docker-compose.yml    # Orquestación de servicios
└── .env.example          # Variables de entorno template
```

## 🛠️ Stack Tecnológico

### Backend
- Java 17 + Spring Boot 3.2
- Spring Data JPA + MySQL 8.0
- Spring Security + JWT
- Redis (caché)
- RabbitMQ (mensajería)
- Swagger/OpenAPI

### Frontend
- React 18 + TypeScript
- Material-UI (MUI) v5
- Vite
- Zustand (state)
- React Router v6
- Axios

### Infraestructura
- Docker + Docker Compose
- MySQL 8.0
- Redis 7
- RabbitMQ 3
- Nginx (producción)

## 📚 Documentación

- **[Documentación Técnica](./documentacion/README.md)** - Arquitectura, diseño, stack
- **[Planning](./planning/README.md)** - Épicas, historias de usuario, sprints
- **[Getting Started](./GETTING-STARTED.md)** - Guía de inicio detallada
- **[Backend README](./backend/README.md)** - Documentación del backend
- **[Frontend README](./frontend/README.md)** - Documentación del frontend

## 👥 Equipo

- **@luthors** - Full Stack / DevOps
- **@Emaj0221** - Backend Developer
- **@Lazarillo777** - Frontend Developer
- **@marvalsar** - Database / Backend

## 📊 Estado del Proyecto

**Sprint Actual**: Sprint 0 - Setup e Infraestructura  
**Progreso**: 21 story points  
**Estado**: ✅ Estructura base completada

Ver [Sprint Planning](./planning/03-SPRINT-PLANNING.md) para detalles.

## 🔐 Credenciales por Defecto

**Usuario Admin**:
- Username: `admin`
- Email: `admin@emergency.com`
- Password: `Admin123!`

**Base de Datos**:
- User: `emergency_user`
- Password: `emergency_pass`
- Database: `emergency_system`

⚠️ **Cambiar en producción**

## 📝 Licencia

Este proyecto es privado y confidencial.

---

**Desarrollado con ❤️ por el equipo de Emergency System**
