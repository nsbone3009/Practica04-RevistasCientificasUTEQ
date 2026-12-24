# 📚 App Móvil - Revistas Científicas UTEQ

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg)](https://kotlinlang.org/)
[![MinSDK](https://img.shields.io/badge/MinSDK-23%20%28Android%206.0%29-blue.svg)](https://developer.android.com/about/versions/marshmallow)
[![TargetSDK](https://img.shields.io/badge/TargetSDK-35-brightgreen.svg)](https://developer.android.com/about/versions/15)
[![License](https://img.shields.io/badge/License-Academic-orange.svg)]()

Aplicación móvil nativa para Android desarrollada en **Kotlin** para la **Universidad Técnica Estatal de Quevedo (UTEQ)**. Permite explorar de forma intuitiva el portal de revistas científicas de la institución, consultar sus diferentes ediciones y volúmenes, buscar artículos científicos y acceder a sus contenidos en formato **HTML** o descargar el archivo **PDF** oficial.

---

## 📸 Evidencia de Funcionamiento (Screenshots)

<div align="center">

| 📖 1. Revistas Científicas | 📚 2. Ediciones de la Revista | 📄 3. Artículos Científicos |
| :---: | :---: | :---: |
| <img src="screenshots/revistas.png" width="280" alt="Lista de Revistas UTEQ" /> | <img src="screenshots/ediciones.png" width="280" alt="Ediciones y Volúmenes" /> | <img src="screenshots/articulos.png" width="280" alt="Listado de Artículos" /> |
| **Exploración General**<br>Búsqueda de revistas activas (CSYE, CYT, INGENIO). | **Filtrado por Año**<br>Listado de volúmenes con selección por año. | **Detalle y Acciones**<br>Buscador de artículos, lectura HTML y descarga PDF. |

</div>

---

## ✨ Características Principales

- **Catálogo de Revistas Científicas:**
  - Consulta en tiempo real a las revistas publicadas por la UTEQ.
  - Buscador integrado para filtrar por título o sigla de la revista.
  - Estado de carga, manejo de errores de conexión y pantallas de contenido vacío.

- **Explorador de Ediciones y Volúmenes:**
  - Muestra la portada institucional y metadatos de cada volumen/número.
  - Filtro dinámico mediante menú desplegable (*Spinner*) para seleccionar el año de publicación.
  - Ordenamiento automático mostrando las ediciones más recientes primero.

- **Artículos e Investigaciones:**
  - Información detallada por artículo: Título, sección, autores, fecha de publicación y código DOI.
  - Buscador multi-campo en tiempo real (filtra por título, autor o sección).
  - Enlaces interactivos al DOI.

- **Lectura HTML y Descarga PDF:**
  - Visor **WebView** optimizado y seguro para renderizar los artículos en formato web.
  - Descarga directa del archivo PDF oficial del artículo utilizando el `DownloadManager` integrado de Android.
  - Verificación de seguridad de dominios HTTPS restringido a `revistas.uteq.edu.ec`.

---

## 🛠️ Tecnologías y Librerías

- **Lenguaje:** [Kotlin](https://kotlinlang.org/)
- **UI & Layouts:** Material Design 3 (`com.google.android.material`), `ConstraintLayout`, `RecyclerView`, `CardView`.
- **Conexión a Servicios Web:** [Volley](https://github.com/google/volley) (`com.android.volley:volley:1.2.1`) para peticiones HTTP REST asíncronas con política de reintentos y timeout de seguridad.
- **Carga de Imágenes:** [Glide](https://github.com/bumptech/glide) (`com.github.bumptech.glide:glide:4.16.0`) para descarga y almacenamiento en caché de las portadas institucionales.
- **Gestión de Descargas:** `DownloadManager` de Android para descargas seguras en segundo plano en la carpeta de descargas del dispositivo.
- **Seguridad:** Validación de esquema `HTTPS` y verificación de host estricta.

---

## 🏗️ Estructura del Proyecto

```
Practica04_12RevistasCientificasUTEQ/
├── app/src/main/
│   ├── java/ec/edu/uteq/revistas/
│   │   ├── adapters/
│   │   │   ├── RevistaAdapter.kt       # Adaptador para el listado de revistas
│   │   │   ├── IssueAdapter.kt         # Adaptador para volúmenes y ediciones
│   │   │   └── PublicacionAdapter.kt   # Adaptador para artículos científicos
│   │   ├── api/
│   │   │   ├── Api.kt                  # Cliente Volley singleton para consumir los JSON del WS
│   │   │   └── Enlaces.kt              # Gestor de validación de URLs y descargas con DownloadManager
│   │   ├── models/
│   │   │   ├── Revista.kt              # Modelo de datos de Revista
│   │   │   ├── Issue.kt                # Modelo de datos de Edición/Volumen
│   │   │   └── Publicacion.kt          # Modelo de datos de Artículo/Publicación
│   │   ├── RevistasActivity.kt         # Pantalla principal (Catálogo de revistas)
│   │   ├── IssuesActivity.kt           # Pantalla de ediciones por revista
│   │   ├── PubsActivity.kt             # Pantalla de artículos por edición
│   │   └── HtmlActivity.kt             # Visor WebView para artículos y descarga PDF
│   └── res/
│       ├── layout/                     # Diseños XML adaptativos con estados (carga, error, vacío)
│       └── drawable/                   # Iconos institucionales y vectores de interfaz
├── screenshots/                        # Capturas de pantalla en alta resolución para el README
│   ├── revistas.png
│   ├── ediciones.png
│   └── articulos.png
└── README.md
```

---

## 🌐 Consumo de Web Services (API REST)

La aplicación interactúa con los siguientes endpoints oficiales del portal de revistas UTEQ:

| Recurso | Endpoint | Parámetros | Descripción |
| :--- | :--- | :--- | :--- |
| **Revistas** | `journals.php` | Ninguno | Obtiene el listado completo de revistas académicas. |
| **Ediciones** | `issues.php` | `j_id={journal_id}` | Obtiene las ediciones/volúmenes de una revista específica. |
| **Artículos** | `pubs.php` | `i_id={issue_id}` | Obtiene los artículos científicos publicados en una edición. |

Base URL: `https://revistas.uteq.edu.ec/ws/`

---

## 📋 Requisitos para Ejecución

- **Android Studio:** Ladybug (2024.2.1) o superior.
- **JDK:** Java 11
- **Gradle:** 8.13 / AGP 8.9.1 / Kotlin 2.0.21
- **Dispositivo Mínimo:** Android 6.0 (API level 23) o superior.
- **Conexión a Internet:** Requerida para consultar los Web Services y descargar PDFs.

---

## 🚀 Cómo Ejecutar el Proyecto

1. Clona este repositorio o descarga el código fuente:
   ```bash
   git clone https://github.com/tu-usuario/Practica04_12RevistasCientificasUTEQ.git
   ```
2. Abre el proyecto en **Android Studio**.
3. Espera a que la sincronización de **Gradle** finalice.
4. Conecta un dispositivo físico con depuración USB habilitada o inicia un Emulador Android (AVD).
5. Haz clic en **Run 'app'** (`Shift + F10`).

---

## 🏛️ Créditos Institucionales

**Universidad Técnica Estatal de Quevedo (UTEQ)**  
*Facultad de Ciencias de la Ingeniería*  
*Carrera de Ingeniería en Sistemas / Software*  
Quevedo - Los Ríos - Ecuador  
