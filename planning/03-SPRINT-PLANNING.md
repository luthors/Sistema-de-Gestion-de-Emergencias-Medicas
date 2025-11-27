# Sprint Planning
## Sistema de Gestión de Emergencias Médicas

Este documento contiene la planificación de sprints con asignación de tareas al equipo.

---

## 👥 Equipo del Proyecto

| Miembro | GitHub | Rol Principal | Disponibilidad |
|---------|--------|---------------|----------------|
| Luis Toro | @luthors | Full Stack / DevOps | Full-time |
| Jaime Espinosa | @Emaj0221 | Backend Developer | Part-time |
| Lazarillo777 | @Lazarillo777 | Frontend Developer | Part-time |
| Luz Marina Marin | @marvalsar | Database / Backend | Part-time |

**Velocity Estimada**: 20-25 story points por sprint (2 semanas)

---

## 📅 Sprint 0: Setup e Infraestructura
**Duración**: 1 semana (25 Nov - 1 Dic 2024)  
**Objetivo**: Tener entorno de desarrollo dockerizado y funcional  
**Story Points**: 21

### 🎯 Sprint Goal
> "Al final de este sprint, cualquier desarrollador puede clonar el repo, ejecutar `docker-compose up -d`, y tener el sistema completo corriendo localmente con hot reload funcional."

### 📋 Tareas Asignadas

#### @luthors (Luis Toro) - 10 SP
- [x] **US-001**: Docker Compose Configurado (5 SP)
  - Crear `docker-compose.yml`
  - Configurar MySQL, Redis, RabbitMQ
  - Configurar servicios backend y frontend
  - Crear `.env.example`
  - **Entregable**: Sistema completo inicia con un comando
  
- [ ] **US-005**: Redis Configurado (2 SP)
  - Configurar Redis en Docker
  - Configurar caché en Spring Boot
  - Test de conexión
  - **Entregable**: Redis funcional y conectado

- [ ] **US-006**: CI/CD Básico (3 SP)
  - Crear workflow de GitHub Actions
  - Configurar jobs de backend y frontend
  - Agregar badge al README
  - **Entregable**: CI pasa en cada push

#### @Emaj0221 (Jaime Espinosa) - 3 SP
- [ ] **US-002**: Estructura Backend Spring Boot (3 SP)
  - Inicializar proyecto con Spring Initializr
  - Crear estructura de paquetes
  - Configurar dependencias en pom.xml
  - Crear Dockerfile
  - **Entregable**: Backend compila e inicia en Docker

#### @Lazarillo777 - 3 SP
- [ ] **US-003**: Estructura Frontend React (3 SP)
  - Inicializar proyecto con Vite
  - Crear estructura de carpetas
  - Instalar dependencias (MUI, Router, etc.)
  - Configurar ESLint y Prettier
  - Crear Dockerfile
  - **Entregable**: Frontend compila e inicia en Docker

#### @marvalsar (Luz Marina) - 5 SP
- [ ] **US-004**: Base de Datos MySQL Inicializada (5 SP)
  - Crear script `init-db.sql` con todas las tablas
  - Crear script `seed-data.sql` con datos iniciales
  - Configurar ejecución automática en Docker
  - Verificar en Adminer
  - **Entregable**: BD con esquema completo y datos semilla

### 📊 Sprint Backlog

| ID | Historia | Asignado | SP | Estado |
|----|----------|----------|----|----|
| US-001 | Docker Compose | @luthors | 5 | ✅ Done |
| US-002 | Backend Structure | @Emaj0221 | 3 | 📋 To Do |
| US-003 | Frontend Structure | @Lazarillo777 | 3 | 📋 To Do |
| US-004 | Database Init | @marvalsar | 5 | 📋 To Do |
| US-005 | Redis Config | @luthors | 2 | 📋 To Do |
| US-006 | CI/CD | @luthors | 3 | 📋 To Do |

### 🎯 Definition of Done (Sprint 0)
- [ ] `docker-compose up -d` inicia todo sin errores
- [ ] Backend accesible en http://localhost:8080
- [ ] Frontend accesible en http://localhost:3000
- [ ] MySQL con todas las tablas creadas
- [ ] Redis funcionando
- [ ] Hot reload funcional en backend y frontend
- [ ] CI/CD pasa en GitHub Actions
- [ ] Documentación actualizada en README

### 📅 Ceremonias

**Sprint Planning**: 25 Nov 2024 (Completado)  
**Daily Standups**: Async en Discord/Slack  
**Sprint Review**: 1 Dic 2024  
**Sprint Retrospective**: 1 Dic 2024

---

## 📅 Sprint 1: Autenticación y Autorización
**Duración**: 2 semanas (2 Dic - 15 Dic 2024)  
**Objetivo**: Sistema de login funcional con JWT  
**Story Points**: 13

### 🎯 Sprint Goal
> "Al final de este sprint, los usuarios pueden registrarse, iniciar sesión, y acceder a endpoints protegidos según su rol."

### 📋 Tareas Asignadas

#### @Emaj0221 (Jaime Espinosa) - 13 SP
- [ ] **US-007**: Registro de Usuario (3 SP)
  - Crear endpoint POST `/api/auth/register`
  - Implementar validaciones
  - Hashear password con BCrypt
  - Tests unitarios e integración
  - **Entregable**: Usuarios pueden registrarse

- [ ] **US-008**: Inicio de Sesión (5 SP)
  - Crear endpoint POST `/api/auth/login`
  - Generar JWT token
  - Generar refresh token
  - Guardar refresh token en Redis
  - Implementar contador de intentos fallidos
  - Tests
  - **Entregable**: Login funcional con JWT

- [ ] **US-009**: Mantener Sesión (3 SP)
  - Crear endpoint POST `/api/auth/refresh`
  - Validar refresh token
  - Generar nuevo access token
  - Tests
  - **Entregable**: Refresh token funciona

- [ ] **US-010**: Cerrar Sesión (2 SP)
  - Crear endpoint POST `/api/auth/logout`
  - Invalidar tokens
  - Blacklist de access tokens
  - Tests
  - **Entregable**: Logout funciona

#### @Lazarillo777 - Apoyo Frontend
- [ ] Crear página de Login
- [ ] Crear página de Registro
- [ ] Implementar AuthContext
- [ ] Implementar ProtectedRoute
- [ ] Integrar con API de autenticación

### 📊 Sprint Backlog

| ID | Historia | Asignado | SP | Estado |
|----|----------|----------|----|----|
| US-007 | Registro | @Emaj0221 | 3 | 📋 To Do |
| US-008 | Login | @Emaj0221 | 5 | 📋 To Do |
| US-009 | Refresh Token | @Emaj0221 | 3 | 📋 To Do |
| US-010 | Logout | @Emaj0221 | 2 | 📋 To Do |

### 🎯 Definition of Done (Sprint 1)
- [ ] Endpoints de autenticación funcionan
- [ ] JWT tokens se generan correctamente
- [ ] Refresh tokens funcionan
- [ ] Validaciones de input funcionan
- [ ] Tests unitarios pasan (>70% coverage)
- [ ] Tests de integración pasan
- [ ] Documentación en Swagger
- [ ] Frontend integrado con backend
- [ ] Code review aprobado

---

## 📅 Sprint 2: Gestión de Emergencias (Backend)
**Duración**: 2 semanas (16 Dic - 29 Dic 2024)  
**Objetivo**: CRUD de emergencias funcional  
**Story Points**: 21

### 🎯 Sprint Goal
> "Al final de este sprint, los operadores pueden crear, listar, y actualizar emergencias desde la API."

### 📋 Tareas Planificadas

#### @Emaj0221 - Backend
- [ ] **US-013**: Registrar Emergencia (5 SP)
- [ ] **US-014**: Clasificar por Prioridad (3 SP)
- [ ] **US-015**: Listar Emergencias (3 SP)
- [ ] **US-016**: Filtrar Emergencias (3 SP)
- [ ] **US-017**: Ver Detalle (2 SP)

#### @marvalsar - Backend
- [ ] **US-018**: Actualizar Estado (3 SP)
- [ ] **US-019**: Cancelar Emergencia (2 SP)

#### @Lazarillo777 - Frontend
- [ ] Crear formulario de nueva emergencia
- [ ] Crear lista de emergencias
- [ ] Crear filtros
- [ ] Crear vista de detalle

### 📊 Sprint Backlog

| ID | Historia | Asignado | SP | Estado |
|----|----------|----------|----|----|
| US-013 | Registrar | @Emaj0221 | 5 | 📋 To Do |
| US-014 | Clasificar | @Emaj0221 | 3 | 📋 To Do |
| US-015 | Listar | @Emaj0221 | 3 | 📋 To Do |
| US-016 | Filtrar | @Emaj0221 | 3 | 📋 To Do |
| US-017 | Detalle | @Emaj0221 | 2 | 📋 To Do |
| US-018 | Actualizar | @marvalsar | 3 | 📋 To Do |
| US-019 | Cancelar | @marvalsar | 2 | 📋 To Do |

---

## 📅 Sprints Futuros (Planificación Tentativa)

### Sprint 3: Gestión de Ambulancias
- CRUD de ambulancias
- Tracking de ubicación
- Gestión de estados

### Sprint 4: Sistema de Despacho (Parte 1)
- Asignación manual
- Ver ambulancias disponibles
- Calcular proximidad

### Sprint 5: Sistema de Despacho (Parte 2)
- Asignación automática
- Manejo de concurrencia
- Cálculo de ETA

### Sprint 6: Dashboard y Mapas
- Dashboard con métricas
- Mapa interactivo
- WebSocket para tiempo real

### Sprint 7: Gestión de Personal y Hospitales
- CRUD de paramédicos
- CRUD de hospitales
- Turnos y disponibilidad

### Sprint 8: Notificaciones y Reportes
- Sistema de notificaciones
- Generación de reportes
- Exportación de datos

---

## 📈 Tracking de Velocity

| Sprint | Story Points Planificados | Story Points Completados | Velocity |
|--------|---------------------------|--------------------------|----------|
| Sprint 0 | 21 | - | - |
| Sprint 1 | 13 | - | - |
| Sprint 2 | 21 | - | - |

**Velocity Promedio**: Se calculará después de Sprint 1

---

## 🎯 Riesgos y Mitigación

### Riesgos Identificados

1. **Disponibilidad del Equipo**
   - Riesgo: Equipo part-time puede tener limitaciones de tiempo
   - Mitigación: Story points conservadores, comunicación async

2. **Curva de Aprendizaje**
   - Riesgo: Tecnologías nuevas para algunos miembros
   - Mitigación: Pair programming, documentación detallada

3. **Dependencias entre Tareas**
   - Riesgo: Bloqueos si una tarea no se completa
   - Mitigación: Planificar tareas independientes cuando sea posible

4. **Complejidad de Concurrencia**
   - Riesgo: Bugs difíciles de reproducir
   - Mitigación: Tests exhaustivos, code reviews

---

## 📝 Notas de Sprint Planning

### Sprint 0 Planning (25 Nov 2024)
- Equipo acordó usar Docker desde día 1
- Decidido usar React (no Angular/Vue)
- Concurrencia simplificada (JPA locking)
- MySQL confirmado como BD principal
- Redis para caché básico
- RabbitMQ opcional para MVP

### Acuerdos del Equipo
- Sprints de 2 semanas (excepto Sprint 0: 1 semana)
- Daily standups async en Discord
- Code reviews obligatorios
- Tests mínimos: 70% coverage
- Documentación en código (JavaDoc, JSDoc)
- Commits en inglés, mensajes descriptivos

---

**Última actualización**: 25 de Noviembre de 2024
