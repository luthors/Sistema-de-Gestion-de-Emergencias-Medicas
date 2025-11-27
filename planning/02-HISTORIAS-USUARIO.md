# Historias de Usuario Detalladas
## Sistema de Gestión de Emergencias Médicas

Este documento contiene las historias de usuario del Sprint 0 y Sprint 1 con criterios de aceptación detallados.

---

## 📋 Template de Historia de Usuario

```
ID: US-XXX
Título: [Título descriptivo]
Épica: [Épica relacionada]
Prioridad: Alta/Media/Baja
Story Points: X
Asignado a: @usuario

Como [rol]
Quiero [funcionalidad]
Para [beneficio]

Criterios de Aceptación:
- [ ] Criterio 1
- [ ] Criterio 2

Notas Técnicas:
- Detalle técnico relevante

Definición de Done:
- [ ] Código implementado
- [ ] Tests unitarios
- [ ] Tests de integración
- [ ] Code review aprobado
- [ ] Documentación actualizada
```

---

## 🚀 Sprint 0: Setup e Infraestructura

### US-001: Docker Compose Configurado

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🔴 Alta  
**Story Points**: 5  
**Asignado a**: @luthors

**Historia**:
```
Como desarrollador
Quiero tener Docker Compose configurado con todos los servicios
Para poder iniciar el entorno de desarrollo con un solo comando
```

**Criterios de Aceptación**:
- [ ] Archivo `docker-compose.yml` creado en la raíz del proyecto
- [ ] Servicio MySQL configurado con:
  - Puerto 3306 expuesto
  - Volumen persistente para datos
  - Script de inicialización de BD
  - Health check configurado
- [ ] Servicio Redis configurado con:
  - Puerto 6379 expuesto
  - Volumen persistente
  - Health check configurado
- [ ] Servicio RabbitMQ configurado con:
  - Puerto 5672 (AMQP) y 15672 (Management) expuestos
  - Credenciales configuradas
  - Health check configurado
- [ ] Servicio Backend configurado con:
  - Puerto 8080 expuesto
  - Volúmenes para hot reload
  - Dependencias de MySQL, Redis, RabbitMQ
  - Variables de entorno configuradas
- [ ] Servicio Frontend configurado con:
  - Puerto 3000 expuesto
  - Volúmenes para hot reload
  - Dependencia del backend
- [ ] Servicio Adminer configurado (UI para BD)
- [ ] Archivo `.env.example` creado con todas las variables
- [ ] Archivo `.env` en `.gitignore`
- [ ] Comando `docker-compose up -d` inicia todos los servicios sin errores
- [ ] Todos los health checks pasan

**Notas Técnicas**:
- Usar imágenes oficiales: `mysql:8.0`, `redis:7-alpine`, `rabbitmq:3-management-alpine`
- Network bridge para comunicación entre servicios
- Volúmenes nombrados para persistencia

**Definición de Done**:
- [x] docker-compose.yml funcional
- [ ] Documentación en README
- [ ] Probado en Windows y Linux
- [ ] Variables de entorno documentadas

---

### US-002: Estructura Backend Spring Boot

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🔴 Alta  
**Story Points**: 3  
**Asignado a**: @Emaj0221

**Historia**:
```
Como desarrollador backend
Quiero tener la estructura del proyecto Spring Boot creada
Para poder empezar a desarrollar las funcionalidades
```

**Criterios de Aceptación**:
- [ ] Proyecto Spring Boot 3.2+ inicializado con Maven
- [ ] Estructura de paquetes creada:
  ```
  com.emergency.system/
  ├── config/
  ├── controller/
  ├── service/
  ├── repository/
  ├── model/
  │   ├── entity/
  │   └── dto/
  ├── exception/
  ├── security/
  └── util/
  ```
- [ ] Dependencias configuradas en `pom.xml`:
  - Spring Boot Starter Web
  - Spring Boot Starter Data JPA
  - Spring Boot Starter Security
  - Spring Boot Starter Validation
  - Spring Boot Starter WebSocket
  - Spring Boot Starter Data Redis
  - MySQL Connector
  - Lombok
  - MapStruct
  - SpringDoc OpenAPI
- [ ] Archivo `application.yml` con configuración base
- [ ] Profiles configurados: `dev`, `test`, `prod`
- [ ] Dockerfile para desarrollo creado
- [ ] Aplicación inicia sin errores en `http://localhost:8080`
- [ ] Endpoint `/actuator/health` responde OK

**Notas Técnicas**:
- Java 17 LTS
- Spring Boot 3.2.0 o superior
- Maven 3.8+
- Usar Spring Initializr como base

**Definición de Done**:
- [ ] Estructura de proyecto creada
- [ ] Aplicación compila sin errores
- [ ] Aplicación inicia en Docker
- [ ] Documentación de estructura en README

---

### US-003: Estructura Frontend React

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🔴 Alta  
**Story Points**: 3  
**Asignado a**: @Lazarillo777

**Historia**:
```
Como desarrollador frontend
Quiero tener la estructura del proyecto React creada
Para poder empezar a desarrollar la interfaz
```

**Criterios de Aceptación**:
- [ ] Proyecto React 18+ inicializado con Vite
- [ ] TypeScript configurado
- [ ] Estructura de carpetas creada:
  ```
  src/
  ├── components/
  │   ├── common/
  │   ├── emergency/
  │   ├── dispatch/
  │   └── layout/
  ├── pages/
  ├── services/
  ├── hooks/
  ├── store/
  ├── types/
  ├── utils/
  ├── styles/
  └── App.tsx
  ```
- [ ] Dependencias instaladas:
  - React 18+
  - React Router DOM v6
  - Material-UI (MUI) v5
  - Axios
  - Zustand
  - React Hook Form
  - React Leaflet
  - Chart.js
  - Socket.io-client
  - Date-fns
  - React Toastify
- [ ] ESLint y Prettier configurados
- [ ] Dockerfile para desarrollo creado
- [ ] Aplicación inicia sin errores en `http://localhost:3000`
- [ ] Hot Module Replacement (HMR) funciona

**Notas Técnicas**:
- Vite 5+ como build tool
- TypeScript strict mode
- Path aliases configurados (@components, @services, etc.)

**Definición de Done**:
- [ ] Estructura de proyecto creada
- [ ] Aplicación compila sin errores
- [ ] Aplicación inicia en Docker
- [ ] Linter pasa sin errores
- [ ] Documentación de estructura en README

---

### US-004: Base de Datos MySQL Inicializada

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🔴 Alta  
**Story Points**: 5  
**Asignado a**: @marvalsar

**Historia**:
```
Como desarrollador
Quiero que la base de datos MySQL se inicialice automáticamente con el esquema
Para tener las tablas necesarias desde el inicio
```

**Criterios de Aceptación**:
- [ ] Script SQL de inicialización creado (`scripts/init-db.sql`)
- [ ] Todas las tablas creadas según el esquema documentado:
  - emergency
  - patient
  - caller
  - dispatch
  - ambulance
  - ambulance_type
  - paramedic
  - paramedic_shift
  - hospital
  - hospital_specialty
  - user
  - role
  - equipment
  - ambulance_equipment
  - maintenance_record
  - emergency_history
  - ambulance_location_history
  - audit_log
- [ ] Índices creados correctamente
- [ ] Foreign keys configuradas
- [ ] Triggers creados
- [ ] Views creadas
- [ ] Script de datos semilla creado (`scripts/seed-data.sql`)
- [ ] Datos iniciales insertados:
  - Roles del sistema
  - Tipos de ambulancia
  - Equipamiento básico
  - Usuario administrador inicial
- [ ] Script se ejecuta automáticamente al iniciar MySQL en Docker
- [ ] Verificación: Todas las tablas existen y tienen datos iniciales

**Notas Técnicas**:
- Usar InnoDB engine
- Charset: utf8mb4_unicode_ci
- Spatial indexes para geolocalización
- Partitioning para tablas de historial

**Definición de Done**:
- [ ] Scripts SQL creados y probados
- [ ] Tablas creadas correctamente
- [ ] Datos semilla insertados
- [ ] Documentación de esquema actualizada
- [ ] Verificado en Adminer

---

### US-005: Redis Configurado

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🔴 Alta  
**Story Points**: 2  
**Asignado a**: @luthors

**Historia**:
```
Como desarrollador
Quiero que Redis esté configurado y funcionando
Para poder usar caché y sesiones
```

**Criterios de Aceptación**:
- [ ] Redis corriendo en Docker
- [ ] Puerto 6379 accesible
- [ ] Persistencia configurada (AOF)
- [ ] Backend puede conectarse a Redis
- [ ] Configuración de caché en Spring Boot:
  - `@EnableCaching` configurado
  - CacheManager configurado
  - TTL por defecto configurado
- [ ] Test de conexión exitoso
- [ ] Comando `redis-cli ping` responde PONG

**Notas Técnicas**:
- Usar Redis 7 Alpine
- Configurar maxmemory-policy: allkeys-lru
- TTL por defecto: 1 hora

**Definición de Done**:
- [ ] Redis funcional en Docker
- [ ] Spring Boot conectado
- [ ] Test de caché funciona
- [ ] Documentación de uso

---

### US-006: CI/CD Básico con GitHub Actions

**Épica**: E1 - Setup e Infraestructura  
**Prioridad**: 🟡 Media  
**Story Points**: 3  
**Asignado a**: @luthors

**Historia**:
```
Como desarrollador
Quiero tener CI/CD básico configurado
Para automatizar tests y validaciones
```

**Criterios de Aceptación**:
- [ ] Archivo `.github/workflows/ci.yml` creado
- [ ] Workflow se ejecuta en cada push y PR
- [ ] Jobs configurados:
  - **Backend**:
    - Compilación con Maven
    - Ejecución de tests unitarios
    - Verificación de code style
  - **Frontend**:
    - Instalación de dependencias
    - Compilación con Vite
    - Ejecución de linter
    - Ejecución de tests (si existen)
- [ ] Badge de status en README
- [ ] Workflow pasa exitosamente

**Notas Técnicas**:
- Usar actions/setup-java@v3 para Java 17
- Usar actions/setup-node@v3 para Node 18
- Cachear dependencias de Maven y npm

**Definición de Done**:
- [ ] Workflow configurado
- [ ] Tests pasan en CI
- [ ] Badge visible en README
- [ ] Documentación de CI/CD

---

## 🔐 Sprint 1: Autenticación y Autorización

### US-007: Registro de Usuario

**Épica**: E2 - Autenticación y Autorización  
**Prioridad**: 🔴 Alta  
**Story Points**: 3  
**Asignado a**: @Emaj0221

**Historia**:
```
Como usuario nuevo
Quiero poder registrarme en el sistema
Para poder acceder a las funcionalidades
```

**Criterios de Aceptación**:
- [ ] Endpoint POST `/api/auth/register` creado
- [ ] Request body valida:
  - username (único, 3-50 caracteres)
  - email (único, formato válido)
  - password (mínimo 8 caracteres, mayúscula, minúscula, número)
  - firstName (requerido)
  - lastName (requerido)
  - phone (opcional, formato válido)
- [ ] Password se hashea con BCrypt
- [ ] Usuario se crea con estado PENDING_ACTIVATION
- [ ] Rol por defecto: OPERATOR
- [ ] Response incluye:
  - Usuario creado (sin password)
  - Mensaje de éxito
- [ ] Errores manejados:
  - Username ya existe (409 Conflict)
  - Email ya existe (409 Conflict)
  - Validación fallida (400 Bad Request)
- [ ] Test unitario del servicio
- [ ] Test de integración del endpoint

**Notas Técnicas**:
```java
@PostMapping("/register")
public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
    UserDTO user = authService.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(user);
}
```

**Definición de Done**:
- [ ] Endpoint implementado
- [ ] Validaciones funcionan
- [ ] Tests pasan
- [ ] Documentado en Swagger
- [ ] Code review aprobado

---

### US-008: Inicio de Sesión

**Épica**: E2 - Autenticación y Autorización  
**Prioridad**: 🔴 Alta  
**Story Points**: 5  
**Asignado a**: @Emaj0221

**Historia**:
```
Como usuario registrado
Quiero poder iniciar sesión con email y contraseña
Para acceder al sistema
```

**Criterios de Aceptación**:
- [ ] Endpoint POST `/api/auth/login` creado
- [ ] Request body valida:
  - email o username
  - password
- [ ] Autenticación verifica credenciales
- [ ] JWT token generado con:
  - userId
  - username
  - roles
  - Expiración: 1 hora
- [ ] Refresh token generado con:
  - Expiración: 7 días
  - Guardado en Redis
- [ ] Response incluye:
  - accessToken
  - refreshToken
  - user (sin password)
  - expiresIn
- [ ] Errores manejados:
  - Credenciales inválidas (401 Unauthorized)
  - Usuario inactivo (403 Forbidden)
  - Cuenta bloqueada (403 Forbidden)
- [ ] Contador de intentos fallidos
- [ ] Bloqueo después de 5 intentos fallidos
- [ ] Test unitario del servicio
- [ ] Test de integración del endpoint

**Notas Técnicas**:
```java
@PostMapping("/login")
public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = authService.login(request);
    return ResponseEntity.ok(response);
}
```

**Definición de Done**:
- [ ] Endpoint implementado
- [ ] JWT funciona correctamente
- [ ] Refresh token funciona
- [ ] Tests pasan
- [ ] Documentado en Swagger

---

### US-009: Mantener Sesión Activa

**Épica**: E2 - Autenticación y Autorización  
**Prioridad**: 🔴 Alta  
**Story Points**: 3  
**Asignado a**: @Emaj0221

**Historia**:
```
Como usuario autenticado
Quiero que mi sesión se mantenga activa
Para no tener que iniciar sesión constantemente
```

**Criterios de Aceptación**:
- [ ] Endpoint POST `/api/auth/refresh` creado
- [ ] Request incluye refresh token
- [ ] Validación del refresh token en Redis
- [ ] Nuevo access token generado
- [ ] Response incluye:
  - Nuevo accessToken
  - expiresIn
- [ ] Errores manejados:
  - Refresh token inválido (401)
  - Refresh token expirado (401)
- [ ] Frontend intercepta 401 y refresca automáticamente
- [ ] Test de refresh token

**Definición de Done**:
- [ ] Endpoint implementado
- [ ] Refresh automático funciona
- [ ] Tests pasan
- [ ] Documentado

---

### US-010: Cerrar Sesión

**Épica**: E2 - Autenticación y Autorización  
**Prioridad**: 🔴 Alta  
**Story Points**: 2  
**Asignado a**: @Emaj0221

**Historia**:
```
Como usuario autenticado
Quiero poder cerrar sesión
Para proteger mi cuenta
```

**Criterios de Aceptación**:
- [ ] Endpoint POST `/api/auth/logout` creado
- [ ] Requiere autenticación (JWT)
- [ ] Refresh token eliminado de Redis
- [ ] Access token agregado a blacklist (Redis) hasta expiración
- [ ] Response: 204 No Content
- [ ] Frontend limpia tokens del localStorage
- [ ] Frontend redirige a login
- [ ] Test de logout

**Definición de Done**:
- [ ] Endpoint implementado
- [ ] Tokens invalidados
- [ ] Tests pasan
- [ ] Frontend integrado

---

## 📊 Resumen de Story Points

### Sprint 0
| Historia | Story Points | Asignado |
|----------|--------------|----------|
| US-001 | 5 | @luthors |
| US-002 | 3 | @Emaj0221 |
| US-003 | 3 | @Lazarillo777 |
| US-004 | 5 | @marvalsar |
| US-005 | 2 | @luthors |
| US-006 | 3 | @luthors |
| **Total** | **21** | |

### Sprint 1
| Historia | Story Points | Asignado |
|----------|--------------|----------|
| US-007 | 3 | @Emaj0221 |
| US-008 | 5 | @Emaj0221 |
| US-009 | 3 | @Emaj0221 |
| US-010 | 2 | @Emaj0221 |
| **Total** | **13** | |

---

**Nota**: Las historias restantes (US-011 en adelante) se detallarán en sprints posteriores.

**Última actualización**: 25 de Noviembre de 2024
