# Patrones de Concurrencia y Manejo de Transacciones
## Sistema de Gestión de Emergencias Médicas

### 🔄 Introducción a la Concurrencia

En un sistema de gestión de emergencias médicas, múltiples operadores, despachadores y paramédicos interactúan simultáneamente con el sistema. Es crítico manejar correctamente la concurrencia para evitar:

- **Asignación doble de ambulancias**: Dos emergencias asignadas a la misma ambulancia
- **Condiciones de carrera**: Múltiples usuarios modificando el mismo recurso
- **Pérdida de actualizaciones**: Cambios sobrescritos por operaciones concurrentes
- **Deadlocks**: Bloqueos mutuos que paralizan el sistema
- **Inconsistencia de datos**: Estado inválido debido a operaciones parciales

---

### 🎯 Escenarios de Concurrencia Críticos

#### Escenario 1: Asignación de Ambulancia

**Problema:**
```
Tiempo  | Despachador A                | Despachador B
--------|------------------------------|-----------------------------
T1      | Lee ambulancia AMB-001       |
T2      | Verifica: DISPONIBLE         |
T3      |                              | Lee ambulancia AMB-001
T4      |                              | Verifica: DISPONIBLE
T5      | Asigna a Emergencia E1       |
T6      |                              | Asigna a Emergencia E2
T7      | Guarda: AMB-001 → E1         |
T8      |                              | Guarda: AMB-001 → E2
        | ❌ CONFLICTO: Ambulancia asignada dos veces
```

**Solución: Pessimistic Locking**

```java
@Service
@Transactional
public class DispatchService {
    
    @Autowired
    private AmbulanceRepository ambulanceRepository;
    
    @Autowired
    private DispatchRepository dispatchRepository;
    
    public Dispatch assignAmbulance(Long emergencyId, Long ambulanceId) {
        // Bloquear ambulancia para escritura
        Ambulance ambulance = ambulanceRepository
            .findById(ambulanceId, LockModeType.PESSIMISTIC_WRITE)
            .orElseThrow(() -> new NotFoundException("Ambulance not found"));
        
        // Verificar disponibilidad dentro del lock
        if (ambulance.getStatus() != AmbulanceStatus.AVAILABLE) {
            throw new BusinessException("Ambulance not available");
        }
        
        // Cambiar estado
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

**Repository con Lock:**

```java
public interface AmbulanceRepository extends JpaRepository<Ambulance, Long> {
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Ambulance a WHERE a.id = :id")
    Optional<Ambulance> findById(@Param("id") Long id, LockModeType lockMode);
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Ambulance a WHERE a.status = 'AVAILABLE' " +
           "ORDER BY ST_Distance_Sphere(point(a.longitude, a.latitude), " +
           "point(:lon, :lat)) LIMIT 1")
    Optional<Ambulance> findNearestAvailableWithLock(
        @Param("lat") double lat, 
        @Param("lon") double lon
    );
}
```

---

#### Escenario 2: Actualización de Estado de Emergencia

**Problema:**
```
Tiempo  | Operador                     | Sistema Auto-Asignación
--------|------------------------------|-----------------------------
T1      | Lee emergencia E1            |
T2      | Estado: PENDING              |
T3      |                              | Lee emergencia E1
T4      |                              | Estado: PENDING
T5      | Actualiza a CANCELLED        |
T6      |                              | Asigna ambulancia
T7      | Guarda: E1 → CANCELLED       |
T8      |                              | Guarda: E1 → ASSIGNED
        | ❌ CONFLICTO: Estado inconsistente
```

**Solución: Optimistic Locking**

```java
@Entity
@Table(name = "emergency")
public class Emergency {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Version
    private Long version; // Optimistic locking
    
    @Enumerated(EnumType.STRING)
    private EmergencyStatus status;
    
    // ... otros campos
}
```

```java
@Service
public class EmergencyService {
    
    @Autowired
    private EmergencyRepository emergencyRepository;
    
    @Transactional
    public Emergency updateStatus(Long emergencyId, EmergencyStatus newStatus) {
        Emergency emergency = emergencyRepository.findById(emergencyId)
            .orElseThrow(() -> new NotFoundException("Emergency not found"));
        
        // Validar transición de estado
        if (!isValidTransition(emergency.getStatus(), newStatus)) {
            throw new BusinessException("Invalid status transition");
        }
        
        emergency.setStatus(newStatus);
        
        try {
            return emergencyRepository.save(emergency);
        } catch (OptimisticLockingFailureException e) {
            // Retry logic
            throw new ConcurrencyException("Emergency was modified by another user. Please refresh and try again.");
        }
    }
    
    private boolean isValidTransition(EmergencyStatus from, EmergencyStatus to) {
        // Definir transiciones válidas
        return switch (from) {
            case PENDING -> to == EmergencyStatus.ASSIGNED || to == EmergencyStatus.CANCELLED;
            case ASSIGNED -> to == EmergencyStatus.IN_ROUTE || to == EmergencyStatus.CANCELLED;
            case IN_ROUTE -> to == EmergencyStatus.ON_SCENE;
            case ON_SCENE -> to == EmergencyStatus.TRANSPORTING;
            case TRANSPORTING -> to == EmergencyStatus.ARRIVED_HOSPITAL;
            case ARRIVED_HOSPITAL -> to == EmergencyStatus.COMPLETED;
            default -> false;
        };
    }
}
```

---

### 🔒 Tipos de Locks en JPA

#### 1. Optimistic Locking (Bloqueo Optimista)

**Cuándo usar:**
- Baja probabilidad de conflictos
- Lecturas frecuentes, escrituras ocasionales
- Mejor rendimiento

**Implementación:**

```java
@Entity
public class Patient {
    @Id
    private Long id;
    
    @Version
    private Long version;
    
    private String firstName;
    private String lastName;
}
```

**Manejo de conflictos:**

```java
@Service
public class PatientService {
    
    @Retryable(
        value = OptimisticLockingFailureException.class,
        maxAttempts = 3,
        backoff = @Backoff(delay = 100)
    )
    @Transactional
    public Patient updatePatient(Long id, PatientDTO dto) {
        Patient patient = patientRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Patient not found"));
        
        patient.setFirstName(dto.getFirstName());
        patient.setLastName(dto.getLastName());
        
        return patientRepository.save(patient);
    }
}
```

---

#### 2. Pessimistic Locking (Bloqueo Pesimista)

**Cuándo usar:**
- Alta probabilidad de conflictos
- Operaciones críticas (asignación de recursos)
- Necesidad de garantizar exclusividad

**Tipos:**

##### PESSIMISTIC_READ
```java
// Permite lecturas concurrentes, bloquea escrituras
@Lock(LockModeType.PESSIMISTIC_READ)
@Query("SELECT a FROM Ambulance a WHERE a.id = :id")
Optional<Ambulance> findByIdForRead(@Param("id") Long id);
```

##### PESSIMISTIC_WRITE
```java
// Bloquea lecturas y escrituras
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Ambulance a WHERE a.id = :id")
Optional<Ambulance> findByIdForUpdate(@Param("id") Long id);
```

##### PESSIMISTIC_FORCE_INCREMENT
```java
// Incrementa version incluso en lecturas
@Lock(LockModeType.PESSIMISTIC_FORCE_INCREMENT)
@Query("SELECT e FROM Emergency e WHERE e.id = :id")
Optional<Emergency> findByIdWithForceIncrement(@Param("id") Long id);
```

**Timeout de Lock:**

```java
@QueryHints({
    @QueryHint(name = "javax.persistence.lock.timeout", value = "5000") // 5 segundos
})
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT a FROM Ambulance a WHERE a.id = :id")
Optional<Ambulance> findByIdWithTimeout(@Param("id") Long id);
```

---

### 🔐 Distributed Locks con Redis

Para operaciones que requieren coordinación entre múltiples instancias de la aplicación:

#### Configuración de Redisson

```xml
<dependency>
    <groupId>org.redisson</groupId>
    <artifactId>redisson-spring-boot-starter</artifactId>
    <version>3.24.3</version>
</dependency>
```

```java
@Configuration
public class RedissonConfig {
    
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
            .setAddress("redis://localhost:6379")
            .setPassword("your_password")
            .setConnectionPoolSize(10)
            .setConnectionMinimumIdleSize(5);
        
        return Redisson.create(config);
    }
}
```

#### Uso de Distributed Lock

```java
@Service
public class DispatchService {
    
    @Autowired
    private RedissonClient redissonClient;
    
    public Dispatch autoAssignAmbulance(Long emergencyId) {
        String lockKey = "emergency:assign:" + emergencyId;
        RLock lock = redissonClient.getLock(lockKey);
        
        try {
            // Intentar adquirir lock por 10 segundos, auto-release en 30 segundos
            boolean acquired = lock.tryLock(10, 30, TimeUnit.SECONDS);
            
            if (!acquired) {
                throw new ConcurrencyException("Could not acquire lock for emergency assignment");
            }
            
            try {
                // Lógica de asignación
                return performAutoAssignment(emergencyId);
            } finally {
                // Liberar lock
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConcurrencyException("Lock acquisition interrupted", e);
        }
    }
    
    private Dispatch performAutoAssignment(Long emergencyId) {
        // Implementación de asignación automática
        Emergency emergency = emergencyRepository.findById(emergencyId)
            .orElseThrow(() -> new NotFoundException("Emergency not found"));
        
        Ambulance ambulance = findBestAmbulance(emergency.getLocation());
        
        return assignAmbulanceToEmergency(emergency, ambulance);
    }
}
```

---

### ⚡ Procesamiento Asíncrono

#### Configuración de Async

```java
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Bean(name = "emergencyExecutor")
    public Executor emergencyExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("emergency-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
    
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(5);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("notification-");
        executor.initialize();
        return executor;
    }
}
```

#### Métodos Asíncronos

```java
@Service
public class NotificationService {
    
    @Async("notificationExecutor")
    public CompletableFuture<Void> sendNotifications(Dispatch dispatch) {
        // Enviar notificaciones sin bloquear
        sendWebSocketNotification(dispatch);
        sendEmailNotification(dispatch);
        sendSMSNotification(dispatch);
        
        return CompletableFuture.completedFuture(null);
    }
    
    @Async("notificationExecutor")
    public void sendEmergencyAlert(Emergency emergency) {
        // Procesamiento asíncrono de alertas críticas
        if (emergency.getPriority() == PriorityLevel.CRITICAL) {
            sendUrgentAlerts(emergency);
        }
    }
}
```

#### Composición de Futures

```java
@Service
public class EmergencyService {
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private AnalyticsService analyticsService;
    
    public void processEmergency(Emergency emergency) {
        // Ejecutar múltiples operaciones asíncronas en paralelo
        CompletableFuture<Void> notificationFuture = 
            notificationService.sendNotifications(emergency);
        
        CompletableFuture<Void> analyticsFuture = 
            analyticsService.recordEmergencyAsync(emergency);
        
        // Esperar a que ambas completen
        CompletableFuture.allOf(notificationFuture, analyticsFuture)
            .thenRun(() -> {
                log.info("All async operations completed for emergency {}", emergency.getId());
            })
            .exceptionally(ex -> {
                log.error("Error in async operations", ex);
                return null;
            });
    }
}
```

---

### 📨 Message Queue con RabbitMQ

#### Configuración

```java
@Configuration
public class RabbitMQConfig {
    
    public static final String EMERGENCY_EXCHANGE = "emergency.exchange";
    public static final String EMERGENCY_QUEUE = "emergency.queue";
    public static final String CRITICAL_QUEUE = "emergency.critical.queue";
    public static final String HIGH_QUEUE = "emergency.high.queue";
    
    @Bean
    public TopicExchange emergencyExchange() {
        return new TopicExchange(EMERGENCY_EXCHANGE);
    }
    
    @Bean
    public Queue criticalQueue() {
        return QueueBuilder.durable(CRITICAL_QUEUE)
            .withArgument("x-max-priority", 10)
            .build();
    }
    
    @Bean
    public Queue highQueue() {
        return QueueBuilder.durable(HIGH_QUEUE)
            .withArgument("x-max-priority", 5)
            .build();
    }
    
    @Bean
    public Binding criticalBinding() {
        return BindingBuilder
            .bind(criticalQueue())
            .to(emergencyExchange())
            .with("emergency.priority.CRITICAL");
    }
    
    @Bean
    public Binding highBinding() {
        return BindingBuilder
            .bind(highQueue())
            .to(emergencyExchange())
            .with("emergency.priority.HIGH");
    }
}
```

#### Producer

```java
@Service
public class EmergencyQueueService {
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    public void queueEmergency(Emergency emergency) {
        EmergencyMessage message = new EmergencyMessage(
            emergency.getId(),
            emergency.getPriority(),
            emergency.getLocation(),
            emergency.getEmergencyType()
        );
        
        String routingKey = "emergency.priority." + emergency.getPriority();
        
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EMERGENCY_EXCHANGE,
            routingKey,
            message,
            msg -> {
                // Establecer prioridad del mensaje
                msg.getMessageProperties().setPriority(getPriorityValue(emergency.getPriority()));
                return msg;
            }
        );
        
        log.info("Emergency {} queued with priority {}", emergency.getId(), emergency.getPriority());
    }
    
    private int getPriorityValue(PriorityLevel priority) {
        return switch (priority) {
            case CRITICAL -> 10;
            case HIGH -> 7;
            case MEDIUM -> 5;
            case LOW -> 3;
        };
    }
}
```

#### Consumer

```java
@Service
public class EmergencyConsumerService {
    
    @Autowired
    private DispatchService dispatchService;
    
    @RabbitListener(queues = RabbitMQConfig.CRITICAL_QUEUE, concurrency = "3-5")
    public void processCriticalEmergency(EmergencyMessage message) {
        log.info("Processing CRITICAL emergency: {}", message.getEmergencyId());
        
        try {
            dispatchService.autoAssignAmbulance(message.getEmergencyId());
        } catch (Exception e) {
            log.error("Error processing critical emergency", e);
            // Requeue o enviar a DLQ
            throw new AmqpRejectAndDontRequeueException("Failed to process emergency", e);
        }
    }
    
    @RabbitListener(queues = RabbitMQConfig.HIGH_QUEUE, concurrency = "2-3")
    public void processHighEmergency(EmergencyMessage message) {
        log.info("Processing HIGH emergency: {}", message.getEmergencyId());
        dispatchService.autoAssignAmbulance(message.getEmergencyId());
    }
}
```

---

### 🔄 Transacciones Distribuidas

#### Saga Pattern

Para operaciones que involucran múltiples servicios:

```java
@Service
public class EmergencySagaOrchestrator {
    
    @Autowired
    private EmergencyService emergencyService;
    
    @Autowired
    private DispatchService dispatchService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private AuditService auditService;
    
    public void executeEmergencyCreationSaga(EmergencyDTO dto) {
        Emergency emergency = null;
        Dispatch dispatch = null;
        
        try {
            // Paso 1: Crear emergencia
            emergency = emergencyService.createEmergency(dto);
            
            // Paso 2: Asignar ambulancia
            dispatch = dispatchService.autoAssignAmbulance(emergency.getId());
            
            // Paso 3: Enviar notificaciones
            notificationService.sendNotifications(dispatch);
            
            // Paso 4: Registrar auditoría
            auditService.logEmergencyCreated(emergency);
            
        } catch (Exception e) {
            // Compensación: Revertir operaciones
            compensate(emergency, dispatch);
            throw new SagaException("Emergency creation saga failed", e);
        }
    }
    
    private void compensate(Emergency emergency, Dispatch dispatch) {
        try {
            if (dispatch != null) {
                dispatchService.cancelDispatch(dispatch.getId());
            }
            
            if (emergency != null) {
                emergencyService.cancelEmergency(emergency.getId());
            }
        } catch (Exception e) {
            log.error("Compensation failed", e);
            // Enviar a manual review
        }
    }
}
```

---

### 🎯 Patrones de Concurrencia Avanzados

#### 1. Read-Write Lock

```java
@Service
public class AmbulanceLocationService {
    
    private final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    private final Map<Long, Location> ambulanceLocations = new ConcurrentHashMap<>();
    
    public void updateLocation(Long ambulanceId, Location location) {
        rwLock.writeLock().lock();
        try {
            ambulanceLocations.put(ambulanceId, location);
            // Actualizar en base de datos
            ambulanceRepository.updateLocation(ambulanceId, location);
        } finally {
            rwLock.writeLock().unlock();
        }
    }
    
    public Location getLocation(Long ambulanceId) {
        rwLock.readLock().lock();
        try {
            return ambulanceLocations.get(ambulanceId);
        } finally {
            rwLock.readLock().unlock();
        }
    }
    
    public List<Location> getAllLocations() {
        rwLock.readLock().lock();
        try {
            return new ArrayList<>(ambulanceLocations.values());
        } finally {
            rwLock.readLock().unlock();
        }
    }
}
```

---

#### 2. Semaphore para Rate Limiting

```java
@Service
public class EmergencyRateLimiter {
    
    private final Semaphore semaphore = new Semaphore(10); // Max 10 concurrent emergency creations
    
    public Emergency createEmergencyWithRateLimit(EmergencyDTO dto) throws InterruptedException {
        if (!semaphore.tryAcquire(5, TimeUnit.SECONDS)) {
            throw new RateLimitException("Too many concurrent emergency creations");
        }
        
        try {
            return emergencyService.createEmergency(dto);
        } finally {
            semaphore.release();
        }
    }
}
```

---

#### 3. CountDownLatch para Coordinación

```java
@Service
public class BulkDispatchService {
    
    public void dispatchMultipleEmergencies(List<Long> emergencyIds) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(emergencyIds.size());
        List<CompletableFuture<Dispatch>> futures = new ArrayList<>();
        
        for (Long emergencyId : emergencyIds) {
            CompletableFuture<Dispatch> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return dispatchService.autoAssignAmbulance(emergencyId);
                } finally {
                    latch.countDown();
                }
            });
            futures.add(future);
        }
        
        // Esperar a que todas completen (con timeout)
        boolean completed = latch.await(30, TimeUnit.SECONDS);
        
        if (!completed) {
            log.warn("Not all dispatches completed within timeout");
        }
        
        // Procesar resultados
        futures.forEach(future -> {
            try {
                Dispatch dispatch = future.get();
                log.info("Dispatch completed: {}", dispatch.getId());
            } catch (Exception e) {
                log.error("Dispatch failed", e);
            }
        });
    }
}
```

---

### 📊 Monitoreo de Concurrencia

#### Métricas con Micrometer

```java
@Service
public class MetricsService {
    
    private final MeterRegistry meterRegistry;
    private final Counter emergencyCreationCounter;
    private final Timer dispatchTimer;
    
    public MetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        this.emergencyCreationCounter = Counter.builder("emergency.created")
            .description("Number of emergencies created")
            .tag("type", "total")
            .register(meterRegistry);
        
        this.dispatchTimer = Timer.builder("dispatch.duration")
            .description("Time taken to dispatch ambulance")
            .register(meterRegistry);
    }
    
    public void recordEmergencyCreation() {
        emergencyCreationCounter.increment();
    }
    
    public void recordDispatchTime(Runnable operation) {
        dispatchTimer.record(operation);
    }
}
```

---

### ⚠️ Manejo de Errores de Concurrencia

```java
@ControllerAdvice
public class ConcurrencyExceptionHandler {
    
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleOptimisticLock(OptimisticLockingFailureException ex) {
        ErrorResponse error = new ErrorResponse(
            "CONCURRENCY_CONFLICT",
            "The resource was modified by another user. Please refresh and try again.",
            HttpStatus.CONFLICT.value()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handlePessimisticLock(PessimisticLockingFailureException ex) {
        ErrorResponse error = new ErrorResponse(
            "RESOURCE_LOCKED",
            "The resource is currently locked by another operation. Please try again.",
            HttpStatus.LOCKED.value()
        );
        return ResponseEntity.status(HttpStatus.LOCKED).body(error);
    }
    
    @ExceptionHandler(ConcurrencyException.class)
    public ResponseEntity<ErrorResponse> handleConcurrency(ConcurrencyException ex) {
        ErrorResponse error = new ErrorResponse(
            "CONCURRENCY_ERROR",
            ex.getMessage(),
            HttpStatus.CONFLICT.value()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
```

---

### 🧪 Testing de Concurrencia

```java
@SpringBootTest
public class ConcurrencyTest {
    
    @Autowired
    private DispatchService dispatchService;
    
    @Autowired
    private AmbulanceRepository ambulanceRepository;
    
    @Test
    public void testConcurrentAmbulanceAssignment() throws InterruptedException {
        // Crear ambulancia disponible
        Ambulance ambulance = createAvailableAmbulance();
        
        // Crear dos emergencias
        Long emergency1 = createEmergency();
        Long emergency2 = createEmergency();
        
        // Intentar asignar la misma ambulancia concurrentemente
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch latch = new CountDownLatch(2);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        
        executor.submit(() -> {
            try {
                dispatchService.assignAmbulance(emergency1, ambulance.getId());
                successCount.incrementAndGet();
            } catch (Exception e) {
                failureCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });
        
        executor.submit(() -> {
            try {
                dispatchService.assignAmbulance(emergency2, ambulance.getId());
                successCount.incrementAndGet();
            } catch (Exception e) {
                failureCount.incrementAndGet();
            } finally {
                latch.countDown();
            }
        });
        
        latch.await(10, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Verificar que solo una asignación fue exitosa
        assertEquals(1, successCount.get());
        assertEquals(1, failureCount.get());
    }
}
```

---

### 📚 Mejores Prácticas

1. **Usar el tipo de lock apropiado**
   - Optimistic para baja contención
   - Pessimistic para alta contención y operaciones críticas

2. **Establecer timeouts**
   - Evitar deadlocks
   - Liberar recursos rápidamente

3. **Minimizar el alcance de los locks**
   - Bloquear solo lo necesario
   - Liberar lo antes posible

4. **Usar transacciones apropiadamente**
   - Mantener transacciones cortas
   - Evitar operaciones lentas dentro de transacciones

5. **Implementar retry logic**
   - Para fallos de optimistic locking
   - Con backoff exponencial

6. **Monitorear y alertar**
   - Deadlocks
   - Lock timeouts
   - Contención alta

7. **Testing exhaustivo**
   - Tests de concurrencia
   - Load testing
   - Chaos engineering
