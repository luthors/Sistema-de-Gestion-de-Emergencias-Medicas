# Definition of Done
## Sistema de Gestión de Emergencias Médicas

Este documento define los criterios que debe cumplir una historia de usuario para considerarse "Done" (Completada).

---

## ✅ Criterios Generales de Done

Una historia de usuario se considera **DONE** cuando cumple TODOS los siguientes criterios:

### 1. 💻 Código

- [ ] **Código implementado** según los criterios de aceptación
- [ ] **Código compilado** sin errores ni warnings críticos
- [ ] **Code style** cumple con las convenciones del proyecto
- [ ] **Sin código comentado** innecesario
- [ ] **Sin TODOs** pendientes (o documentados en backlog)
- [ ] **Nombres descriptivos** para variables, funciones, clases
- [ ] **Funciones pequeñas** (máximo 50 líneas recomendado)
- [ ] **Sin duplicación** de código (DRY principle)

### 2. 🧪 Testing

- [ ] **Tests unitarios** escritos y pasando
  - Cobertura mínima: **70%**
  - Casos happy path cubiertos
  - Casos de error cubiertos
  
- [ ] **Tests de integración** (cuando aplique)
  - Endpoints probados
  - Integración con BD probada
  
- [ ] **Tests de concurrencia** (para historias críticas)
  - Escenarios de race conditions probados
  
- [ ] **Todos los tests pasan** en local y en CI
- [ ] **No hay tests ignorados** sin justificación

### 3. 📝 Documentación

- [ ] **JavaDoc/JSDoc** en funciones públicas
- [ ] **README actualizado** si hay cambios en setup
- [ ] **Swagger/OpenAPI** documentado (endpoints)
- [ ] **Comentarios** en lógica compleja
- [ ] **Changelog** actualizado (si aplica)

### 4. 👀 Code Review

- [ ] **Pull Request creado** con descripción clara
- [ ] **Al menos 1 aprobación** de otro desarrollador
- [ ] **Comentarios resueltos** o justificados
- [ ] **Conflictos resueltos** con main/develop
- [ ] **CI/CD pasa** en el PR

### 5. 🔍 Quality Assurance

- [ ] **Criterios de aceptación** verificados
- [ ] **Probado en entorno local** (Docker)
- [ ] **Probado en diferentes navegadores** (frontend)
- [ ] **Responsive design** verificado (frontend)
- [ ] **Accesibilidad básica** verificada (frontend)
- [ ] **Sin errores en consola** del navegador

### 6. 🚀 Deployment

- [ ] **Merged a develop/main** según estrategia de branching
- [ ] **Desplegado en ambiente de desarrollo** (si aplica)
- [ ] **Verificado en ambiente** de desarrollo
- [ ] **Rollback plan** documentado (para features críticas)

### 7. 📊 Monitoreo

- [ ] **Logs apropiados** implementados
- [ ] **Métricas** agregadas (si aplica)
- [ ] **Alertas** configuradas (para features críticas)

---

## 🎯 Criterios Específicos por Tipo

### Para Backend (Java/Spring Boot)

#### Endpoints REST
- [ ] Endpoint documentado en Swagger
- [ ] Validaciones de input implementadas
- [ ] Manejo de errores con ResponseEntity apropiado
- [ ] DTOs separados de entities
- [ ] Transacciones configuradas correctamente
- [ ] Tests con MockMvc o RestAssured

#### Servicios
- [ ] Lógica de negocio en capa de servicio
- [ ] Inyección de dependencias con @Autowired
- [ ] Métodos transaccionales con @Transactional
- [ ] Excepciones custom cuando sea necesario
- [ ] Tests unitarios con Mockito

#### Repositorios
- [ ] Extends JpaRepository o similar
- [ ] Queries custom documentadas
- [ ] Índices de BD considerados
- [ ] Tests con @DataJpaTest

#### Concurrencia
- [ ] Optimistic o Pessimistic locking implementado
- [ ] Tests de concurrencia escritos
- [ ] Manejo de OptimisticLockException
- [ ] Documentación de estrategia de locking

### Para Frontend (React/TypeScript)

#### Componentes
- [ ] TypeScript types/interfaces definidos
- [ ] Props validados
- [ ] Componente reutilizable cuando sea posible
- [ ] Hooks custom extraídos si hay lógica compleja
- [ ] Memo/useCallback para optimización (si necesario)
- [ ] Tests con React Testing Library

#### Páginas
- [ ] Routing configurado
- [ ] Loading states implementados
- [ ] Error states implementados
- [ ] Empty states implementados
- [ ] Responsive design (mobile, tablet, desktop)

#### Integración con API
- [ ] Axios configurado con interceptors
- [ ] Manejo de errores HTTP
- [ ] Loading indicators
- [ ] Retry logic (si aplica)
- [ ] Tipos TypeScript para responses

#### UI/UX
- [ ] Diseño consistente con Material-UI
- [ ] Accesibilidad básica (ARIA labels)
- [ ] Feedback visual de acciones
- [ ] Validación de formularios
- [ ] Mensajes de error claros

### Para Base de Datos

#### Migraciones
- [ ] Script SQL versionado
- [ ] Rollback script disponible
- [ ] Probado en ambiente local
- [ ] Índices creados
- [ ] Foreign keys configuradas

#### Datos Semilla
- [ ] Datos de prueba creados
- [ ] Script idempotente
- [ ] No datos sensibles en repo

---

## 🚫 Criterios de "Not Done"

Una historia NO está done si:

- ❌ Tiene bugs conocidos no resueltos
- ❌ Tests fallan
- ❌ No pasa code review
- ❌ No cumple criterios de aceptación
- ❌ Tiene deuda técnica significativa sin documentar
- ❌ Rompe funcionalidad existente
- ❌ No está documentada
- ❌ No está desplegada en develop

---

## 📋 Checklist por Sprint

### Sprint 0 (Setup)
- [ ] Docker Compose funciona
- [ ] Hot reload funciona
- [ ] Todos los servicios inician
- [ ] BD inicializada
- [ ] CI/CD pasa

### Sprint 1+ (Features)
- [ ] Todos los criterios generales
- [ ] Criterios específicos según tipo
- [ ] Demo preparada para Sprint Review

---

## 🎓 Excepciones

### Spikes Técnicos
Para investigaciones técnicas (spikes):
- [ ] Documentación de hallazgos
- [ ] Recomendación clara
- [ ] Código de prueba (si aplica)
- [ ] Presentación al equipo

### Bugs Críticos
Para hotfixes:
- [ ] Fix implementado
- [ ] Test que reproduce el bug
- [ ] Root cause documentado
- [ ] Desplegado inmediatamente
- [ ] Post-mortem (si es crítico)

---

## 📊 Verificación de Done

### Antes de mover a "Done"
1. ✅ Revisar checklist completo
2. ✅ Ejecutar tests localmente
3. ✅ Verificar en Docker
4. ✅ Code review aprobado
5. ✅ CI pasa
6. ✅ Merged a develop

### Sprint Review
- Demostrar funcionalidad working
- Mostrar en ambiente de desarrollo
- Obtener feedback del Product Owner

---

## 🔄 Mejora Continua

Este Definition of Done es un documento vivo que se actualizará en cada Sprint Retrospective según las necesidades del equipo.

**Última revisión**: Sprint 0 (25 Nov 2024)

---

## 📝 Notas

- **Pragmatismo**: Estos criterios buscan calidad sin ser excesivamente burocráticos
- **Contexto**: Algunos criterios pueden no aplicar a todas las historias
- **Comunicación**: Si hay dudas, discutir en Daily o con el equipo
- **Flexibilidad**: Para MVPs, algunos criterios pueden relajarse con aprobación del equipo

**Recuerda**: El objetivo es entregar valor de calidad, no solo completar tareas.
