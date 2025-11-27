# Product Backlog
## Sistema de Gestión de Emergencias Médicas

Este documento contiene el backlog completo del producto, priorizado y listo para planificación de sprints.

---

## 📊 Backlog Overview

**Total Épicas**: 10  
**Total Story Points**: 225  
**Historias Detalladas**: 74  
**Estado Actual**: Sprint 0 en progreso

---

## 🎯 Backlog Priorizado

### 🔴 Prioridad Alta (MVP - Must Have)

#### Épica E1: Setup e Infraestructura (21 SP) - Sprint 0
| ID | Historia | SP | Estado | Asignado |
|----|----------|----|----|----------|
| US-001 | Docker Compose Configurado | 5 | ✅ Done | @luthors |
| US-002 | Estructura Backend Spring Boot | 3 | 📋 To Do | @Emaj0221 |
| US-003 | Estructura Frontend React | 3 | 📋 To Do | @Lazarillo777 |
| US-004 | Base de Datos MySQL Inicializada | 5 | 📋 To Do | @marvalsar |
| US-005 | Redis Configurado | 2 | 📋 To Do | @luthors |
| US-006 | CI/CD Básico con GitHub Actions | 3 | 📋 To Do | @luthors |

#### Épica E2: Autenticación y Autorización (13 SP) - Sprint 1
| ID | Historia | SP | Estado | Asignado |
|----|----------|----|----|----------|
| US-007 | Registro de Usuario | 3 | 📋 To Do | @Emaj0221 |
| US-008 | Inicio de Sesión | 5 | 📋 To Do | @Emaj0221 |
| US-009 | Mantener Sesión Activa | 3 | 📋 To Do | @Emaj0221 |
| US-010 | Cerrar Sesión | 2 | 📋 To Do | @Emaj0221 |
| US-011 | Asignar Roles a Usuarios | 3 | 📋 Backlog | - |
| US-012 | Validar Permisos por Rol | 2 | 📋 Backlog | - |

#### Épica E3: Gestión de Emergencias (34 SP) - Sprint 2-3
| ID | Historia | SP | Estado | Asignado |
|----|----------|----|----|----------|
| US-013 | Registrar Nueva Emergencia | 5 | 📋 Backlog | - |
| US-014 | Clasificar por Prioridad | 3 | 📋 Backlog | - |
| US-015 | Listar Emergencias Activas | 3 | 📋 Backlog | - |
| US-016 | Filtrar Emergencias | 3 | 📋 Backlog | - |
| US-017 | Ver Detalle de Emergencia | 2 | 📋 Backlog | - |
| US-018 | Actualizar Estado de Emergencia | 3 | 📋 Backlog | - |
| US-019 | Cancelar Emergencia | 2 | 📋 Backlog | - |
| US-020 | Buscar Emergencias | 3 | 📋 Backlog | - |
| US-021 | Calcular Prioridad Automática | 5 | 📋 Backlog | - |
| US-022 | Registrar Historial de Cambios | 5 | 📋 Backlog | - |

#### Épica E4: Gestión de Ambulancias (21 SP) - Sprint 4
| ID | Historia | SP | Estado | Asignado |
|----|----------|----|----|----------|
| US-023 | Registrar Nueva Ambulancia | 3 | 📋 Backlog | - |
| US-024 | Listar Ambulancias | 2 | 📋 Backlog | - |
| US-025 | Actualizar Ambulancia | 2 | 📋 Backlog | - |
| US-026 | Dar de Baja Ambulancia | 2 | 📋 Backlog | - |
| US-027 | Ver Ambulancias Disponibles | 3 | 📋 Backlog | - |
| US-028 | Ver Ubicación de Ambulancia | 3 | 📋 Backlog | - |
| US-029 | Actualizar Ubicación en Tiempo Real | 3 | 📋 Backlog | - |
| US-030 | Programar Mantenimiento | 3 | 📋 Backlog | - |

#### Épica E5: Sistema de Despacho (34 SP) - Sprint 5-6
| ID | Historia | SP | Estado | Asignado |
|----|----------|----|----|----------|
| US-031 | Asignar Ambulancia Manualmente | 5 | 📋 Backlog | - |
| US-032 | Ver Ambulancias por Proximidad | 3 | 📋 Backlog | - |
| US-033 | Sugerir Mejor Ambulancia | 5 | 📋 Backlog | - |
| US-034 | Asignación Automática | 8 | 📋 Backlog | - |
| US-035 | Reasignar Ambulancia | 3 | 📋 Backlog | - |
| US-036 | Calcular ETA | 3 | 📋 Backlog | - |
| US-037 | Ver Ruta en Mapa | 3 | 📋 Backlog | - |
| US-038 | Asignar Paramédicos | 2 | 📋 Backlog | - |
| US-039 | Evitar Asignación Doble (Concurrencia) | 5 | 📋 Backlog | - |
| US-040 | Ver Historial de Despachos | 2 | 📋 Backlog | - |

---

### 🟡 Prioridad Media (Important - Should Have)

#### Épica E6: Gestión de Personal Médico (21 SP) - Sprint 7
| ID | Historia | SP | Estado |
|----|----------|----|----|
| US-041 | Registrar Paramédico | 3 | 📋 Backlog |
| US-042 | Listar Paramédicos | 2 | 📋 Backlog |
| US-043 | Actualizar Paramédico | 2 | 📋 Backlog |
| US-044 | Gestionar Turnos | 5 | 📋 Backlog |
| US-045 | Registrar Certificaciones | 3 | 📋 Backlog |
| US-046 | Ver Paramédicos Disponibles | 3 | 📋 Backlog |
| US-047 | Marcar Inicio/Fin de Turno | 3 | 📋 Backlog |

#### Épica E7: Gestión de Hospitales (13 SP) - Sprint 7
| ID | Historia | SP | Estado |
|----|----------|----|----|
| US-048 | Registrar Hospital | 3 | 📋 Backlog |
| US-049 | Actualizar Hospital | 2 | 📋 Backlog |
| US-050 | Registrar Especialidades | 2 | 📋 Backlog |
| US-051 | Ver Hospitales Cercanos | 3 | 📋 Backlog |
| US-052 | Ver Capacidad Disponible | 2 | 📋 Backlog |
| US-053 | Sugerir Hospital | 3 | 📋 Backlog |

#### Épica E8: Dashboard y Reportes (21 SP) - Sprint 8
| ID | Historia | SP | Estado |
|----|----------|----|----|
| US-054 | Dashboard con Métricas | 5 | 📋 Backlog |
| US-055 | Mapa de Emergencias Activas | 5 | 📋 Backlog |
| US-056 | Estadísticas de Tiempos | 3 | 📋 Backlog |
| US-057 | Generar Reportes por Período | 3 | 📋 Backlog |
| US-058 | Exportar Reportes (PDF/Excel) | 3 | 📋 Backlog |
| US-059 | Heatmap de Zonas | 3 | 📋 Backlog |
| US-060 | Desempeño de Recursos | 2 | 📋 Backlog |

#### Épica E9: Notificaciones en Tiempo Real (13 SP) - Sprint 8
| ID | Historia | SP | Estado |
|----|----------|----|----|
| US-061 | Notificaciones en UI (WebSocket) | 5 | 📋 Backlog |
| US-062 | Notificar Asignación a Paramédico | 2 | 📋 Backlog |
| US-063 | Notificar Emergencias Críticas | 2 | 📋 Backlog |
| US-064 | Enviar Email de Confirmación | 2 | 📋 Backlog |
| US-065 | Enviar SMS con ETA | 2 | 📋 Backlog |
| US-066 | Configurar Preferencias | 2 | 📋 Backlog |

---

### 🟢 Prioridad Baja (Nice to Have - Could Have)

#### Épica E10: Aplicación Móvil Paramédicos (34 SP) - Sprint 9-10
| ID | Historia | SP | Estado |
|----|----------|----|----|
| US-067 | Ver Emergencia Asignada | 3 | 📋 Backlog |
| US-068 | Actualizar Estado desde Móvil | 3 | 📋 Backlog |
| US-069 | Navegar a Ubicación | 5 | 📋 Backlog |
| US-070 | Ver Información del Paciente | 2 | 📋 Backlog |
| US-071 | Registrar Signos Vitales | 5 | 📋 Backlog |
| US-072 | Registrar Procedimientos | 5 | 📋 Backlog |
| US-073 | Tomar Fotos del Incidente | 3 | 📋 Backlog |
| US-074 | Funcionalidad Offline | 8 | 📋 Backlog |

---

## 📈 Roadmap Visual

```
Sprint 0 (1 sem)  ████ Setup
Sprint 1 (2 sem)  ████████ Auth
Sprint 2 (2 sem)  ████████ Emergencias (Backend)
Sprint 3 (2 sem)  ████████ Emergencias (Frontend)
Sprint 4 (2 sem)  ████████ Ambulancias
Sprint 5 (2 sem)  ████████ Despacho (Parte 1)
Sprint 6 (2 sem)  ████████ Despacho (Parte 2)
Sprint 7 (2 sem)  ████████ Personal + Hospitales
Sprint 8 (2 sem)  ████████ Dashboard + Notificaciones
Sprint 9 (2 sem)  ████████ App Móvil (Parte 1)
Sprint 10 (2 sem) ████████ App Móvil (Parte 2)

Total: ~21 semanas (5 meses)
```

---

## 🎯 Criterios de Priorización

Las historias se priorizan según:

1. **Valor de Negocio**: ¿Qué tan crítico es para el MVP?
2. **Dependencias**: ¿Otras historias dependen de esta?
3. **Riesgo Técnico**: ¿Hay incertidumbre que debemos resolver temprano?
4. **Esfuerzo**: Story points estimados

### Método MoSCoW
- **Must Have** (🔴): Crítico para MVP
- **Should Have** (🟡): Importante pero no bloqueante
- **Could Have** (🟢): Deseable para versión completa
- **Won't Have**: Fuera de scope actual

---

## 📊 Burndown Estimado

**Total Story Points**: 225  
**Velocity Estimada**: 20-25 SP por sprint  
**Sprints Estimados**: 9-11 sprints  
**Duración Estimada**: 5-6 meses

### Hitos Principales

| Hito | Sprint | Fecha Estimada | Funcionalidad |
|------|--------|----------------|---------------|
| **MVP Funcional** | Sprint 6 | ~15 Feb 2025 | Emergencias + Despacho básico |
| **Versión Beta** | Sprint 8 | ~15 Mar 2025 | + Dashboard + Notificaciones |
| **Versión 1.0** | Sprint 10 | ~15 Abr 2025 | + App Móvil |

---

## 🔄 Refinamiento del Backlog

### Próximas Sesiones de Refinamiento

**Sprint 0 → Sprint 1**:
- Detallar historias US-011 y US-012 (Roles y Permisos)
- Estimar historias de Sprint 2 (Emergencias)

**Sprint 1 → Sprint 2**:
- Detallar historias US-013 a US-022 (Emergencias)
- Crear mockups de UI para emergencias

**Sprint 2 → Sprint 3**:
- Detallar historias de Ambulancias
- Investigar librerías de mapas

---

## 📝 Notas

- **Flexibilidad**: Este backlog es dinámico y se ajustará según feedback
- **Refinamiento**: Historias se detallan 1-2 sprints antes de implementación
- **Estimaciones**: Story points se re-estiman según velocity real del equipo
- **Prioridades**: Pueden cambiar según necesidades del negocio

---

**Última actualización**: 25 de Noviembre de 2024  
**Próxima revisión**: Sprint Review de Sprint 0 (1 Dic 2024)
