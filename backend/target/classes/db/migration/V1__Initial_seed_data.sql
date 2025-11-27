-- ===================================================================
-- Emergency Management System - Seed Data
-- ===================================================================
-- Datos iniciales para el sistema
-- ===================================================================

-- Roles del sistema
INSERT INTO `role` (`name`, `description`) VALUES
('ADMIN', 'Administrador del sistema con acceso completo'),
('OPERATOR', 'Operador de emergencias - recibe llamadas'),
('DISPATCHER', 'Despachador - asigna ambulancias'),
('PARAMEDIC', 'Paramédico - atiende emergencias'),
('SUPERVISOR', 'Supervisor - monitorea operaciones');

-- Usuario administrador por defecto
-- Password: Admin123! (hasheado con BCrypt)
INSERT INTO `user` (`username`, `email`, `password_hash`, `first_name`, `last_name`, `phone`, `role_id`, `is_active`) VALUES
('admin', 'admin@emergency.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'System', '+57 300 1234567', 1, TRUE);

-- Tipos de ambulancias
INSERT INTO `ambulance_type` (`name`, `description`) VALUES
('BASIC', 'Ambulancia básica de traslado'),
('ADVANCED', 'Ambulancia medicalizada con equipo avanzado'),
('NEONATAL', 'Ambulancia especializada para neonatos'),
('RESCUE', 'Ambulancia de rescate con equipo especializado');

-- Ambulancias de ejemplo
INSERT INTO `ambulance` (`code`, `license_plate`, `type_id`, `status`, `latitude`, `longitude`) VALUES
('AMB-001', 'ABC-123', 2, 'AVAILABLE', 4.6097100, -74.0817500),
('AMB-002', 'DEF-456', 2, 'AVAILABLE', 4.6500000, -74.1000000),
('AMB-003', 'GHI-789', 1, 'AVAILABLE', 4.6000000, -74.0700000);
