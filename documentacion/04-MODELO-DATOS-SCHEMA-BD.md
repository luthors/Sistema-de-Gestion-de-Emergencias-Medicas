# Modelo de Datos y Esquema de Base de Datos
## Sistema de Gestión de Emergencias Médicas

### 🗄️ Diagrama Entidad-Relación (ER)

```mermaid
erDiagram
    EMERGENCY ||--o{ DISPATCH : "has"
    EMERGENCY ||--o{ EMERGENCY_HISTORY : "tracks"
    EMERGENCY }o--|| PATIENT : "involves"
    EMERGENCY }o--|| CALLER : "reported_by"
    EMERGENCY }o--o| HOSPITAL : "destination"
    
    DISPATCH }o--|| AMBULANCE : "assigns"
    DISPATCH }o--|| PARAMEDIC : "assigns"
    DISPATCH ||--o{ DISPATCH_HISTORY : "tracks"
    
    AMBULANCE ||--o{ AMBULANCE_LOCATION_HISTORY : "tracks"
    AMBULANCE }o--|| AMBULANCE_TYPE : "is_of_type"
    AMBULANCE ||--o{ MAINTENANCE_RECORD : "has"
    AMBULANCE ||--o{ AMBULANCE_EQUIPMENT : "contains"
    
    PARAMEDIC }o--|| USER : "is"
    PARAMEDIC ||--o{ PARAMEDIC_SHIFT : "works"
    PARAMEDIC ||--o{ PARAMEDIC_CERTIFICATION : "has"
    
    HOSPITAL ||--o{ HOSPITAL_CAPACITY : "has"
    HOSPITAL ||--o{ HOSPITAL_SPECIALTY : "offers"
    
    USER }o--|| ROLE : "has"
    USER ||--o{ AUDIT_LOG : "performs"
    
    EQUIPMENT ||--o{ AMBULANCE_EQUIPMENT : "used_in"
```

---

### 📋 Tablas Principales

#### 1. EMERGENCY (Emergencias)

Tabla central que almacena todas las emergencias médicas.

```sql
CREATE TABLE emergency (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    emergency_code VARCHAR(20) UNIQUE NOT NULL COMMENT 'Código único: EMG-YYYYMMDD-XXXX',
    
    -- Información del Incidente
    priority_level ENUM('CRITICAL', 'HIGH', 'MEDIUM', 'LOW') NOT NULL,
    emergency_type VARCHAR(100) NOT NULL COMMENT 'Tipo: Accidente, Infarto, Trauma, etc.',
    description TEXT NOT NULL,
    
    -- Ubicación
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20),
    location_point POINT NOT NULL COMMENT 'Spatial index para búsquedas geográficas',
    
    -- Relaciones
    patient_id BIGINT,
    caller_id BIGINT NOT NULL,
    destination_hospital_id BIGINT,
    
    -- Estado y Tiempos
    status ENUM('PENDING', 'ASSIGNED', 'IN_ROUTE', 'ON_SCENE', 'TRANSPORTING', 
                'ARRIVED_HOSPITAL', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assigned_at TIMESTAMP NULL,
    arrived_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    
    -- Métricas
    response_time_seconds INT COMMENT 'Tiempo desde creación hasta asignación',
    arrival_time_seconds INT COMMENT 'Tiempo desde asignación hasta llegada',
    total_time_seconds INT COMMENT 'Tiempo total de atención',
    
    -- Notas y Observaciones
    notes TEXT,
    
    -- Auditoría
    created_by BIGINT NOT NULL,
    updated_by BIGINT,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0 COMMENT 'Optimistic locking',
    
    -- Índices
    INDEX idx_status (status),
    INDEX idx_priority (priority_level),
    INDEX idx_created_at (created_at),
    INDEX idx_patient (patient_id),
    SPATIAL INDEX idx_location (location_point),
    
    -- Foreign Keys
    FOREIGN KEY (patient_id) REFERENCES patient(id),
    FOREIGN KEY (caller_id) REFERENCES caller(id),
    FOREIGN KEY (destination_hospital_id) REFERENCES hospital(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 2. PATIENT (Pacientes)

```sql
CREATE TABLE patient (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Información Personal
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    gender ENUM('MALE', 'FEMALE', 'OTHER', 'UNKNOWN') NOT NULL DEFAULT 'UNKNOWN',
    
    -- Identificación
    national_id VARCHAR(50) UNIQUE COMMENT 'DNI, Cédula, etc.',
    
    -- Contacto
    phone VARCHAR(20),
    email VARCHAR(100),
    
    -- Dirección
    address VARCHAR(500),
    city VARCHAR(100),
    state VARCHAR(100),
    
    -- Información Médica
    blood_type ENUM('A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-', 'UNKNOWN'),
    allergies TEXT COMMENT 'Alergias conocidas',
    medical_conditions TEXT COMMENT 'Condiciones médicas preexistentes',
    medications TEXT COMMENT 'Medicamentos actuales',
    emergency_contact_name VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_national_id (national_id),
    INDEX idx_name (last_name, first_name),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 3. CALLER (Llamantes)

```sql
CREATE TABLE caller (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Información Personal
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    
    -- Relación con Paciente
    relationship_to_patient VARCHAR(100) COMMENT 'Familiar, Testigo, Mismo paciente, etc.',
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 4. DISPATCH (Despachos)

```sql
CREATE TABLE dispatch (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Relaciones
    emergency_id BIGINT NOT NULL,
    ambulance_id BIGINT NOT NULL,
    primary_paramedic_id BIGINT NOT NULL,
    secondary_paramedic_id BIGINT,
    
    -- Tipo de Asignación
    assignment_type ENUM('AUTOMATIC', 'MANUAL') NOT NULL,
    
    -- Estado
    status ENUM('ASSIGNED', 'ACCEPTED', 'REJECTED', 'EN_ROUTE', 'ON_SCENE', 
                'TRANSPORTING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'ASSIGNED',
    
    -- Tiempos
    assigned_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accepted_at TIMESTAMP NULL,
    departed_at TIMESTAMP NULL,
    arrived_scene_at TIMESTAMP NULL,
    departed_scene_at TIMESTAMP NULL,
    arrived_hospital_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    
    -- Distancia y Ruta
    estimated_distance_km DECIMAL(10, 2),
    actual_distance_km DECIMAL(10, 2),
    estimated_arrival_time INT COMMENT 'Minutos estimados',
    
    -- Notas
    dispatch_notes TEXT,
    cancellation_reason TEXT,
    
    -- Auditoría
    assigned_by BIGINT NOT NULL COMMENT 'Usuario que asignó',
    version BIGINT NOT NULL DEFAULT 0,
    
    -- Índices
    INDEX idx_emergency (emergency_id),
    INDEX idx_ambulance (ambulance_id),
    INDEX idx_status (status),
    INDEX idx_assigned_at (assigned_at),
    
    -- Foreign Keys
    FOREIGN KEY (emergency_id) REFERENCES emergency(id),
    FOREIGN KEY (ambulance_id) REFERENCES ambulance(id),
    FOREIGN KEY (primary_paramedic_id) REFERENCES paramedic(id),
    FOREIGN KEY (secondary_paramedic_id) REFERENCES paramedic(id),
    FOREIGN KEY (assigned_by) REFERENCES user(id),
    
    -- Constraint: Una ambulancia no puede tener múltiples despachos activos
    UNIQUE KEY uk_active_ambulance (ambulance_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 5. AMBULANCE (Ambulancias)

```sql
CREATE TABLE ambulance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Identificación
    unit_number VARCHAR(20) UNIQUE NOT NULL COMMENT 'Número de unidad: AMB-001',
    license_plate VARCHAR(20) UNIQUE NOT NULL,
    vin VARCHAR(50) UNIQUE COMMENT 'Vehicle Identification Number',
    
    -- Tipo y Modelo
    ambulance_type_id BIGINT NOT NULL,
    make VARCHAR(50) NOT NULL COMMENT 'Marca: Mercedes, Ford, etc.',
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    
    -- Estado
    status ENUM('AVAILABLE', 'ASSIGNED', 'EN_ROUTE', 'ON_SCENE', 'TRANSPORTING', 
                'RETURNING', 'MAINTENANCE', 'OUT_OF_SERVICE') NOT NULL DEFAULT 'AVAILABLE',
    
    -- Ubicación Actual
    current_latitude DECIMAL(10, 8),
    current_longitude DECIMAL(11, 8),
    current_location_point POINT,
    last_location_update TIMESTAMP NULL,
    
    -- Capacidad
    max_patients INT NOT NULL DEFAULT 1,
    
    -- Información Operacional
    fuel_level_percent INT,
    odometer_km INT,
    last_maintenance_date DATE,
    next_maintenance_date DATE,
    
    -- Base/Estación
    base_station VARCHAR(100),
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    
    -- Índices
    INDEX idx_status (status),
    INDEX idx_unit_number (unit_number),
    SPATIAL INDEX idx_current_location (current_location_point),
    INDEX idx_type (ambulance_type_id),
    
    -- Foreign Keys
    FOREIGN KEY (ambulance_type_id) REFERENCES ambulance_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 6. AMBULANCE_TYPE (Tipos de Ambulancia)

```sql
CREATE TABLE ambulance_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    name VARCHAR(100) UNIQUE NOT NULL COMMENT 'Básica, Avanzada, UCI Móvil, etc.',
    code VARCHAR(20) UNIQUE NOT NULL,
    description TEXT,
    
    -- Capacidades
    has_advanced_life_support BOOLEAN NOT NULL DEFAULT FALSE,
    has_basic_life_support BOOLEAN NOT NULL DEFAULT TRUE,
    has_intensive_care BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Prioridad de Asignación
    priority_score INT NOT NULL DEFAULT 1 COMMENT 'Mayor score = mayor capacidad',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 7. PARAMEDIC (Paramédicos)

```sql
CREATE TABLE paramedic (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Relación con Usuario
    user_id BIGINT UNIQUE NOT NULL,
    
    -- Información Profesional
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_expiry_date DATE NOT NULL,
    certification_level ENUM('EMT_BASIC', 'EMT_INTERMEDIATE', 'EMT_PARAMEDIC', 
                             'CRITICAL_CARE') NOT NULL,
    
    -- Especialidades
    specialties TEXT COMMENT 'JSON array de especialidades',
    
    -- Estado
    status ENUM('ACTIVE', 'ON_LEAVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    current_shift_status ENUM('ON_DUTY', 'OFF_DUTY', 'ON_BREAK') NOT NULL DEFAULT 'OFF_DUTY',
    
    -- Estadísticas
    total_emergencies_attended INT NOT NULL DEFAULT 0,
    average_rating DECIMAL(3, 2),
    
    -- Auditoría
    hired_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_license (license_number),
    
    -- Foreign Keys
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 8. PARAMEDIC_SHIFT (Turnos de Paramédicos)

```sql
CREATE TABLE paramedic_shift (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    paramedic_id BIGINT NOT NULL,
    
    -- Turno
    shift_date DATE NOT NULL,
    shift_type ENUM('MORNING', 'AFTERNOON', 'NIGHT', 'FULL_DAY') NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    
    -- Check-in/Check-out
    actual_start_time TIMESTAMP NULL,
    actual_end_time TIMESTAMP NULL,
    
    -- Estado
    status ENUM('SCHEDULED', 'ACTIVE', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    
    notes TEXT,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_paramedic (paramedic_id),
    INDEX idx_date (shift_date),
    INDEX idx_status (status),
    
    -- Foreign Keys
    FOREIGN KEY (paramedic_id) REFERENCES paramedic(id),
    
    -- Constraint: No overlapping shifts
    UNIQUE KEY uk_paramedic_shift (paramedic_id, shift_date, start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 9. HOSPITAL (Hospitales)

```sql
CREATE TABLE hospital (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Información Básica
    name VARCHAR(200) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    hospital_type ENUM('PUBLIC', 'PRIVATE', 'MILITARY', 'SPECIALIZED') NOT NULL,
    
    -- Contacto
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100),
    emergency_phone VARCHAR(20) NOT NULL,
    
    -- Ubicación
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20),
    location_point POINT NOT NULL,
    
    -- Capacidad
    total_beds INT NOT NULL,
    available_beds INT NOT NULL,
    emergency_beds INT NOT NULL,
    icu_beds INT NOT NULL,
    
    -- Estado
    status ENUM('OPERATIONAL', 'LIMITED_CAPACITY', 'FULL', 'CLOSED') NOT NULL DEFAULT 'OPERATIONAL',
    accepts_emergencies BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Horarios
    emergency_hours VARCHAR(100) COMMENT '24/7 o horarios específicos',
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_name (name),
    INDEX idx_status (status),
    SPATIAL INDEX idx_location (location_point),
    
    -- Check constraint
    CHECK (available_beds <= total_beds)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 10. HOSPITAL_SPECIALTY (Especialidades de Hospital)

```sql
CREATE TABLE hospital_specialty (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    hospital_id BIGINT NOT NULL,
    specialty_name VARCHAR(100) NOT NULL COMMENT 'Cardiología, Trauma, Pediatría, etc.',
    
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    capacity_level ENUM('HIGH', 'MEDIUM', 'LOW') NOT NULL DEFAULT 'MEDIUM',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_hospital (hospital_id),
    INDEX idx_specialty (specialty_name),
    
    -- Foreign Keys
    FOREIGN KEY (hospital_id) REFERENCES hospital(id),
    
    -- Unique constraint
    UNIQUE KEY uk_hospital_specialty (hospital_id, specialty_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 11. USER (Usuarios del Sistema)

```sql
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Credenciales
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    
    -- Información Personal
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    
    -- Rol
    role_id BIGINT NOT NULL,
    
    -- Estado
    status ENUM('ACTIVE', 'INACTIVE', 'LOCKED', 'PENDING_ACTIVATION') NOT NULL DEFAULT 'PENDING_ACTIVATION',
    
    -- Seguridad
    failed_login_attempts INT NOT NULL DEFAULT 0,
    last_login_at TIMESTAMP NULL,
    password_changed_at TIMESTAMP NULL,
    must_change_password BOOLEAN NOT NULL DEFAULT TRUE,
    
    -- Auditoría
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    created_by BIGINT,
    
    -- Índices
    INDEX idx_username (username),
    INDEX idx_email (email),
    INDEX idx_role (role_id),
    INDEX idx_status (status),
    
    -- Foreign Keys
    FOREIGN KEY (role_id) REFERENCES role(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 12. ROLE (Roles)

```sql
CREATE TABLE role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    name VARCHAR(50) UNIQUE NOT NULL COMMENT 'ADMIN, OPERATOR, DISPATCHER, PARAMEDIC, SUPERVISOR',
    description TEXT,
    
    -- Permisos (JSON)
    permissions JSON COMMENT 'Array de permisos',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 📊 Tablas de Historial y Auditoría

#### 13. EMERGENCY_HISTORY (Historial de Emergencias)

```sql
CREATE TABLE emergency_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    emergency_id BIGINT NOT NULL,
    
    -- Cambio de Estado
    previous_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    
    -- Detalles del Cambio
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    changed_by BIGINT NOT NULL,
    
    -- Notas
    notes TEXT,
    
    -- Índices
    INDEX idx_emergency (emergency_id),
    INDEX idx_changed_at (changed_at),
    
    -- Foreign Keys
    FOREIGN KEY (emergency_id) REFERENCES emergency(id),
    FOREIGN KEY (changed_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 14. AMBULANCE_LOCATION_HISTORY (Historial de Ubicación)

```sql
CREATE TABLE ambulance_location_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    ambulance_id BIGINT NOT NULL,
    
    -- Ubicación
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    location_point POINT NOT NULL,
    
    -- Velocidad y Dirección
    speed_kmh DECIMAL(5, 2),
    heading_degrees INT COMMENT '0-359 grados',
    
    -- Timestamp
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_ambulance (ambulance_id),
    INDEX idx_recorded_at (recorded_at),
    SPATIAL INDEX idx_location (location_point),
    
    -- Foreign Keys
    FOREIGN KEY (ambulance_id) REFERENCES ambulance(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
PARTITION BY RANGE (YEAR(recorded_at)) (
    PARTITION p2024 VALUES LESS THAN (2025),
    PARTITION p2025 VALUES LESS THAN (2026),
    PARTITION p2026 VALUES LESS THAN (2027),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

---

#### 15. AUDIT_LOG (Log de Auditoría)

```sql
CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Usuario y Acción
    user_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL COMMENT 'CREATE, UPDATE, DELETE, LOGIN, etc.',
    entity_type VARCHAR(100) NOT NULL COMMENT 'Emergency, Ambulance, User, etc.',
    entity_id BIGINT,
    
    -- Detalles
    description TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    
    -- Datos Anteriores y Nuevos (JSON)
    old_values JSON,
    new_values JSON,
    
    -- Timestamp
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_user (user_id),
    INDEX idx_entity (entity_type, entity_id),
    INDEX idx_created_at (created_at),
    INDEX idx_action (action),
    
    -- Foreign Keys
    FOREIGN KEY (user_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
PARTITION BY RANGE (YEAR(created_at)) (
    PARTITION p2024 VALUES LESS THAN (2025),
    PARTITION p2025 VALUES LESS THAN (2026),
    PARTITION p2026 VALUES LESS THAN (2027),
    PARTITION p_future VALUES LESS THAN MAXVALUE
);
```

---

### 🔧 Tablas Auxiliares

#### 16. EQUIPMENT (Equipamiento Médico)

```sql
CREATE TABLE equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    category VARCHAR(50) NOT NULL COMMENT 'Desfibrilador, Oxígeno, Camilla, etc.',
    description TEXT,
    
    is_required BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Equipamiento obligatorio',
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 17. AMBULANCE_EQUIPMENT (Equipamiento por Ambulancia)

```sql
CREATE TABLE ambulance_equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    ambulance_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    
    quantity INT NOT NULL DEFAULT 1,
    status ENUM('OPERATIONAL', 'NEEDS_MAINTENANCE', 'OUT_OF_SERVICE') NOT NULL DEFAULT 'OPERATIONAL',
    
    last_inspection_date DATE,
    next_inspection_date DATE,
    
    notes TEXT,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    
    -- Índices
    INDEX idx_ambulance (ambulance_id),
    INDEX idx_equipment (equipment_id),
    
    -- Foreign Keys
    FOREIGN KEY (ambulance_id) REFERENCES ambulance(id),
    FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    
    -- Unique constraint
    UNIQUE KEY uk_ambulance_equipment (ambulance_id, equipment_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

#### 18. MAINTENANCE_RECORD (Registros de Mantenimiento)

```sql
CREATE TABLE maintenance_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    ambulance_id BIGINT NOT NULL,
    
    -- Tipo de Mantenimiento
    maintenance_type ENUM('PREVENTIVE', 'CORRECTIVE', 'INSPECTION', 'EMERGENCY') NOT NULL,
    
    -- Fechas
    scheduled_date DATE NOT NULL,
    start_date TIMESTAMP NULL,
    end_date TIMESTAMP NULL,
    
    -- Detalles
    description TEXT NOT NULL,
    cost DECIMAL(10, 2),
    
    -- Proveedor
    service_provider VARCHAR(200),
    
    -- Estado
    status ENUM('SCHEDULED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    
    -- Notas
    notes TEXT,
    
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT NOT NULL,
    
    -- Índices
    INDEX idx_ambulance (ambulance_id),
    INDEX idx_scheduled_date (scheduled_date),
    INDEX idx_status (status),
    
    -- Foreign Keys
    FOREIGN KEY (ambulance_id) REFERENCES ambulance(id),
    FOREIGN KEY (created_by) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

### 📈 Vistas (Views)

#### Vista: Emergencias Activas

```sql
CREATE VIEW v_active_emergencies AS
SELECT 
    e.id,
    e.emergency_code,
    e.priority_level,
    e.emergency_type,
    e.status,
    e.address,
    e.city,
    e.latitude,
    e.longitude,
    CONCAT(p.first_name, ' ', p.last_name) AS patient_name,
    p.blood_type,
    d.ambulance_id,
    a.unit_number AS ambulance_unit,
    CONCAT(pm.first_name, ' ', pm.last_name) AS paramedic_name,
    e.created_at,
    TIMESTAMPDIFF(MINUTE, e.created_at, NOW()) AS elapsed_minutes
FROM emergency e
LEFT JOIN patient p ON e.patient_id = p.id
LEFT JOIN dispatch d ON e.id = d.emergency_id AND d.status NOT IN ('COMPLETED', 'CANCELLED')
LEFT JOIN ambulance a ON d.ambulance_id = a.id
LEFT JOIN paramedic para ON d.primary_paramedic_id = para.id
LEFT JOIN user pm ON para.user_id = pm.id
WHERE e.status NOT IN ('COMPLETED', 'CANCELLED')
ORDER BY 
    FIELD(e.priority_level, 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW'),
    e.created_at ASC;
```

---

#### Vista: Ambulancias Disponibles

```sql
CREATE VIEW v_available_ambulances AS
SELECT 
    a.id,
    a.unit_number,
    a.license_plate,
    a.status,
    at.name AS ambulance_type,
    at.has_advanced_life_support,
    a.current_latitude,
    a.current_longitude,
    a.base_station,
    a.fuel_level_percent,
    a.last_location_update,
    TIMESTAMPDIFF(MINUTE, a.last_location_update, NOW()) AS location_age_minutes
FROM ambulance a
INNER JOIN ambulance_type at ON a.ambulance_type_id = at.id
WHERE a.status = 'AVAILABLE'
    AND a.fuel_level_percent > 20
    AND a.next_maintenance_date > CURDATE()
ORDER BY at.priority_score DESC, a.unit_number;
```

---

#### Vista: Dashboard de Métricas

```sql
CREATE VIEW v_dashboard_metrics AS
SELECT 
    (SELECT COUNT(*) FROM emergency WHERE status = 'PENDING') AS pending_emergencies,
    (SELECT COUNT(*) FROM emergency WHERE status IN ('ASSIGNED', 'IN_ROUTE', 'ON_SCENE', 'TRANSPORTING')) AS active_emergencies,
    (SELECT COUNT(*) FROM ambulance WHERE status = 'AVAILABLE') AS available_ambulances,
    (SELECT COUNT(*) FROM ambulance WHERE status IN ('ASSIGNED', 'EN_ROUTE', 'ON_SCENE', 'TRANSPORTING')) AS busy_ambulances,
    (SELECT COUNT(*) FROM paramedic WHERE current_shift_status = 'ON_DUTY') AS on_duty_paramedics,
    (SELECT AVG(response_time_seconds) FROM emergency WHERE DATE(created_at) = CURDATE() AND response_time_seconds IS NOT NULL) AS avg_response_time_today,
    (SELECT COUNT(*) FROM emergency WHERE DATE(created_at) = CURDATE()) AS emergencies_today;
```

---

### 🔐 Stored Procedures

#### Procedimiento: Asignar Ambulancia Automáticamente

```sql
DELIMITER $$

CREATE PROCEDURE sp_auto_assign_ambulance(
    IN p_emergency_id BIGINT,
    IN p_assigned_by BIGINT,
    OUT p_dispatch_id BIGINT,
    OUT p_result_message VARCHAR(500)
)
BEGIN
    DECLARE v_ambulance_id BIGINT;
    DECLARE v_paramedic_id BIGINT;
    DECLARE v_emergency_lat DECIMAL(10,8);
    DECLARE v_emergency_lon DECIMAL(11,8);
    DECLARE v_error_msg VARCHAR(500);
    
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_result_message = 'Error en la asignación automática';
        SET p_dispatch_id = NULL;
    END;
    
    START TRANSACTION;
    
    -- Obtener ubicación de la emergencia
    SELECT latitude, longitude INTO v_emergency_lat, v_emergency_lon
    FROM emergency
    WHERE id = p_emergency_id
    FOR UPDATE;
    
    -- Buscar ambulancia más cercana disponible
    SELECT id INTO v_ambulance_id
    FROM ambulance
    WHERE status = 'AVAILABLE'
        AND fuel_level_percent > 20
        AND next_maintenance_date > CURDATE()
    ORDER BY ST_Distance_Sphere(
        point(current_longitude, current_latitude),
        point(v_emergency_lon, v_emergency_lat)
    )
    LIMIT 1
    FOR UPDATE;
    
    IF v_ambulance_id IS NULL THEN
        ROLLBACK;
        SET p_result_message = 'No hay ambulancias disponibles';
        SET p_dispatch_id = NULL;
    ELSE
        -- Buscar paramédico disponible
        SELECT p.id INTO v_paramedic_id
        FROM paramedic p
        WHERE p.status = 'ACTIVE'
            AND p.current_shift_status = 'ON_DUTY'
            AND NOT EXISTS (
                SELECT 1 FROM dispatch d
                WHERE d.primary_paramedic_id = p.id
                    AND d.status NOT IN ('COMPLETED', 'CANCELLED')
            )
        LIMIT 1
        FOR UPDATE;
        
        IF v_paramedic_id IS NULL THEN
            ROLLBACK;
            SET p_result_message = 'No hay paramédicos disponibles';
            SET p_dispatch_id = NULL;
        ELSE
            -- Crear dispatch
            INSERT INTO dispatch (
                emergency_id,
                ambulance_id,
                primary_paramedic_id,
                assignment_type,
                status,
                assigned_by
            ) VALUES (
                p_emergency_id,
                v_ambulance_id,
                v_paramedic_id,
                'AUTOMATIC',
                'ASSIGNED',
                p_assigned_by
            );
            
            SET p_dispatch_id = LAST_INSERT_ID();
            
            -- Actualizar estado de emergencia
            UPDATE emergency
            SET status = 'ASSIGNED',
                assigned_at = NOW()
            WHERE id = p_emergency_id;
            
            -- Actualizar estado de ambulancia
            UPDATE ambulance
            SET status = 'ASSIGNED'
            WHERE id = v_ambulance_id;
            
            COMMIT;
            SET p_result_message = 'Asignación exitosa';
        END IF;
    END IF;
END$$

DELIMITER ;
```

---

### 🎯 Triggers

#### Trigger: Calcular Tiempo de Respuesta

```sql
DELIMITER $$

CREATE TRIGGER trg_emergency_calculate_response_time
BEFORE UPDATE ON emergency
FOR EACH ROW
BEGIN
    -- Calcular response time cuando se asigna
    IF OLD.assigned_at IS NULL AND NEW.assigned_at IS NOT NULL THEN
        SET NEW.response_time_seconds = TIMESTAMPDIFF(SECOND, NEW.created_at, NEW.assigned_at);
    END IF;
    
    -- Calcular arrival time cuando llega
    IF OLD.arrived_at IS NULL AND NEW.arrived_at IS NOT NULL THEN
        SET NEW.arrival_time_seconds = TIMESTAMPDIFF(SECOND, NEW.assigned_at, NEW.arrived_at);
    END IF;
    
    -- Calcular total time cuando se completa
    IF OLD.completed_at IS NULL AND NEW.completed_at IS NOT NULL THEN
        SET NEW.total_time_seconds = TIMESTAMPDIFF(SECOND, NEW.created_at, NEW.completed_at);
    END IF;
END$$

DELIMITER ;
```

---

#### Trigger: Auditoría de Cambios de Usuario

```sql
DELIMITER $$

CREATE TRIGGER trg_user_audit
AFTER UPDATE ON user
FOR EACH ROW
BEGIN
    INSERT INTO audit_log (
        user_id,
        action,
        entity_type,
        entity_id,
        description,
        old_values,
        new_values
    ) VALUES (
        NEW.id,
        'UPDATE',
        'User',
        NEW.id,
        CONCAT('Usuario ', NEW.username, ' actualizado'),
        JSON_OBJECT(
            'status', OLD.status,
            'role_id', OLD.role_id,
            'email', OLD.email
        ),
        JSON_OBJECT(
            'status', NEW.status,
            'role_id', NEW.role_id,
            'email', NEW.email
        )
    );
END$$

DELIMITER ;
```

---

### 📊 Índices de Rendimiento

```sql
-- Índice compuesto para búsquedas frecuentes
CREATE INDEX idx_emergency_status_priority_created 
ON emergency(status, priority_level, created_at);

-- Índice para búsquedas de paciente
CREATE INDEX idx_patient_name_dob 
ON patient(last_name, first_name, date_of_birth);

-- Índice para búsquedas de despacho activo
CREATE INDEX idx_dispatch_status_assigned 
ON dispatch(status, assigned_at);

-- Full-text index para búsquedas de texto
CREATE FULLTEXT INDEX idx_emergency_description 
ON emergency(description, notes);
```

---

### 🗂️ Datos Iniciales (Seeds)

```sql
-- Roles
INSERT INTO role (name, description, permissions) VALUES
('ADMIN', 'Administrador del sistema', '["ALL"]'),
('OPERATOR', 'Operador de emergencias', '["CREATE_EMERGENCY", "VIEW_EMERGENCY"]'),
('DISPATCHER', 'Despachador', '["ASSIGN_AMBULANCE", "VIEW_AMBULANCE", "VIEW_EMERGENCY"]'),
('PARAMEDIC', 'Paramédico', '["VIEW_ASSIGNED_EMERGENCY", "UPDATE_DISPATCH_STATUS"]'),
('SUPERVISOR', 'Supervisor', '["VIEW_ALL", "GENERATE_REPORTS"]');

-- Tipos de Ambulancia
INSERT INTO ambulance_type (name, code, has_advanced_life_support, has_basic_life_support, priority_score) VALUES
('Ambulancia Básica', 'AMB_BASIC', FALSE, TRUE, 1),
('Ambulancia Avanzada', 'AMB_ADV', TRUE, TRUE, 2),
('UCI Móvil', 'AMB_ICU', TRUE, TRUE, 3),
('Ambulancia Pediátrica', 'AMB_PED', TRUE, TRUE, 2);

-- Equipamiento
INSERT INTO equipment (name, code, category, is_required) VALUES
('Desfibrilador', 'EQ_DEF', 'Equipo Médico', TRUE),
('Oxígeno Portátil', 'EQ_OXY', 'Suministros', TRUE),
('Camilla', 'EQ_STR', 'Transporte', TRUE),
('Botiquín de Emergencia', 'EQ_KIT', 'Suministros', TRUE),
('Monitor de Signos Vitales', 'EQ_MON', 'Equipo Médico', FALSE);
```

---

### 📏 Estimación de Tamaño de Base de Datos

**Proyección para 1 año de operación (ciudad mediana):**

| Tabla | Registros/año | Tamaño Estimado |
|-------|---------------|-----------------|
| emergency | 50,000 | 25 MB |
| dispatch | 50,000 | 15 MB |
| emergency_history | 200,000 | 40 MB |
| ambulance_location_history | 10,000,000 | 500 MB |
| audit_log | 500,000 | 200 MB |
| patient | 30,000 | 10 MB |
| **TOTAL** | - | **~800 MB** |

**Recomendaciones:**
- Particionamiento de tablas históricas por año
- Archivado de datos antiguos (> 2 años)
- Índices optimizados
- Monitoreo de crecimiento
