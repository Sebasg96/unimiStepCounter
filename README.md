# 👣 UniminutoStepCounter

Aplicación Android de contador de pasos desarrollada con **Kotlin** y **Jetpack Compose**, como proyecto académico para la asignatura de desarrollo móvil en **UNIMINUTO**.

---

## 📱 Capturas de pantalla

> Ejecutar en dispositivo físico para ver la app en funcionamiento.

---

## 🚀 Funcionalidades

- **📡 Lectura del acelerómetro en tiempo real** — Muestra los valores de los ejes X, Y y Z en m/s²
- **🦶 Conteo de pasos** — Algoritmo de detección basado en magnitud y cruce de umbral
- **🎯 Meta diaria** — Progreso visual hacia la meta de 10,000 pasos
- **💾 Registro diario** — Guarda automáticamente los pasos de cada día con Room Database
- **📊 Historial gráfico** — Gráfico de barras de los últimos 7 días con estadísticas
- **▶️ Iniciar / Pausar** — Control del tracking con gestión del ciclo de vida del sensor

---

## 🏗️ Arquitectura

El proyecto sigue el patrón **MVVM** (Model-View-ViewModel):

```
com.example.uniminutostepcounter/
├── data/
│   ├── StepRecord.kt          # Entidad Room (registro diario)
│   ├── StepDao.kt             # DAO con operaciones CRUD
│   └── StepDatabase.kt        # Base de datos (Singleton)
├── sensor/
│   ├── AccelerometerManager.kt # Gestión del SensorManager
│   └── StepDetector.kt        # Algoritmo de detección de pasos
├── viewmodel/
│   └── StepCounterViewModel.kt # Estado reactivo + coordinación
├── ui/
│   ├── screens/
│   │   ├── HomeScreen.kt      # Pantalla principal
│   │   └── HistoryScreen.kt   # Historial con gráfico
│   └── theme/
│       ├── Color.kt           # Paleta fitness (verde/azul)
│       ├── Theme.kt           # Esquema light/dark
│       └── Type.kt            # Tipografía
└── MainActivity.kt            # Entry point + navegación
```

---

## 🧠 Algoritmo de Detección de Pasos

El algoritmo implementado en `StepDetector.kt` funciona en cuatro etapas:

1. **Magnitud** — Combina los tres ejes en un solo valor:
   ```
   magnitud = √(x² + y² + z²)
   ```

2. **Filtro de paso bajo** — Suaviza la señal para eliminar ruido:
   ```
   filtrada = α × magnitud + (1 - α) × filtrada_anterior   (α = 0.2)
   ```

3. **Cruce de umbral** — Detecta cuando la señal supera 11.0 m/s² (mayor que la gravedad ~9.81 m/s²)

4. **Anti-rebote** — Intervalo mínimo de 250ms entre pasos consecutivos

---

## 🛠️ Stack Tecnológico

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Kotlin | 2.2.10 | Lenguaje principal |
| Jetpack Compose | BOM 2024.09 | UI declarativa |
| Room | 2.7.1 | Persistencia local |
| Navigation Compose | 2.9.0 | Navegación entre pantallas |
| KSP | 2.2.10-2.0.2 | Procesamiento de anotaciones de Room |
| Android SensorManager | — | Acceso al acelerómetro |
| Material 3 | — | Componentes y tema |

---

## ⚙️ Configuración del Proyecto

### Requisitos

- **Android Studio** Hedgehog o superior
- **Android SDK** API 24+ (Android 7.0 Nougat)
- **Dispositivo físico** (el emulador no tiene acelerómetro real)

### Pasos para ejecutar

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/tu-usuario/uniminutoStepCounter.git
   ```

2. Abrir en **Android Studio**

3. Conectar un dispositivo Android con **depuración USB** activada

4. Ejecutar con ▶️ **Run app**

---

## 📋 Permisos y Sensores

El acelerómetro **no requiere permisos de usuario** en Android. Solo se declara el requisito de hardware en `AndroidManifest.xml`:

```xml
<uses-feature
    android:name="android.hardware.sensor.accelerometer"
    android:required="true" />
```

Esto previene la instalación en dispositivos sin acelerómetro en la Play Store.

---

## 🗄️ Base de Datos

Room Database con una sola tabla `step_records`:

| Campo | Tipo | Descripción |
|-------|------|-------------|
| `id` | Long (PK) | Auto-generado |
| `date` | String | Fecha en formato `yyyy-MM-dd` (único) |
| `stepCount` | Int | Número de pasos del día |

Los datos se guardan automáticamente cada 10 pasos y al pausar la app.

---

## 👨‍💻 Autor

**Sebastian** — Proyecto académico UNIMINUTO  
Asignatura: Desarrollo de Aplicaciones Móviles

---

## 📄 Licencia

Este proyecto fue desarrollado con fines académicos.
