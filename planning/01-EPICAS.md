# Épicas del Proyecto
## Sistema de Gestión de Emergencias Médicas

Las épicas representan grandes bloques funcionales del sistema. Cada épica se descompone en múltiples historias de usuario.

---

## 📊 Resumen de Épicas

| ID | Épica | Prioridad | Story Points | Estado |
|----|-------|-----------|--------------|--------|
| E1 | Setup e Infraestructura | 🔴 Alta | 21 | 📋 Planificado |
| E2 | Autenticación y Autorización | 🔴 Alta | 13 | 📋 Planificado |
| E3 | Gestión de Emergencias | 🔴 Alta | 34 | 📋 Planificado |
| E4 | Gestión de Ambulancias | 🔴 Alta | 21 | 📋 Planificado |
| E5 | Sistema de Despacho | 🔴 Alta | 34 | 📋 Planificado |
| E6 | Gestión de Personal Médico | 🟡 Media | 21 | 📋 Planificado |
| E7 | Gestión de Hospitales | 🟡 Media | 13 | 📋 Planificado |
| E8 | Dashboard y Reportes | 🟡 Media | 21 | 📋 Planificado |
| E9 | Notificaciones en Tiempo Real | 🟡 Media | 13 | 📋 Planificado |
| E10 | Aplicación Móvil Paramédicos | 🟢 Baja | 34 | 📋 Planificado |

**Total Story Points**: 225

---

## E1: Setup e Infraestructura 🔴

**Descripción**: Configuración inicial del proyecto, entorno de desarrollo dockerizado, y estructura base.

**Objetivo**: Tener un entorno de desarrollo funcional donde el equipo pueda trabajar.

**Story Points**: 21

### Historias de Usuario
- US-001: Como desarrollador, quiero tener Docker Compose configurado para iniciar todos los servicios
- US-002: Como desarrollador, quiero la estructura del proyecto backend (Spring Boot) creada
- US-003: Como desarrollador, quiero la estructura del proyecto frontend (React) creada
- US-004: Como desarrollador, quiero la base de datos MySQL inicializada con el esquema
- US-005: Como desarrollador, quiero Redis configurado y funcionando
- US-006: Como desarrollador, quiero CI/CD básico con GitHub Actions

**Criterios de Aceptación Generales**:
- ✅ `docker-compose up -d` inicia todos los servicios sin errores
- ✅ Backend accesible en http://localhost:8080
- ✅ Frontend accesible en http://localhost:3000
- ✅ MySQL con esquema creado
- ✅ Redis funcionando
- ✅ Hot reload funcional en backend y frontend

---

## E2: Autenticación y Autorización 🔴

**Descripción**: Sistema de login, registro, y control de acceso basado en roles.

**Objetivo**: Usuarios pueden autenticarse y acceder según su rol.

**Story Points**: 13

### Historias de Usuario
- US-007: Como usuario, quiero poder registrarme en el sistema
- US-008: Como usuario, quiero poder iniciar sesión con email y contraseña
- US-009: Como usuario, quiero que mi sesión se mantenga activa
- US-010: Como usuario, quiero poder cerrar sesión
- US-011: Como administrador, quiero asignar roles a usuarios
- US-012: Como sistema, quiero validar permisos según el rol del usuario

**Roles del Sistema**:
- ADMIN - Administrador del sistema
- OPERATOR - Operador de emergencias
- DISPATCHER - Despachador
- PARAMEDIC - Paramédico
- SUPERVISOR - Supervisor

**Criterios de Aceptación Generales**:
- ✅ JWT tokens implementados
- ✅ Refresh tokens funcionales
- ✅ Roles y permisos funcionando
- ✅ Endpoints protegidos según rol
- ✅ Frontend muestra/oculta elementos según rol

---

## E3: Gestión de Emergencias 🔴

**Descripción**: CRUD completo de emergencias médicas, clasificación por prioridad, y seguimiento de estados.

**Objetivo**: Operadores pueden registrar y gestionar emergencias.

**Story Points**: 34

### Historias de Usuario
- US-013: Como operador, quiero registrar una nueva emergencia
- US-014: Como operador, quiero clasificar la emergencia por prioridad
- US-015: Como operador, quiero ver el listado de emergencias activas
- US-016: Como operador, quiero filtrar emergencias por estado y prioridad
- US-017: Como operador, quiero ver el detalle completo de una emergencia
- US-018: Como operador, quiero actualizar el estado de una emergencia
- US-019: Como operador, quiero cancelar una emergencia
- US-020: Como operador, quiero buscar emergencias por código o paciente
- US-021: Como sistema, quiero calcular automáticamente la prioridad según síntomas
- US-022: Como sistema, quiero registrar el historial de cambios de cada emergencia

**Estados de Emergencia**:
- PENDING - Pendiente de asignación
- ASSIGNED - Ambulancia asignada
- IN_ROUTE - Ambulancia en camino
- ON_SCENE - Atendiendo en sitio
- TRANSPORTING - Transportando a hospital
- ARRIVED_HOSPITAL - Llegó a hospital
- COMPLETED - Completada
- CANCELLED - Cancelada

**Criterios de Aceptación Generales**:
- ✅ Formulario de registro valida todos los campos
- ✅ Prioridad se calcula automáticamente
- ✅ Estados solo pueden cambiar según flujo válido
- ✅ Historial de cambios se registra
- ✅ Búsqueda funciona por múltiples criterios

---

## E4: Gestión de Ambulancias 🔴

**Descripción**: CRUD de ambulancias, tracking de ubicación, y gestión de estados.

**Objetivo**: Administradores pueden gestionar la flota de ambulancias.

**Story Points**: 21

### Historias de Usuario
- US-023: Como administrador, quiero registrar una nueva ambulancia
- US-024: Como administrador, quiero ver el listado de todas las ambulancias
- US-025: Como administrador, quiero actualizar información de una ambulancia
- US-026: Como administrador, quiero dar de baja una ambulancia
- US-027: Como despachador, quiero ver ambulancias disponibles
- US-028: Como despachador, quiero ver la ubicación actual de cada ambulancia
- US-029: Como sistema, quiero actualizar la ubicación de ambulancias en tiempo real
- US-030: Como administrador, quiero programar mantenimiento de ambulancias

**Estados de Ambulancia**:
- AVAILABLE - Disponible
- ASSIGNED - Asignada
- EN_ROUTE - En ruta
- ON_SCENE - En escena
- TRANSPORTING - Transportando
- RETURNING - Regresando a base
- MAINTENANCE - En mantenimiento
- OUT_OF_SERVICE - Fuera de servicio

**Criterios de Aceptación Generales**:
- ✅ CRUD completo funcional
- ✅ Ubicación se actualiza cada 30 segundos
- ✅ Estados cambian automáticamente según dispatch
- ✅ Mantenimiento programado bloquea disponibilidad

---

## E5: Sistema de Despacho 🔴

**Descripción**: Asignación de ambulancias a emergencias, manual y automática.

**Objetivo**: Despachadores pueden asignar recursos eficientemente.

**Story Points**: 34

### Historias de Usuario
- US-031: Como despachador, quiero asignar manualmente una ambulancia a una emergencia
- US-032: Como despachador, quiero ver ambulancias disponibles ordenadas por proximidad
- US-033: Como despachador, quiero que el sistema sugiera la mejor ambulancia
- US-034: Como sistema, quiero asignar automáticamente ambulancias a emergencias críticas
- US-035: Como despachador, quiero reasignar una ambulancia si es necesario
- US-036: Como despachador, quiero ver el ETA (tiempo estimado de llegada)
- US-037: Como despachador, quiero ver la ruta sugerida en el mapa
- US-038: Como despachador, quiero asignar paramédicos a un despacho
- US-039: Como sistema, quiero evitar asignación doble de ambulancias (concurrencia)
- US-040: Como despachador, quiero ver el historial de despachos

**Criterios de Aceptación Generales**:
- ✅ Asignación manual funciona correctamente
- ✅ Asignación automática usa algoritmo de proximidad
- ✅ No se puede asignar ambulancia ya asignada
- ✅ ETA se calcula en tiempo real
- ✅ Ruta se muestra en mapa
- ✅ Concurrencia manejada con locks

---

## E6: Gestión de Personal Médico 🟡

**Descripción**: CRUD de paramédicos, gestión de turnos, y certificaciones.

**Objetivo**: Administradores pueden gestionar el personal médico.

**Story Points**: 21

### Historias de Usuario
- US-041: Como administrador, quiero registrar un nuevo paramédico
- US-042: Como administrador, quiero ver el listado de paramédicos
- US-043: Como administrador, quiero actualizar información de paramédicos
- US-044: Como administrador, quiero gestionar turnos de paramédicos
- US-045: Como administrador, quiero registrar certificaciones de paramédicos
- US-046: Como despachador, quiero ver paramédicos disponibles en turno
- US-047: Como paramédico, quiero marcar inicio/fin de turno

**Criterios de Aceptación Generales**:
- ✅ CRUD completo funcional
- ✅ Turnos no se solapan
- ✅ Certificaciones tienen fecha de vencimiento
- ✅ Solo paramédicos en turno están disponibles

---

## E7: Gestión de Hospitales 🟡

**Descripción**: CRUD de hospitales, especialidades, y capacidad.

**Objetivo**: Sistema conoce hospitales disponibles y sus capacidades.

**Story Points**: 13

### Historias de Usuario
- US-048: Como administrador, quiero registrar un nuevo hospital
- US-049: Como administrador, quiero actualizar información de hospitales
- US-050: Como administrador, quiero registrar especialidades de cada hospital
- US-051: Como despachador, quiero ver hospitales cercanos a una emergencia
- US-052: Como despachador, quiero ver capacidad disponible de hospitales
- US-053: Como sistema, quiero sugerir hospital según tipo de emergencia

**Criterios de Aceptación Generales**:
- ✅ CRUD completo funcional
- ✅ Especialidades se pueden asignar
- ✅ Capacidad se actualiza en tiempo real
- ✅ Búsqueda por proximidad funciona

---

## E8: Dashboard y Reportes 🟡

**Descripción**: Dashboards con métricas en tiempo real y reportes estadísticos.

**Objetivo**: Supervisores pueden monitorear operaciones y generar reportes.

**Story Points**: 21

### Historias de Usuario
- US-054: Como supervisor, quiero ver un dashboard con métricas en tiempo real
- US-055: Como supervisor, quiero ver emergencias activas en un mapa
- US-056: Como supervisor, quiero ver estadísticas de tiempos de respuesta
- US-057: Como supervisor, quiero generar reportes por período
- US-058: Como supervisor, quiero exportar reportes a PDF/Excel
- US-059: Como supervisor, quiero ver zonas con mayor actividad (heatmap)
- US-060: Como supervisor, quiero ver desempeño de ambulancias y paramédicos

**Métricas del Dashboard**:
- Emergencias pendientes
- Emergencias activas
- Ambulancias disponibles
- Tiempo promedio de respuesta
- Emergencias por prioridad
- Zonas de mayor actividad

**Criterios de Aceptación Generales**:
- ✅ Dashboard se actualiza en tiempo real
- ✅ Métricas son precisas
- ✅ Reportes se generan correctamente
- ✅ Exportación funciona
- ✅ Heatmap muestra zonas correctamente

---

## E9: Notificaciones en Tiempo Real 🟡

**Descripción**: Sistema de notificaciones vía WebSocket, email, y SMS.

**Objetivo**: Usuarios reciben notificaciones de eventos importantes.

**Story Points**: 13

### Historias de Usuario
- US-061: Como usuario, quiero recibir notificaciones en tiempo real en la UI
- US-062: Como paramédico, quiero recibir notificación cuando me asignan una emergencia
- US-063: Como despachador, quiero recibir notificación de emergencias críticas
- US-064: Como sistema, quiero enviar email de confirmación de emergencia
- US-065: Como sistema, quiero enviar SMS a paciente con ETA de ambulancia
- US-066: Como usuario, quiero configurar qué notificaciones recibir

**Tipos de Notificaciones**:
- Emergencia creada
- Ambulancia asignada
- Cambio de estado
- Emergencia crítica
- Ambulancia llegó
- Emergencia completada

**Criterios de Aceptación Generales**:
- ✅ WebSocket funciona correctamente
- ✅ Notificaciones llegan en tiempo real
- ✅ Email se envía correctamente
- ✅ SMS se envía correctamente (opcional)
- ✅ Usuarios pueden configurar preferencias

---

## E10: Aplicación Móvil Paramédicos 🟢

**Descripción**: App móvil para paramédicos con información de emergencia y actualización de estados.

**Objetivo**: Paramédicos pueden ver y actualizar emergencias desde el campo.

**Story Points**: 34

### Historias de Usuario
- US-067: Como paramédico, quiero ver detalles de mi emergencia asignada
- US-068: Como paramédico, quiero actualizar el estado de la emergencia
- US-069: Como paramédico, quiero navegar a la ubicación de la emergencia
- US-070: Como paramédico, quiero ver información del paciente
- US-071: Como paramédico, quiero registrar signos vitales
- US-072: Como paramédico, quiero registrar procedimientos realizados
- US-073: Como paramédico, quiero tomar fotos del incidente
- US-074: Como paramédico, quiero funcionalidad offline básica

**Criterios de Aceptación Generales**:
- ✅ App funciona en Android e iOS
- ✅ Sincronización en tiempo real
- ✅ Navegación integrada
- ✅ Funcionalidad offline básica
- ✅ UI optimizada para uso en campo

---

## 📈 Priorización de Épicas

### MVP (Mínimo Producto Viable)
1. E1 - Setup e Infraestructura
2. E2 - Autenticación y Autorización
3. E3 - Gestión de Emergencias
4. E4 - Gestión de Ambulancias
5. E5 - Sistema de Despacho

### Fase 2
6. E6 - Gestión de Personal Médico
7. E7 - Gestión de Hospitales
8. E8 - Dashboard y Reportes
9. E9 - Notificaciones en Tiempo Real

### Fase 3
10. E10 - Aplicación Móvil Paramédicos

---

## 🎯 Dependencias entre Épicas

```mermaid
graph TD
    E1[E1: Setup] --> E2[E2: Auth]
    E2 --> E3[E3: Emergencias]
    E2 --> E4[E4: Ambulancias]
    E2 --> E6[E6: Personal]
    E2 --> E7[E7: Hospitales]
    E3 --> E5[E5: Despacho]
    E4 --> E5
    E6 --> E5
    E5 --> E8[E8: Dashboard]
    E5 --> E9[E9: Notificaciones]
    E5 --> E10[E10: App Móvil]
```

---

**Última actualización**: 25 de Noviembre de 2024
