-- ===================================================================
-- Emergency Management System - Database Initialization Script
-- ===================================================================
-- Este script crea el esquema completo de la base de datos
-- Autor: Emergency System Team
-- Versión: 1.0.0
-- Fecha: 2024-11-25
-- ===================================================================

-- Configuración de la base de datos
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;
SET character_set_client = utf8mb4;

-- ===================================================================
-- TABLA: roles
-- Descripción: Roles del sistema para control de acceso (RBAC)
-- ===================================================================
CREATE TABLE IF NOT EXISTS `role` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nombre del rol (ADMIN, OPERATOR, DISPATCHER, PARAMEDIC, SUPERVISOR)',
    `description` VARCHAR(255) COMMENT 'Descripción del rol',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_role_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Roles del sistema para autorización';

-- ===================================================================
-- TABLA: users
-- Descripción: Usuarios del sistema
-- ===================================================================
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Nombre de usuario único',
    `email` VARCHAR(100) NOT NULL UNIQUE COMMENT 'Email único',
    `password_hash` VARCHAR(255) NOT NULL COMMENT 'Contraseña hasheada con BCrypt',
    `first_name` VARCHAR(100) NOT NULL COMMENT 'Nombre',
    `last_name` VARCHAR(100) NOT NULL COMMENT 'Apellido',
    `phone` VARCHAR(20) COMMENT 'Teléfono de contacto',
    `role_id` BIGINT NOT NULL COMMENT 'Rol del usuario',
    `is_active` BOOLEAN DEFAULT TRUE COMMENT 'Usuario activo',
    `last_login` TIMESTAMP NULL COMMENT 'Último inicio de sesión',
    `failed_login_attempts` INT DEFAULT 0 COMMENT 'Intentos fallidos de login',
    `locked_until` TIMESTAMP NULL COMMENT 'Bloqueado hasta (después de múltiples intentos fallidos)',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `version` BIGINT DEFAULT 0 COMMENT 'Versión para optimistic locking',
    
    FOREIGN KEY (`role_id`) REFERENCES `role`(`id`),
    INDEX `idx_user_email` (`email`),
    INDEX `idx_user_username` (`username`),
    INDEX `idx_user_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Usuarios del sistema';

-- ===================================================================
-- TABLA: ambulance_type
-- Descripción: Tipos de ambulancias disponibles
-- ===================================================================
CREATE TABLE IF NOT EXISTS `ambulance_type` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `name` VARCHAR(50) NOT NULL UNIQUE COMMENT 'Tipo de ambulancia (BASIC, ADVANCED, NEONATAL, etc.)',
    `description` VARCHAR(255),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Tipos de ambulancias';

-- ===================================================================
-- TABLA: ambulance
-- Descripción: Ambulancias disponibles en el sistema
-- ===================================================================
CREATE TABLE IF NOT EXISTS `ambulance` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `code` VARCHAR(20) NOT NULL UNIQUE COMMENT 'Código único de la ambulancia (ej: AMB-001)',
    `license_plate` VARCHAR(20) NOT NULL UNIQUE COMMENT 'Placa del vehículo',
    `type_id` BIGINT NOT NULL COMMENT 'Tipo de ambulancia',
    `status` ENUM('AVAILABLE', 'ASSIGNED', 'EN_ROUTE', 'ON_SCENE', 'TRANSPORTING', 'RETURNING', 'MAINTENANCE', 'OUT_OF_SERVICE') 
        DEFAULT 'AVAILABLE' COMMENT 'Estado actual',
    `latitude` DECIMAL(10, 8) COMMENT 'Latitud actual',
    `longitude` DECIMAL(11, 8) COMMENT 'Longitud actual',
    `last_location_update` TIMESTAMP NULL COMMENT 'Última actualización de ubicación',
    `is_active` BOOLEAN DEFAULT TRUE,
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `version` BIGINT DEFAULT 0 COMMENT 'Versión para optimistic locking',
    
    FOREIGN KEY (`type_id`) REFERENCES `ambulance_type`(`id`),
    INDEX `idx_ambulance_status` (`status`),
    INDEX `idx_ambulance_code` (`code`),
    SPATIAL INDEX `idx_ambulance_location` (`latitude`, `longitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Ambulancias del sistema';

-- ===================================================================
-- TABLA: patient
-- Descripción: Información de pacientes
-- ===================================================================
CREATE TABLE IF NOT EXISTS `patient` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `first_name` VARCHAR(100) NOT NULL,
    `last_name` VARCHAR(100) NOT NULL,
    `identification_number` VARCHAR(50) COMMENT 'Número de identificación',
    `date_of_birth` DATE COMMENT 'Fecha de nacimiento',
    `gender` ENUM('MALE', 'FEMALE', 'OTHER') COMMENT 'Género',
    `blood_type` VARCHAR(5) COMMENT 'Tipo de sangre (A+, O-, etc.)',
    `allergies` TEXT COMMENT 'Alergias conocidas',
    `medical_conditions` TEXT COMMENT 'Condiciones médicas preexistentes',
    `phone` VARCHAR(20),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX `idx_patient_identification` (`identification_number`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Información de pacientes';

-- ===================================================================
-- TABLA: emergency
-- Descripción: Emergencias médicas registradas
-- ===================================================================
CREATE TABLE IF NOT EXISTS `emergency` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `code` VARCHAR(20) NOT NULL UNIQUE COMMENT 'Código único de emergencia (ej: EMG-20241125-001)',
    `patient_id` BIGINT COMMENT 'Paciente (puede ser NULL si no se identifica)',
    `caller_name` VARCHAR(200) NOT NULL COMMENT 'Nombre de quien llama',
    `caller_phone` VARCHAR(20) NOT NULL COMMENT 'Teléfono de contacto',
    `emergency_type` VARCHAR(100) NOT NULL COMMENT 'Tipo de emergencia',
    `description` TEXT NOT NULL COMMENT 'Descripción de la emergencia',
    `symptoms` TEXT COMMENT 'Síntomas reportados',
    `priority` ENUM('LOW', 'MEDIUM', 'HIGH', 'CRITICAL') NOT NULL COMMENT 'Prioridad calculada',
    `status` ENUM('PENDING', 'ASSIGNED', 'IN_ROUTE', 'ON_SCENE', 'TRANSPORTING', 'ARRIVED_HOSPITAL', 'COMPLETED', 'CANCELLED') 
        DEFAULT 'PENDING' COMMENT 'Estado de la emergencia',
    `latitude` DECIMAL(10, 8) NOT NULL COMMENT 'Latitud del incidente',
    `longitude` DECIMAL(11, 8) NOT NULL COMMENT 'Longitud del incidente',
    `address` VARCHAR(500) NOT NULL COMMENT 'Dirección del incidente',
    `created_by` BIGINT NOT NULL COMMENT 'Operador que registró',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha y hora de registro',
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `version` BIGINT DEFAULT 0 COMMENT 'Versión para optimistic locking',
    
    FOREIGN KEY (`patient_id`) REFERENCES `patient`(`id`),
    FOREIGN KEY (`created_by`) REFERENCES `user`(`id`),
    INDEX `idx_emergency_status` (`status`),
    INDEX `idx_emergency_priority` (`priority`),
    INDEX `idx_emergency_code` (`code`),
    INDEX `idx_emergency_created_at` (`created_at`),
    SPATIAL INDEX `idx_emergency_location` (`latitude`, `longitude`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Emergencias médicas';

-- ===================================================================
-- TABLA: dispatch
-- Descripción: Asignación de ambulancias a emergencias
-- ===================================================================
CREATE TABLE IF NOT EXISTS `dispatch` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `emergency_id` BIGINT NOT NULL COMMENT 'Emergencia asignada',
    `ambulance_id` BIGINT NOT NULL COMMENT 'Ambulancia asignada',
    `assigned_by` BIGINT NOT NULL COMMENT 'Despachador que asignó',
    `assigned_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT 'Fecha y hora de asignación',
    `estimated_arrival_time` TIMESTAMP NULL COMMENT 'Tiempo estimado de llegada',
    `actual_arrival_time` TIMESTAMP NULL COMMENT 'Tiempo real de llegada',
    `response_time_seconds` INT COMMENT 'Tiempo de respuesta en segundos',
    `notes` TEXT COMMENT 'Notas del despacho',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (`emergency_id`) REFERENCES `emergency`(`id`),
    FOREIGN KEY (`ambulance_id`) REFERENCES `ambulance`(`id`),
    FOREIGN KEY (`assigned_by`) REFERENCES `user`(`id`),
    INDEX `idx_dispatch_emergency` (`emergency_id`),
    INDEX `idx_dispatch_ambulance` (`ambulance_id`),
    INDEX `idx_dispatch_assigned_at` (`assigned_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Despachos de ambulancias';

-- ===================================================================
-- TABLA: audit_log
-- Descripción: Registro de auditoría de operaciones críticas
-- ===================================================================
CREATE TABLE IF NOT EXISTS `audit_log` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `user_id` BIGINT COMMENT 'Usuario que realizó la acción',
    `action` VARCHAR(100) NOT NULL COMMENT 'Acción realizada',
    `entity_type` VARCHAR(50) NOT NULL COMMENT 'Tipo de entidad afectada',
    `entity_id` BIGINT COMMENT 'ID de la entidad afectada',
    `old_value` JSON COMMENT 'Valor anterior (JSON)',
    `new_value` JSON COMMENT 'Valor nuevo (JSON)',
    `ip_address` VARCHAR(45) COMMENT 'Dirección IP',
    `user_agent` VARCHAR(255) COMMENT 'User agent del navegador',
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`),
    INDEX `idx_audit_user` (`user_id`),
    INDEX `idx_audit_entity` (`entity_type`, `entity_id`),
    INDEX `idx_audit_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
COMMENT='Registro de auditoría';

-- ===================================================================
-- FIN DEL SCRIPT
-- ===================================================================
