# Diseño UI/UX - Interfaz de Usuario
## Sistema de Gestión de Emergencias Médicas

### 🎨 Filosofía de Diseño

#### Principios Fundamentales

1. **Claridad sobre Complejidad**: Información crítica debe ser inmediatamente visible
2. **Diseño Centrado en el Usuario**: Interfaces optimizadas para cada rol
3. **Respuesta Visual Inmediata**: Feedback instantáneo en todas las acciones
4. **Jerarquía Visual Clara**: Prioridad visual según urgencia
5. **Accesibilidad**: WCAG 2.1 AA compliance
6. **Responsive Design**: Funcional en desktop, tablet y móvil

---

### 🎨 Sistema de Diseño

#### Paleta de Colores

##### Colores Primarios
```css
--primary-blue: #1976D2;        /* Azul principal - Acciones primarias */
--primary-dark: #0D47A1;        /* Azul oscuro - Hover states */
--primary-light: #42A5F5;       /* Azul claro - Backgrounds */

--secondary-teal: #00897B;      /* Verde azulado - Estados positivos */
--secondary-dark: #00695C;      /* Verde oscuro - Hover */
--secondary-light: #4DB6AC;     /* Verde claro - Backgrounds */
```

##### Colores de Estado (Prioridad de Emergencias)
```css
--critical-red: #D32F2F;        /* Crítico - Máxima urgencia */
--critical-bg: #FFEBEE;         /* Background crítico */

--high-orange: #F57C00;         /* Alta prioridad */
--high-bg: #FFF3E0;             /* Background alta */

--medium-yellow: #FBC02D;       /* Media prioridad */
--medium-bg: #FFFDE7;           /* Background media */

--low-green: #388E3C;           /* Baja prioridad */
--low-bg: #E8F5E9;              /* Background baja */
```

##### Colores de Estado (Ambulancias)
```css
--available-green: #4CAF50;     /* Disponible */
--assigned-blue: #2196F3;       /* Asignada */
--en-route-purple: #9C27B0;     /* En ruta */
--on-scene-orange: #FF9800;     /* En escena */
--transporting-indigo: #3F51B5; /* Transportando */
--maintenance-gray: #757575;    /* Mantenimiento */
```

##### Colores Neutros
```css
--gray-50: #FAFAFA;
--gray-100: #F5F5F5;
--gray-200: #EEEEEE;
--gray-300: #E0E0E0;
--gray-400: #BDBDBD;
--gray-500: #9E9E9E;
--gray-600: #757575;
--gray-700: #616161;
--gray-800: #424242;
--gray-900: #212121;

--white: #FFFFFF;
--black: #000000;
```

##### Colores Semánticos
```css
--success: #4CAF50;
--success-bg: #E8F5E9;

--warning: #FF9800;
--warning-bg: #FFF3E0;

--error: #F44336;
--error-bg: #FFEBEE;

--info: #2196F3;
--info-bg: #E3F2FD;
```

---

#### Tipografía

```css
/* Fuente Principal */
--font-primary: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;

/* Fuente Monoespaciada (códigos, números) */
--font-mono: 'Roboto Mono', 'Courier New', monospace;

/* Tamaños */
--text-xs: 0.75rem;      /* 12px */
--text-sm: 0.875rem;     /* 14px */
--text-base: 1rem;       /* 16px */
--text-lg: 1.125rem;     /* 18px */
--text-xl: 1.25rem;      /* 20px */
--text-2xl: 1.5rem;      /* 24px */
--text-3xl: 1.875rem;    /* 30px */
--text-4xl: 2.25rem;     /* 36px */

/* Pesos */
--font-normal: 400;
--font-medium: 500;
--font-semibold: 600;
--font-bold: 700;
```

---

#### Espaciado

```css
--spacing-1: 0.25rem;    /* 4px */
--spacing-2: 0.5rem;     /* 8px */
--spacing-3: 0.75rem;    /* 12px */
--spacing-4: 1rem;       /* 16px */
--spacing-5: 1.25rem;    /* 20px */
--spacing-6: 1.5rem;     /* 24px */
--spacing-8: 2rem;       /* 32px */
--spacing-10: 2.5rem;    /* 40px */
--spacing-12: 3rem;      /* 48px */
--spacing-16: 4rem;      /* 64px */
```

---

#### Bordes y Sombras

```css
/* Border Radius */
--radius-sm: 4px;
--radius-md: 8px;
--radius-lg: 12px;
--radius-xl: 16px;
--radius-full: 9999px;

/* Shadows */
--shadow-sm: 0 1px 2px 0 rgba(0, 0, 0, 0.05);
--shadow-md: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
--shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
--shadow-xl: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
```

---

### 📱 Interfaces por Rol

#### 1. Dashboard de Operador de Emergencias

**Propósito**: Recibir y registrar llamadas de emergencia

**Componentes Principales**:

##### A. Formulario de Registro de Emergencia
```
┌─────────────────────────────────────────────────────────────┐
│ 🚨 Nueva Emergencia                                    [X]  │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Información del Llamante                                    │
│ ┌─────────────────┐ ┌─────────────────┐                   │
│ │ Nombre          │ │ Apellido        │                   │
│ └─────────────────┘ └─────────────────┘                   │
│ ┌─────────────────────────────────────┐                   │
│ │ Teléfono                            │                   │
│ └─────────────────────────────────────┘                   │
│                                                             │
│ Información del Paciente                                    │
│ ┌─────────────────┐ ┌─────────────────┐                   │
│ │ Nombre          │ │ Apellido        │                   │
│ └─────────────────┘ └─────────────────┘                   │
│ ┌──────────┐ ┌─────────┐ ┌──────────────┐               │
│ │ Edad     │ │ Género  │ │ Tipo Sangre  │               │
│ └──────────┘ └─────────┘ └──────────────┘               │
│                                                             │
│ Ubicación                                                   │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ Dirección                                           │   │
│ └─────────────────────────────────────────────────────┘   │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐      │
│ │ Ciudad       │ │ Estado       │ │ Código Postal│      │
│ └──────────────┘ └──────────────┘ └──────────────┘      │
│ [📍 Usar Ubicación Actual] [🗺️ Seleccionar en Mapa]      │
│                                                             │
│ Detalles de la Emergencia                                  │
│ ┌─────────────────────────────────────┐                   │
│ │ Tipo de Emergencia        ▼         │                   │
│ └─────────────────────────────────────┘                   │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ Descripción                                         │   │
│ │                                                     │   │
│ │                                                     │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Prioridad Sugerida: 🔴 CRÍTICA                             │
│                                                             │
│           [Cancelar]  [Guardar y Asignar Ambulancia]       │
└─────────────────────────────────────────────────────────────┘
```

**Características**:
- Validación en tiempo real
- Autocompletado de direcciones
- Cálculo automático de prioridad
- Búsqueda rápida de pacientes existentes
- Integración con mapas

---

##### B. Lista de Emergencias Activas
```
┌─────────────────────────────────────────────────────────────┐
│ Emergencias Activas                        🔄 Actualizar    │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 🔴 EMG-20241125-0001  │  14:32  │  ⏱️ 3 min               │
│ Infarto Agudo de Miocardio                                  │
│ 📍 Calle 45 #23-15, Bogotá                                 │
│ 👤 Juan Pérez (65 años)                                    │
│ 🚑 AMB-001 (En ruta - ETA: 5 min)                          │
│ ─────────────────────────────────────────────────────────  │
│                                                             │
│ 🟠 EMG-20241125-0002  │  14:45  │  ⏱️ 2 min               │
│ Accidente de Tránsito                                       │
│ 📍 Av. Caracas con Calle 72                                │
│ 👤 María González (32 años)                                │
│ 🚑 Pendiente de asignación                                 │
│ ─────────────────────────────────────────────────────────  │
│                                                             │
│ 🟡 EMG-20241125-0003  │  14:50  │  ⏱️ 1 min               │
│ Fractura de Extremidad                                      │
│ 📍 Carrera 7 #100-25                                       │
│ 👤 Carlos Rodríguez (28 años)                              │
│ 🚑 AMB-003 (Asignada)                                      │
└─────────────────────────────────────────────────────────────┘
```

**Características**:
- Código de colores por prioridad
- Tiempo transcurrido en tiempo real
- Estado de ambulancia asignada
- Ordenamiento automático por prioridad y tiempo
- Click para ver detalles completos

---

#### 2. Dashboard de Despachador

**Propósito**: Asignar recursos y coordinar operaciones

##### A. Vista de Mapa Principal
```
┌─────────────────────────────────────────────────────────────┐
│ 🗺️ Mapa de Operaciones                    [Filtros ▼]      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                                                     │   │
│  │         🏥 Hospital Central                        │   │
│  │                                                     │   │
│  │    🚑 AMB-001 (En ruta)                           │   │
│  │         ↓                                          │   │
│  │         ↓                                          │   │
│  │    🔴 Emergencia Crítica                          │   │
│  │                                                     │   │
│  │                                                     │   │
│  │              🚑 AMB-002 (Disponible)              │   │
│  │                                                     │   │
│  │                                                     │   │
│  │    🟠 Emergencia Alta                             │   │
│  │                                                     │   │
│  │                      🏥 Clínica Norte              │   │
│  │                                                     │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Leyenda:                                                    │
│ 🔴 Crítica  🟠 Alta  🟡 Media  🟢 Baja                     │
│ 🚑 Verde: Disponible  🚑 Azul: Asignada  🚑 Roja: Ocupada  │
└─────────────────────────────────────────────────────────────┘
```

**Características**:
- Mapa interactivo en tiempo real
- Tracking GPS de ambulancias
- Marcadores de emergencias por prioridad
- Rutas visualizadas
- Clusters para múltiples elementos
- Filtros por estado, tipo, zona

---

##### B. Panel de Asignación
```
┌─────────────────────────────────────────────────────────────┐
│ Asignación de Recursos                                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Emergencia: EMG-20241125-0004                               │
│ 🔴 CRÍTICA - Paro Cardíaco                                 │
│ 📍 Calle 85 #15-30, Bogotá                                 │
│                                                             │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ Ambulancias Disponibles (5)                         │   │
│ │                                                     │   │
│ │ ✅ AMB-001  │  Avanzada  │  2.3 km  │  ETA: 4 min │   │
│ │    Desfibrilador, UCI Móvil                        │   │
│ │    [Asignar]                                       │   │
│ │ ─────────────────────────────────────────────────  │   │
│ │                                                     │   │
│ │ ✅ AMB-003  │  Básica    │  3.1 km  │  ETA: 6 min │   │
│ │    Equipamiento estándar                           │   │
│ │    [Asignar]                                       │   │
│ │ ─────────────────────────────────────────────────  │   │
│ │                                                     │   │
│ │ ✅ AMB-005  │  Avanzada  │  4.5 km  │  ETA: 8 min │   │
│ │    Desfibrilador, Soporte Avanzado                │   │
│ │    [Asignar]                                       │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Paramédicos Disponibles (8)                                 │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ ✅ Dr. Juan Martínez  │  Paramédico Avanzado       │   │
│ │ ✅ Enf. Ana López     │  Enfermera de Emergencias  │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│         [Asignación Automática]  [Asignar Seleccionados]   │
└─────────────────────────────────────────────────────────────┘
```

**Características**:
- Ordenamiento por proximidad
- Información de capacidades
- ETA calculado en tiempo real
- Asignación automática inteligente
- Asignación manual con selección

---

##### C. Dashboard de Métricas
```
┌─────────────────────────────────────────────────────────────┐
│ Dashboard - Operaciones en Tiempo Real                      │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│ │ 🚨 Pendientes│ │ ⚡ Activas   │ │ ✅ Hoy       │        │
│ │      3       │ │      12      │ │     45       │        │
│ └──────────────┘ └──────────────┘ └──────────────┘        │
│                                                             │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│ │ 🚑 Disponibles│ │ 🚑 Ocupadas  │ │ 👨‍⚕️ En Turno │        │
│ │      8       │ │      5       │ │     24       │        │
│ └──────────────┘ └──────────────┘ └──────────────┘        │
│                                                             │
│ Tiempo Promedio de Respuesta                                │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ Hoy:     4.2 min  ████████████░░░░░░░░  (↓ 0.3)   │   │
│ │ Semana:  4.8 min  ██████████████░░░░░░  (↓ 0.5)   │   │
│ │ Mes:     5.1 min  ███████████████░░░░░  (↑ 0.2)   │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Emergencias por Prioridad (Hoy)                             │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ 🔴 Crítica:  8  ████████░░░░░░░░░░░░░░░░░░░░  18%  │   │
│ │ 🟠 Alta:    15  ███████████████░░░░░░░░░░░░░  33%  │   │
│ │ 🟡 Media:   18  ██████████████████░░░░░░░░░░  40%  │   │
│ │ 🟢 Baja:     4  ████░░░░░░░░░░░░░░░░░░░░░░░░   9%  │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Zonas con Mayor Actividad                                   │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ 1. Centro        ████████████████████░░  12 casos  │   │
│ │ 2. Norte         ███████████████░░░░░░░   9 casos  │   │
│ │ 3. Sur           ████████████░░░░░░░░░░   7 casos  │   │
│ └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

**Características**:
- KPIs en tiempo real
- Gráficos interactivos
- Comparativas temporales
- Identificación de hotspots
- Alertas visuales

---

#### 3. Aplicación Móvil para Paramédicos

##### A. Vista de Emergencia Asignada
```
┌───────────────────────────┐
│ ☰  Emergencia Activa   ⚙️ │
├───────────────────────────┤
│                           │
│ 🔴 CRÍTICA                │
│ EMG-20241125-0001         │
│                           │
│ Paro Cardíaco             │
│ ⏱️ Asignada hace 2 min    │
│                           │
│ ┌───────────────────────┐ │
│ │   📍 Destino          │ │
│ │   Calle 45 #23-15     │ │
│ │   Bogotá              │ │
│ │                       │ │
│ │   🚗 3.2 km           │ │
│ │   ⏰ ETA: 5 min       │ │
│ │                       │ │
│ │   [🗺️ Navegar]        │ │
│ └───────────────────────┘ │
│                           │
│ 👤 Paciente               │
│ ┌───────────────────────┐ │
│ │ Juan Pérez            │ │
│ │ 65 años, Masculino    │ │
│ │ 🩸 O+                 │ │
│ │                       │ │
│ │ ⚠️ Alergias:          │ │
│ │ Penicilina            │ │
│ │                       │ │
│ │ 💊 Medicamentos:      │ │
│ │ Aspirina, Atorvastatina│ │
│ └───────────────────────┘ │
│                           │
│ 📞 Contacto Emergencia    │
│ María Pérez (Esposa)      │
│ [📞 Llamar]               │
│                           │
│ ┌───────────────────────┐ │
│ │ [Llegué al Sitio]     │ │
│ └───────────────────────┘ │
│                           │
│ ┌───────────────────────┐ │
│ │ [Iniciar Transporte]  │ │
│ └───────────────────────┘ │
└───────────────────────────┘
```

**Características**:
- Información crítica destacada
- Navegación integrada
- Acceso rápido a contactos
- Actualización de estado simple
- Offline-first design

---

##### B. Formulario de Atención
```
┌───────────────────────────┐
│ ☰  Reporte de Atención  💾 │
├───────────────────────────┤
│                           │
│ Signos Vitales            │
│ ┌───────────────────────┐ │
│ │ Presión Arterial      │ │
│ │ [120] / [80] mmHg     │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │ Frecuencia Cardíaca   │ │
│ │ [75] bpm              │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │ Saturación O2         │ │
│ │ [98] %                │ │
│ └───────────────────────┘ │
│ ┌───────────────────────┐ │
│ │ Temperatura           │ │
│ │ [36.5] °C             │ │
│ └───────────────────────┘ │
│                           │
│ Nivel de Consciencia      │
│ ○ Alerta                  │
│ ○ Verbal                  │
│ ○ Dolor                   │
│ ● Inconsciente            │
│                           │
│ Procedimientos Realizados │
│ ☑ RCP                     │
│ ☑ Desfibrilación          │
│ ☐ Intubación              │
│ ☑ Oxígeno suplementario   │
│                           │
│ Medicamentos Administrados│
│ ┌───────────────────────┐ │
│ │ + Agregar medicamento │ │
│ └───────────────────────┘ │
│                           │
│ Notas                     │
│ ┌───────────────────────┐ │
│ │                       │ │
│ │                       │ │
│ └───────────────────────┘ │
│                           │
│ [Guardar]  [Enviar]       │
└───────────────────────────┘
```

---

#### 4. Panel de Administración

##### A. Gestión de Ambulancias
```
┌─────────────────────────────────────────────────────────────┐
│ Gestión de Ambulancias                    [+ Nueva Ambulancia]│
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Filtros: [Todas ▼] [Estado ▼] [Tipo ▼]      🔍 Buscar...  │
│                                                             │
│ ┌─────────────────────────────────────────────────────┐   │
│ │ AMB-001  │  Mercedes Sprinter  │  🟢 Disponible     │   │
│ │ Tipo: Avanzada  │  Combustible: 85%  │  Km: 45,230  │   │
│ │ Último Mantenimiento: 15/11/2024                    │   │
│ │ [Ver Detalles] [Editar] [Mantenimiento]            │   │
│ ├─────────────────────────────────────────────────────┤   │
│ │ AMB-002  │  Ford Transit  │  🔵 Asignada            │   │
│ │ Tipo: Básica  │  Combustible: 60%  │  Km: 32,150    │   │
│ │ En servicio: EMG-20241125-0003                      │   │
│ │ [Ver Detalles] [Tracking]                          │   │
│ ├─────────────────────────────────────────────────────┤   │
│ │ AMB-003  │  Mercedes Sprinter  │  🔴 En Ruta        │   │
│ │ Tipo: UCI Móvil  │  Combustible: 45%  │  Km: 67,890 │   │
│ │ En servicio: EMG-20241125-0001                      │   │
│ │ [Ver Detalles] [Tracking]                          │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Paginación: ◀ 1 2 3 ... 10 ▶                               │
└─────────────────────────────────────────────────────────────┘
```

---

##### B. Reportes y Analítica
```
┌─────────────────────────────────────────────────────────────┐
│ Reportes y Analítica                                        │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Período: [01/11/2024] a [25/11/2024]  [Generar Reporte]   │
│                                                             │
│ Resumen Ejecutivo                                           │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐        │
│ │ Total        │ │ Completadas  │ │ Canceladas   │        │
│ │ Emergencias  │ │              │ │              │        │
│ │    1,247     │ │    1,198     │ │      49      │        │
│ └──────────────┘ └──────────────┘ └──────────────┘        │
│                                                             │
│ Tiempo Promedio de Respuesta                                │
│ ┌─────────────────────────────────────────────────────┐   │
│ │                                                     │   │
│ │     📊 Gráfico de Línea                            │   │
│ │        Tendencia de tiempos de respuesta           │   │
│ │                                                     │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Distribución por Tipo de Emergencia                        │
│ ┌─────────────────────────────────────────────────────┐   │
│ │                                                     │   │
│ │     🥧 Gráfico Circular                            │   │
│ │        Accidentes, Infartos, Trauma, etc.          │   │
│ │                                                     │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ Mapa de Calor - Zonas de Mayor Actividad                   │
│ ┌─────────────────────────────────────────────────────┐   │
│ │                                                     │   │
│ │     🗺️ Heatmap                                     │   │
│ │                                                     │   │
│ └─────────────────────────────────────────────────────┘   │
│                                                             │
│ [📥 Exportar PDF] [📊 Exportar Excel] [📧 Enviar Email]   │
└─────────────────────────────────────────────────────────────┘
```

---

### 🎨 Componentes UI Reutilizables

#### 1. Tarjeta de Emergencia
```jsx
<EmergencyCard
  code="EMG-20241125-0001"
  priority="CRITICAL"
  type="Paro Cardíaco"
  location="Calle 45 #23-15, Bogotá"
  patient="Juan Pérez, 65 años"
  status="EN_ROUTE"
  ambulance="AMB-001"
  elapsedTime="5 min"
  onClick={handleClick}
/>
```

**Diseño Visual**:
- Borde izquierdo grueso con color de prioridad
- Icono de tipo de emergencia
- Badge de estado
- Información jerárquica
- Hover effect con elevación

---

#### 2. Mapa Interactivo
```jsx
<EmergencyMap
  center={[4.7110, -74.0721]}
  zoom={12}
  emergencies={emergencies}
  ambulances={ambulances}
  hospitals={hospitals}
  onEmergencyClick={handleEmergencyClick}
  onAmbulanceClick={handleAmbulanceClick}
  showRoutes={true}
  clustering={true}
/>
```

**Características**:
- Marcadores personalizados por tipo
- Clustering inteligente
- Tooltips informativos
- Rutas animadas
- Controles de zoom y capas

---

#### 3. Timeline de Estados
```jsx
<StatusTimeline
  steps={[
    { status: 'CREATED', time: '14:32:15', completed: true },
    { status: 'ASSIGNED', time: '14:33:42', completed: true },
    { status: 'EN_ROUTE', time: '14:35:20', completed: true },
    { status: 'ON_SCENE', time: '14:40:15', completed: false },
    { status: 'TRANSPORTING', time: null, completed: false },
    { status: 'COMPLETED', time: null, completed: false }
  ]}
/>
```

**Diseño Visual**:
- Línea vertical con puntos
- Estados completados en color
- Estados pendientes en gris
- Timestamps
- Iconos por estado

---

#### 4. Badge de Prioridad
```jsx
<PriorityBadge priority="CRITICAL" />
<PriorityBadge priority="HIGH" />
<PriorityBadge priority="MEDIUM" />
<PriorityBadge priority="LOW" />
```

**Variantes**:
- 🔴 CRÍTICA (rojo)
- 🟠 ALTA (naranja)
- 🟡 MEDIA (amarillo)
- 🟢 BAJA (verde)

---

#### 5. Indicador de Estado de Ambulancia
```jsx
<AmbulanceStatusIndicator status="AVAILABLE" />
```

**Estados**:
- 🟢 Disponible
- 🔵 Asignada
- 🟣 En Ruta
- 🟠 En Escena
- 🔷 Transportando
- ⚫ Mantenimiento

---

### 📱 Responsive Design

#### Breakpoints
```css
--mobile: 320px;
--tablet: 768px;
--desktop: 1024px;
--wide: 1440px;
```

#### Adaptaciones por Dispositivo

**Mobile (< 768px)**:
- Navegación hamburger
- Tarjetas apiladas verticalmente
- Mapa en vista completa
- Formularios simplificados
- Bottom navigation

**Tablet (768px - 1024px)**:
- Sidebar colapsable
- Grid de 2 columnas
- Mapa con panel lateral
- Formularios en modal

**Desktop (> 1024px)**:
- Sidebar fijo
- Grid de 3-4 columnas
- Mapa con múltiples paneles
- Formularios en línea

---

### ♿ Accesibilidad

#### Cumplimiento WCAG 2.1 AA

1. **Contraste de Color**: Mínimo 4.5:1 para texto normal
2. **Navegación por Teclado**: Todos los elementos interactivos
3. **ARIA Labels**: Elementos semánticos
4. **Focus Visible**: Indicadores claros
5. **Tamaño de Toque**: Mínimo 44x44px
6. **Texto Alternativo**: Todas las imágenes
7. **Formularios**: Labels asociados
8. **Errores**: Mensajes descriptivos

---

### 🎭 Animaciones y Transiciones

```css
/* Transiciones suaves */
--transition-fast: 150ms ease-in-out;
--transition-base: 250ms ease-in-out;
--transition-slow: 350ms ease-in-out;

/* Animaciones de entrada */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideIn {
  from { transform: translateY(-10px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

/* Pulse para elementos críticos */
@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}
```

**Uso**:
- Fade in para modales
- Slide in para notificaciones
- Pulse para emergencias críticas
- Smooth scroll para navegación

---

### 🔔 Sistema de Notificaciones

#### Tipos de Notificaciones

1. **Toast (Temporal)**
   - Éxito: Verde
   - Error: Rojo
   - Advertencia: Naranja
   - Info: Azul
   - Duración: 3-5 segundos
   - Posición: Top-right

2. **Alert (Persistente)**
   - Requiere acción del usuario
   - Modal o banner
   - Botones de acción

3. **Badge (Contador)**
   - Notificaciones pendientes
   - Número en icono
   - Color rojo

4. **Sound (Sonido)**
   - Emergencias críticas
   - Asignaciones nuevas
   - Alertas importantes

---

### 🎨 Mockups de Alta Fidelidad

Los mockups detallados se crearán en Figma con:
- Todas las pantallas principales
- Flujos de usuario completos
- Estados de interacción (hover, active, disabled)
- Variantes responsive
- Componentes reutilizables
- Guía de estilos completa

---

### 📊 Métricas de UX

**Objetivos**:
- Tiempo de registro de emergencia: < 60 segundos
- Tiempo de asignación: < 30 segundos
- Tasa de error en formularios: < 5%
- Satisfacción de usuario: > 4.5/5
- Tiempo de carga inicial: < 2 segundos
- Tiempo de respuesta de UI: < 100ms

---

### 🔄 Feedback Visual

**Estados de Carga**:
- Skeleton screens para contenido
- Spinners para acciones
- Progress bars para procesos largos
- Shimmer effect para placeholders

**Estados de Error**:
- Mensajes claros y accionables
- Iconos descriptivos
- Sugerencias de solución
- Opción de reintentar

**Estados de Éxito**:
- Confirmación visual
- Animación de checkmark
- Mensaje descriptivo
- Auto-dismiss o acción siguiente
