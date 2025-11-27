# Decisiones Técnicas del Proyecto
## Sistema de Gestión de Emergencias Médicas

### 📋 Resumen de Decisiones

Este documento consolida las decisiones técnicas clave tomadas para el proyecto.

---

## 🎯 Stack Tecnológico Confirmado

### Backend
- **Lenguaje**: Java 17 LTS
- **Framework**: Spring Boot 3.2+
- **Build Tool**: Maven 3.8+
- **Base de Datos**: MySQL 8.0+
- **Caché**: Redis 7+
- **Message Queue**: RabbitMQ 3+ (opcional, para casos avanzados)

### Frontend
- **Framework**: React 18+
- **Lenguaje**: TypeScript 5+
- **UI Library**: Material-UI (MUI) v5
- **State Management**: Zustand (principal) / Redux Toolkit (alternativa)
- **Routing**: React Router v6
- **Build Tool**: Vite 5+
- **Maps**: React-Leaflet
- **Charts**: Chart.js + react-chartjs-2

### Infraestructura
- **Containerización**: Docker + Docker Compose
- **Desarrollo**: Docker-First desde día 1
- **Reverse Proxy**: Nginx (producción)
- **Monitoreo**: Prometheus + Grafana (opcional)

---

## 🔄 Enfoque de Concurrencia (Simplificado)

### Principio
**Mantener la concurrencia simple y predecible**, usando mecanismos nativos de Spring y JPA.

### Estrategias

#### 1. Optimistic Locking (Principal)
**Uso**: Para la mayoría de operaciones (emergencias, pacientes, usuarios)

```java
@Entity
public class Emergency {
    @Id
    private Long id;
    
    @Version  // Optimistic locking
    private Long version;
    
    // ... campos
}
```

**Ventajas**:
- Simple de implementar
- Buen rendimiento
- Suficiente para la mayoría de casos

#### 2. Pessimistic Locking (Específico)
**Uso**: Solo para asignación de ambulancias (operación crítica)

```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Ambulance a WHERE a.id = :id")
Optional<Ambulance> findByIdForUpdate(@Param("id") Long id);
```

**Por qué**: Evitar asignación doble de ambulancias

#### 3. Transacciones con @Transactional
**Uso**: Todas las operaciones de escritura

```java
@Service
public class EmergencyService {
    
    @Transactional
    public Emergency createEmergency(EmergencyDTO dto) {
        // Lógica transaccional
    }
}
```

#### 4. Async para Notificaciones
**Uso**: Operaciones no bloqueantes (emails, notificaciones)

```java
@Async
public void sendNotification(Notification notification) {
    // Envío asíncrono
}
```

### Lo que NO usaremos (por simplicidad)
- ❌ Distributed Locks con Redis (innecesario para MVP)
- ❌ Saga Pattern (complejidad excesiva)
- ❌ Event Sourcing (overkill)
- ❌ Semaphores, CountDownLatch (casos específicos solo si necesario)

---

## 🐳 Desarrollo Docker-First

### Filosofía
**Todo el desarrollo se hace en contenedores desde el día 1**

### Setup Inicial (3 comandos)
```bash
git clone <repo-url>
cp .env.example .env
docker-compose up -d
```

### Servicios en Docker Compose
1. **MySQL** - Base de datos principal
2. **Redis** - Caché y sesiones
3. **RabbitMQ** - Cola de mensajes (opcional)
4. **Backend** - Spring Boot con hot reload
5. **Frontend** - React + Vite con HMR
6. **Adminer** - UI para base de datos

### Ventajas
- ✅ Setup en minutos
- ✅ Entorno consistente
- ✅ No requiere instalaciones locales
- ✅ Paridad dev/prod
- ✅ Hot reload funcional

---

## 🎨 Frontend - React

### Por qué React
- ✅ Ecosistema maduro y amplio
- ✅ Excelente para aplicaciones en tiempo real
- ✅ Material-UI proporciona componentes profesionales
- ✅ Gran comunidad y recursos
- ✅ Fácil integración con WebSocket

### Estructura de Componentes
```
src/
├── components/
│   ├── common/          # Componentes reutilizables
│   ├── emergency/       # Componentes de emergencias
│   ├── dispatch/        # Componentes de despacho
│   └── maps/            # Componentes de mapas
├── pages/
│   ├── Dashboard/
│   ├── EmergencyList/
│   └── DispatchMap/
├── services/
│   ├── api.ts          # Cliente Axios
│   ├── websocket.ts    # Cliente WebSocket
│   └── auth.ts         # Autenticación
├── store/              # Zustand stores
├── hooks/              # Custom hooks
└── types/              # TypeScript types
```

### Material-UI (MUI)
- Componentes: Button, Card, Table, Dialog, Drawer, etc.
- Sistema de theming personalizado
- Responsive por defecto
- Accesibilidad integrada

---

## 🗄️ Base de Datos - MySQL

### Por qué MySQL
- ✅ Confiable y probado en producción
- ✅ Excelente para datos relacionales
- ✅ Soporte para transacciones ACID
- ✅ Índices espaciales para geolocalización
- ✅ Amplia documentación y comunidad

### Características Utilizadas
- **InnoDB Engine**: Transacciones ACID
- **Spatial Indexes**: Para búsquedas geográficas
- **Optimistic Locking**: Columna `version`
- **Triggers**: Cálculo automático de tiempos
- **Views**: Consultas complejas simplificadas
- **Stored Procedures**: Lógica de asignación

### Tablas Principales (18 tablas)
1. `emergency` - Emergencias
2. `patient` - Pacientes
3. `dispatch` - Despachos
4. `ambulance` - Ambulancias
5. `paramedic` - Paramédicos
6. `hospital` - Hospitales
7. `user` - Usuarios del sistema
8. Y más...

---

## 🔐 Seguridad

### Autenticación
- JWT Tokens
- Spring Security
- Refresh tokens
- Session management con Redis

### Autorización
- Role-Based Access Control (RBAC)
- Roles: ADMIN, OPERATOR, DISPATCHER, PARAMEDIC, SUPERVISOR
- Method-level security con `@PreAuthorize`

### Datos Sensibles
- Passwords hasheados (BCrypt)
- Variables de entorno para secretos
- HTTPS en producción
- Auditoría de operaciones críticas

---

## 📊 Arquitectura

### Patrón: Layered Architecture

```
┌─────────────────────────────┐
│   Presentation Layer        │  React + MUI
├─────────────────────────────┤
│   API Layer                 │  REST Controllers + WebSocket
├─────────────────────────────┤
│   Business Logic Layer      │  Services
├─────────────────────────────┤
│   Data Access Layer         │  Repositories (JPA)
├─────────────────────────────┤
│   Infrastructure Layer      │  MySQL, Redis, RabbitMQ
└─────────────────────────────┘
```

### Comunicación
- **REST API**: Operaciones CRUD
- **WebSocket**: Actualizaciones en tiempo real
- **Message Queue**: Procesamiento asíncrono (opcional)

---

## 🚀 Roadmap de Implementación

### Fase 1: Setup (Semana 1)
- [x] Documentación completa
- [ ] Estructura de proyecto
- [ ] Docker Compose configurado
- [ ] Base de datos inicializada

### Fase 2: Backend Core (Semanas 2-4)
- [ ] Modelos de datos (JPA entities)
- [ ] Repositories
- [ ] Services básicos
- [ ] REST API endpoints
- [ ] Autenticación JWT

### Fase 3: Frontend Core (Semanas 3-5)
- [ ] Setup React + Vite
- [ ] Componentes base con MUI
- [ ] Routing
- [ ] Integración con API
- [ ] Autenticación

### Fase 4: Funcionalidades Principales (Semanas 5-8)
- [ ] Gestión de emergencias
- [ ] Asignación de ambulancias
- [ ] Mapa en tiempo real
- [ ] WebSocket para actualizaciones
- [ ] Dashboard de métricas

### Fase 5: Testing y Refinamiento (Semanas 9-10)
- [ ] Tests unitarios
- [ ] Tests de integración
- [ ] Tests de concurrencia
- [ ] Optimización de rendimiento

### Fase 6: Despliegue (Semana 11-12)
- [ ] Docker Compose para producción
- [ ] CI/CD pipeline
- [ ] Monitoreo
- [ ] Documentación de despliegue

---

## 📝 Convenciones de Código

### Backend (Java)
- **Naming**: CamelCase para clases, camelCase para métodos
- **Packages**: `com.emergency.{module}.{layer}`
- **DTOs**: Separados de entities
- **Exceptions**: Custom exceptions por módulo
- **Logging**: SLF4J con Logback

### Frontend (TypeScript)
- **Naming**: PascalCase para componentes, camelCase para funciones
- **Files**: PascalCase para componentes, kebab-case para utilities
- **Exports**: Named exports preferidos
- **Types**: Interfaces para props, types para unions
- **Hooks**: Prefijo `use`

### Git
- **Branches**: `feature/`, `bugfix/`, `hotfix/`
- **Commits**: Conventional Commits
  - `feat:`, `fix:`, `docs:`, `refactor:`, `test:`
- **PRs**: Template con descripción, testing, screenshots

---

## 🎯 Métricas de Éxito

### Performance
- Tiempo de respuesta API: < 200ms (p95)
- Tiempo de carga inicial: < 2s
- Tiempo de asignación: < 30s

### Calidad
- Cobertura de tests: > 70%
- Bugs críticos: 0
- Code review: 100% de PRs

### Usabilidad
- Tiempo de registro de emergencia: < 60s
- Satisfacción de usuario: > 4/5
- Tasa de error en formularios: < 5%

---

## 📚 Referencias

- [Documentación completa](./README.md)
- [Docker-First Development](./08-DOCKER-FIRST-DEVELOPMENT.md)
- [Stack Tecnológico](./02-STACK-TECNOLOGICO-SKILLS.md)
- [Arquitectura](./03-ARQUITECTURA-SISTEMA.md)
- [Modelo de Datos](./04-MODELO-DATOS-SCHEMA-BD.md)

---

**Última actualización**: 25 de Noviembre de 2024

**Estado**: ✅ Documentación completa - Listo para comenzar implementación
