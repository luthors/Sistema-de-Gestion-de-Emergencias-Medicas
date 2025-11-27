# Arquitectura del Sistema
## Sistema de Gestión de Emergencias Médicas

### 🏛️ Arquitectura General

El sistema sigue una **arquitectura en capas (Layered Architecture)** con separación clara de responsabilidades, preparada para evolucionar hacia **microservicios** en el futuro.

```mermaid
graph TB
    subgraph "Presentation Layer"
        WEB[Web Application<br/>React/Angular]
        MOBILE[Mobile App<br/>Futuro]
    end
    
    subgraph "API Gateway Layer"
        GATEWAY[API Gateway<br/>Spring Cloud Gateway]
        AUTH[Authentication Service<br/>JWT/OAuth2]
    end
    
    subgraph "Application Layer"
        EMERGENCY_API[Emergency API<br/>REST + WebSocket]
        DISPATCH_API[Dispatch API<br/>REST]
        RESOURCE_API[Resource API<br/>REST]
        NOTIFICATION_API[Notification API<br/>WebSocket/SSE]
    end
    
    subgraph "Business Logic Layer"
        EMERGENCY_SVC[Emergency Service]
        DISPATCH_SVC[Dispatch Service]
        AMBULANCE_SVC[Ambulance Service]
        HOSPITAL_SVC[Hospital Service]
        NOTIFICATION_SVC[Notification Service]
        ANALYTICS_SVC[Analytics Service]
    end
    
    subgraph "Data Access Layer"
        REPO[Repositories<br/>Spring Data JPA]
    end
    
    subgraph "Infrastructure Layer"
        MYSQL[(MySQL<br/>Primary Database)]
        REDIS[(Redis<br/>Cache & Sessions)]
        QUEUE[Message Queue<br/>RabbitMQ/Kafka]
        STORAGE[File Storage<br/>S3/Local]
    end
    
    WEB --> GATEWAY
    MOBILE --> GATEWAY
    GATEWAY --> AUTH
    GATEWAY --> EMERGENCY_API
    GATEWAY --> DISPATCH_API
    GATEWAY --> RESOURCE_API
    GATEWAY --> NOTIFICATION_API
    
    EMERGENCY_API --> EMERGENCY_SVC
    DISPATCH_API --> DISPATCH_SVC
    RESOURCE_API --> AMBULANCE_SVC
    RESOURCE_API --> HOSPITAL_SVC
    NOTIFICATION_API --> NOTIFICATION_SVC
    
    EMERGENCY_SVC --> REPO
    DISPATCH_SVC --> REPO
    AMBULANCE_SVC --> REPO
    HOSPITAL_SVC --> REPO
    ANALYTICS_SVC --> REPO
    
    REPO --> MYSQL
    EMERGENCY_SVC --> REDIS
    DISPATCH_SVC --> REDIS
    NOTIFICATION_SVC --> QUEUE
    EMERGENCY_SVC --> QUEUE
```

---

### 📦 Estructura de Capas Detallada

#### 1. Presentation Layer (Capa de Presentación)

**Responsabilidad**: Interfaz de usuario y experiencia del usuario

**Componentes**:
- **Web Application**: SPA (Single Page Application) en React/Angular
- **Mobile Application**: Aplicación nativa o híbrida (futuro)
- **Admin Dashboard**: Panel de administración

**Tecnologías**:
- React 18+ / Angular 17+
- TypeScript
- Material-UI / Ant Design
- React Router / Angular Router
- Axios para HTTP
- Socket.io-client para WebSocket

---

#### 2. API Gateway Layer (Capa de Gateway)

**Responsabilidad**: Punto de entrada único, enrutamiento, autenticación, rate limiting

**Componentes**:
- **API Gateway**: Enrutamiento de solicitudes
- **Authentication Service**: Validación de tokens JWT
- **Rate Limiter**: Control de tasa de solicitudes
- **Load Balancer**: Distribución de carga

**Tecnologías**:
- Spring Cloud Gateway
- Spring Security
- Redis (para rate limiting)
- JWT

**Funcionalidades**:
- Routing dinámico
- Circuit Breaker (Resilience4j)
- Request/Response logging
- CORS handling
- API versioning

---

#### 3. Application Layer (Capa de Aplicación)

**Responsabilidad**: Exponer APIs REST y WebSocket, validación de entrada, transformación de datos

**Componentes**:

##### Emergency API
- `POST /api/v1/emergencies` - Crear emergencia
- `GET /api/v1/emergencies/{id}` - Obtener emergencia
- `PUT /api/v1/emergencies/{id}` - Actualizar emergencia
- `GET /api/v1/emergencies` - Listar emergencias (con filtros)
- `PATCH /api/v1/emergencies/{id}/status` - Cambiar estado

##### Dispatch API
- `POST /api/v1/dispatch/assign` - Asignar ambulancia
- `POST /api/v1/dispatch/auto-assign` - Asignación automática
- `GET /api/v1/dispatch/available-ambulances` - Ambulancias disponibles
- `PUT /api/v1/dispatch/{id}/reassign` - Reasignar ambulancia

##### Resource API
- `GET /api/v1/ambulances` - Listar ambulancias
- `POST /api/v1/ambulances` - Crear ambulancia
- `PUT /api/v1/ambulances/{id}` - Actualizar ambulancia
- `PATCH /api/v1/ambulances/{id}/status` - Cambiar estado
- `GET /api/v1/hospitals` - Listar hospitales
- `GET /api/v1/personnel` - Listar personal médico

##### Notification API (WebSocket)
- `/ws/notifications` - Canal de notificaciones en tiempo real
- `/ws/tracking` - Tracking de ambulancias en tiempo real
- `/ws/dashboard` - Actualizaciones de dashboard

**Patrón**: Controllers delgados, lógica en Services

---

#### 4. Business Logic Layer (Capa de Lógica de Negocio)

**Responsabilidad**: Lógica de negocio, reglas, validaciones, orquestación

**Servicios Principales**:

##### EmergencyService
```java
- createEmergency(EmergencyDTO): Emergency
- updateEmergencyStatus(Long id, EmergencyStatus): Emergency
- assignPriority(Emergency): PriorityLevel
- calculateETA(Location, Location): Duration
- getEmergencyHistory(Long patientId): List<Emergency>
```

##### DispatchService
```java
- autoAssignAmbulance(Emergency): Dispatch
- manualAssignAmbulance(Long emergencyId, Long ambulanceId): Dispatch
- findNearestAvailableAmbulance(Location): Optional<Ambulance>
- optimizeRouting(Dispatch): Route
- handleDispatchQueue(): void
```

##### AmbulanceService
```java
- updateAmbulanceStatus(Long id, AmbulanceStatus): Ambulance
- updateAmbulanceLocation(Long id, Location): Ambulance
- getAvailableAmbulances(): List<Ambulance>
- scheduleMaintenace(Long id, LocalDateTime): Maintenance
```

##### NotificationService
```java
- sendRealTimeNotification(Notification): void
- broadcastEmergencyUpdate(Emergency): void
- notifyDispatcher(Dispatch): void
- sendSMS(String phone, String message): void
- sendEmail(String email, String subject, String body): void
```

##### AnalyticsService
```java
- calculateAverageResponseTime(): Duration
- getEmergenciesByPriority(): Map<PriorityLevel, Long>
- getHotspotZones(): List<Zone>
- generatePerformanceReport(LocalDate, LocalDate): Report
```

**Patrones Aplicados**:
- Service Layer Pattern
- Transaction Management
- Event-Driven (Domain Events)
- Strategy Pattern (para algoritmos de asignación)

---

#### 5. Data Access Layer (Capa de Acceso a Datos)

**Responsabilidad**: Abstracción de persistencia, queries, transacciones

**Componentes**:

##### Repositories (Spring Data JPA)
```java
public interface EmergencyRepository extends JpaRepository<Emergency, Long> {
    List<Emergency> findByStatus(EmergencyStatus status);
    
    @Query("SELECT e FROM Emergency e WHERE e.priority = :priority 
            AND e.status = 'PENDING' ORDER BY e.createdAt ASC")
    List<Emergency> findPendingByPriority(@Param("priority") PriorityLevel priority);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Emergency> findByIdForUpdate(Long id);
}

public interface AmbulanceRepository extends JpaRepository<Ambulance, Long> {
    List<Ambulance> findByStatus(AmbulanceStatus status);
    
    @Query(value = "SELECT * FROM ambulances WHERE status = 'AVAILABLE' 
            ORDER BY ST_Distance_Sphere(point(longitude, latitude), 
            point(:lon, :lat)) LIMIT 5", nativeQuery = true)
    List<Ambulance> findNearestAvailable(@Param("lat") double lat, 
                                         @Param("lon") double lon);
}
```

**Patrones**:
- Repository Pattern
- Specification Pattern (para queries dinámicas)
- Unit of Work (transacciones)

---

#### 6. Infrastructure Layer (Capa de Infraestructura)

**Responsabilidad**: Servicios de infraestructura, persistencia, caché, mensajería

**Componentes**:

##### MySQL Database
- Almacenamiento principal
- Transacciones ACID
- Relaciones complejas
- Índices optimizados

##### Redis Cache
- Session storage
- Cache de datos frecuentes (hospitales, ambulancias disponibles)
- Rate limiting
- Pub/Sub para notificaciones

##### Message Queue (RabbitMQ/Kafka)
- Procesamiento asíncrono
- Event sourcing
- Desacoplamiento de servicios
- Retry mechanism

##### File Storage
- Almacenamiento de documentos
- Imágenes de incidentes
- Reportes generados

---

### 🔄 Patrones de Concurrencia

#### 1. Optimistic Locking (Bloqueo Optimista)

**Uso**: Actualizaciones poco frecuentes, baja contención

```java
@Entity
public class Ambulance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Version
    private Long version; // Optimistic locking
    
    @Enumerated(EnumType.STRING)
    private AmbulanceStatus status;
    
    // ... otros campos
}
```

**Ventajas**:
- No bloquea registros
- Mejor rendimiento en baja contención
- Previene lost updates

**Desventajas**:
- Puede fallar en alta contención
- Requiere retry logic

---

#### 2. Pessimistic Locking (Bloqueo Pesimista)

**Uso**: Asignación de ambulancias, alta contención

```java
@Service
public class DispatchService {
    
    @Transactional
    public Dispatch assignAmbulance(Long emergencyId, Long ambulanceId) {
        // Bloquear ambulancia para evitar asignación doble
        Ambulance ambulance = ambulanceRepository
            .findByIdWithLock(ambulanceId, LockModeType.PESSIMISTIC_WRITE)
            .orElseThrow(() -> new NotFoundException("Ambulance not found"));
        
        if (ambulance.getStatus() != AmbulanceStatus.AVAILABLE) {
            throw new BusinessException("Ambulance not available");
        }
        
        ambulance.setStatus(AmbulanceStatus.ASSIGNED);
        ambulanceRepository.save(ambulance);
        
        // Crear dispatch
        Dispatch dispatch = new Dispatch();
        dispatch.setEmergencyId(emergencyId);
        dispatch.setAmbulanceId(ambulanceId);
        dispatch.setAssignedAt(LocalDateTime.now());
        
        return dispatchRepository.save(dispatch);
    }
}
```

---

#### 3. Distributed Locks (Redis)

**Uso**: Operaciones críticas distribuidas

```java
@Service
public class DispatchService {
    
    @Autowired
    private RedissonClient redissonClient;
    
    public Dispatch autoAssignAmbulance(Long emergencyId) {
        RLock lock = redissonClient.getLock("emergency:" + emergencyId);
        
        try {
            // Intentar adquirir lock por 10 segundos, auto-release en 30 segundos
            if (lock.tryLock(10, 30, TimeUnit.SECONDS)) {
                try {
                    // Lógica de asignación
                    return performAssignment(emergencyId);
                } finally {
                    lock.unlock();
                }
            } else {
                throw new ConcurrencyException("Could not acquire lock");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConcurrencyException("Lock interrupted");
        }
    }
}
```

---

#### 4. Async Processing (Procesamiento Asíncrono)

**Uso**: Notificaciones, reportes, tareas no críticas

```java
@Service
public class NotificationService {
    
    @Async("notificationExecutor")
    public CompletableFuture<Void> sendNotificationAsync(Notification notification) {
        // Enviar notificación sin bloquear
        sendToWebSocket(notification);
        sendEmail(notification);
        sendSMS(notification);
        
        return CompletableFuture.completedFuture(null);
    }
}

@Configuration
public class AsyncConfig {
    
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("notification-");
        executor.initialize();
        return executor;
    }
}
```

---

#### 5. Message Queue Pattern

**Uso**: Procesamiento de emergencias en cola

```java
@Service
public class EmergencyQueueService {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void queueEmergency(Emergency emergency) {
        EmergencyMessage message = new EmergencyMessage(
            emergency.getId(),
            emergency.getPriority(),
            emergency.getLocation()
        );
        
        rabbitTemplate.convertAndSend(
            "emergency.exchange",
            "emergency.priority." + emergency.getPriority(),
            message
        );
    }
    
    @RabbitListener(queues = "emergency.critical.queue")
    public void processCriticalEmergency(EmergencyMessage message) {
        // Procesar emergencia crítica con máxima prioridad
        dispatchService.autoAssignAmbulance(message.getEmergencyId());
    }
}
```

---

### 🔐 Arquitectura de Seguridad

```mermaid
graph LR
    CLIENT[Client] --> GATEWAY[API Gateway]
    GATEWAY --> AUTH{Authentication}
    AUTH -->|Valid Token| AUTHZ{Authorization}
    AUTH -->|Invalid| REJECT[401 Unauthorized]
    AUTHZ -->|Authorized| SERVICE[Service]
    AUTHZ -->|Not Authorized| FORBIDDEN[403 Forbidden]
    SERVICE --> AUDIT[Audit Log]
```

#### Capas de Seguridad

1. **Authentication (Autenticación)**
   - JWT Tokens
   - Refresh Tokens
   - Session Management (Redis)

2. **Authorization (Autorización)**
   - Role-Based Access Control (RBAC)
   - Method-level security
   - Resource-level permissions

3. **Data Security**
   - Encryption at rest (MySQL)
   - Encryption in transit (HTTPS/TLS)
   - Sensitive data masking

4. **Audit & Logging**
   - Todas las operaciones críticas
   - Who, What, When, Where
   - Inmutable audit trail

---

### 📊 Arquitectura de Datos

#### Estrategia de Caché

```mermaid
graph TD
    REQUEST[Request] --> CACHE{Redis Cache}
    CACHE -->|Hit| RETURN[Return Cached Data]
    CACHE -->|Miss| DB[(MySQL)]
    DB --> UPDATE_CACHE[Update Cache]
    UPDATE_CACHE --> RETURN
```

**Cache Strategy**:
- **Cache-Aside**: Aplicación gestiona cache
- **TTL**: Time-to-live por tipo de dato
  - Hospitales: 1 hora
  - Ambulancias disponibles: 30 segundos
  - Personal: 15 minutos
  - Configuración: 24 horas

**Cache Invalidation**:
- Invalidación explícita en updates
- TTL automático
- Pub/Sub para invalidación distribuida

---

### 🚀 Escalabilidad

#### Horizontal Scaling

```mermaid
graph TB
    LB[Load Balancer] --> APP1[App Instance 1]
    LB --> APP2[App Instance 2]
    LB --> APP3[App Instance 3]
    APP1 --> DB_MASTER[(MySQL Master)]
    APP2 --> DB_MASTER
    APP3 --> DB_MASTER
    DB_MASTER --> DB_SLAVE1[(MySQL Slave 1)]
    DB_MASTER --> DB_SLAVE2[(MySQL Slave 2)]
    APP1 --> REDIS_CLUSTER[Redis Cluster]
    APP2 --> REDIS_CLUSTER
    APP3 --> REDIS_CLUSTER
```

**Estrategias**:
- Múltiples instancias de aplicación
- Load balancing (Nginx, HAProxy)
- Database replication (Master-Slave)
- Redis clustering
- Stateless services

---

### 🔄 Flujo de Datos Completo

#### Creación de Emergencia

```mermaid
sequenceDiagram
    participant Client
    participant Gateway
    participant EmergencyAPI
    participant EmergencyService
    participant DispatchService
    participant DB
    participant Queue
    participant NotificationService
    
    Client->>Gateway: POST /api/v1/emergencies
    Gateway->>Gateway: Validate JWT
    Gateway->>EmergencyAPI: Forward Request
    EmergencyAPI->>EmergencyAPI: Validate Input
    EmergencyAPI->>EmergencyService: createEmergency(dto)
    EmergencyService->>EmergencyService: Calculate Priority
    EmergencyService->>DB: Save Emergency
    DB-->>EmergencyService: Emergency Saved
    EmergencyService->>Queue: Publish EmergencyCreated Event
    Queue-->>DispatchService: Consume Event
    DispatchService->>DispatchService: Auto-assign Ambulance
    DispatchService->>DB: Save Dispatch
    DispatchService->>Queue: Publish AmbulanceAssigned Event
    Queue-->>NotificationService: Consume Event
    NotificationService->>Client: WebSocket Notification
    EmergencyService-->>EmergencyAPI: Return Emergency
    EmergencyAPI-->>Gateway: Return Response
    Gateway-->>Client: 201 Created
```

---

### 📈 Monitoreo y Observabilidad

```mermaid
graph TB
    APP[Application] --> METRICS[Micrometer Metrics]
    APP --> LOGS[Logback Logs]
    APP --> TRACES[Distributed Tracing]
    
    METRICS --> PROMETHEUS[Prometheus]
    LOGS --> LOGSTASH[Logstash]
    TRACES --> JAEGER[Jaeger]
    
    PROMETHEUS --> GRAFANA[Grafana Dashboard]
    LOGSTASH --> ELASTICSEARCH[Elasticsearch]
    ELASTICSEARCH --> KIBANA[Kibana]
    JAEGER --> GRAFANA
```

**Métricas Clave**:
- Request rate (req/s)
- Response time (p50, p95, p99)
- Error rate
- Active emergencies
- Available ambulances
- Database connection pool
- Cache hit rate
- Queue depth

---

### 🏗️ Evolución a Microservicios (Futuro)

```mermaid
graph TB
    subgraph "Microservices Architecture"
        EMERGENCY_MS[Emergency Service]
        DISPATCH_MS[Dispatch Service]
        AMBULANCE_MS[Ambulance Service]
        HOSPITAL_MS[Hospital Service]
        NOTIFICATION_MS[Notification Service]
        USER_MS[User Service]
    end
    
    subgraph "Infrastructure"
        SERVICE_REGISTRY[Service Registry<br/>Eureka]
        CONFIG_SERVER[Config Server]
        API_GATEWAY_MS[API Gateway]
    end
    
    API_GATEWAY_MS --> SERVICE_REGISTRY
    EMERGENCY_MS --> SERVICE_REGISTRY
    DISPATCH_MS --> SERVICE_REGISTRY
    AMBULANCE_MS --> SERVICE_REGISTRY
    
    EMERGENCY_MS --> CONFIG_SERVER
    DISPATCH_MS --> CONFIG_SERVER
```

**Beneficios**:
- Escalabilidad independiente
- Despliegue independiente
- Tecnologías heterogéneas
- Aislamiento de fallos
- Equipos autónomos

**Desafíos**:
- Complejidad operacional
- Distributed transactions
- Network latency
- Data consistency
