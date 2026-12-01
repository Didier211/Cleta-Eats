# CletaEats

**CletaEats** es una plataforma integral de entregas a domicilio desarrollada como **proyecto universitario en equipo para la Universidad Nacional de Costa Rica (UNA)**. El repositorio reúne en un solo espacio los tres componentes principales del sistema: la aplicación móvil nativa para Android (**Kotlin + Jetpack Compose**), la API REST del servidor (**Node.js + Express + Sequelize/MySQL**) y el panel administrativo web (**React + Vite**).

---

## Estructura del proyecto

```text
ProyectoMoviles/
├── Movil/               # Aplicación móvil Android (Clientes y Repartidores)
├── BackendCletaEats/    # API REST en Node.js / Express + Sequelize (MySQL)
├── FrontendCletaEats/   # Panel web administrativo en React + Vite
├── .gitignore
└── README.md
```

---

## Funcionalidades principales

### Aplicación Móvil (`Movil/`)
Diseñada para dos roles de usuario (**Cliente** y **Repartidor**) con inicio de sesión unificado:

- **Modo Cliente:**
  - Registro, inicio de sesión y edición de perfil (incluyendo ubicación).
  - Exploración de restaurantes por categoría y visualización de combos disponibles.
  - Carrito de compras con cálculo de subtotal, IVA, costo de transporte y total.
  - Factura e historial de pedidos realizados.
  - Envío de quejas y calificaciones (amabilidad, tiempo de respuesta y presentación) asociadas a un pedido y repartidor.
- **Modo Repartidor:**
  - Consulta y edición de perfil y estado de disponibilidad.
  - Recepción, aceptación o rechazo de pedidos asignados automáticamente.
  - Visualización de ruta de entrega en mapa entre el restaurante y el cliente (**OpenStreetMap / OSMDroid + OSRM**).
  - Registro de entregas completadas e historial de entregas.
- **Tres modos de almacenamiento (`StorageMode`):**
  - **CletaEats (`REMOTE`):** Operación completa en línea contra la API REST.
  - **CletaOffline (`LOCAL`):** CRUD local en **SQLite** con caché de catálogo para operar sin conexión.
  - **CletaCloud (`CLOUD`):** Guardado local en **SQLite** y sincronización hacia **Firebase Firestore**.

### Backend / API REST (`BackendCletaEats/`)
Servidor REST que centraliza la lógica de negocio y persistencia relacional en **MySQL**:

- **Autenticación y usuarios:** Registro y login de administradores (`/api/admin`), login unificado móvil (`/api/auth/login`) y gestión de clientes (`/api/cliente`) y repartidores (`/api/repartidor`) con hash de contraseñas (`bcryptjs`).
- **Catálogo:** CRUD de restaurantes (`/api/restaurante`) y combos numerados del 1 al 9 por restaurante (`/api/combo`).
- **Pedidos transaccionales (`/api/pedido`):** Creación de pedidos con transacciones Sequelize, validación de pertenencia de combos al restaurante, asignación automática de un repartidor disponible y control de estados (`en preparación`, `en camino`, `entregado`, etc.).
- **Quejas y amonestaciones (`/api/queja`):** Registro de quejas por pedido que incrementa automáticamente las amonestaciones del repartidor y suspende su cuenta al acumular 4.

### Panel Web Administrativo (`FrontendCletaEats/`)
Interfaz web para la administración de la plataforma:

- Autenticación de administradores (`/login`, `/register`, rutas protegidas).
- Gestión de **clientes**, **repartidores**, **restaurantes** (con selección de coordenadas mediante mapa **Leaflet**) y **combos** (con carga de imágenes hacia Cloudinary).
- Supervisión de **pedidos**, **quejas** y módulo de **reportes**.

---

## Tecnologías utilizadas

- **Móvil (`Movil/`):**
  - Kotlin `2.0.21`, Android Gradle Plugin `8.7.3`, `minSdk 24` / `targetSdk 35`
  - Jetpack Compose + Material 3 + Navigation Compose + ViewModel + Fragments
  - Retrofit `2.11.0` + Gson + OkHttp
  - SQLite (`SQLiteOpenHelper`)
  - Firebase Firestore (`firebase-bom:34.13.0`)
  - OSMDroid (`6.1.18`), Google Play Services Location (`21.2.0`) y OSRM
  - Coil Compose para carga de imágenes
- **Backend (`BackendCletaEats/`):**
  - Node.js, Express `5.2.1`, CORS, `dotenv`
  - Sequelize `6.37.8` + `mysql2` (MySQL / Aiven SSL)
  - `bcryptjs` para cifrado de contraseñas
- **Frontend Web (`FrontendCletaEats/`):**
  - React `19`, Vite `8`, React Router DOM `7`
  - Axios, Leaflet + React Leaflet

---

## Requisitos previos

- **Node.js** (v18 o superior recomendado) y **npm**
- **Android Studio** (con JDK 11+ y Android SDK)
- Una instancia de **MySQL** (local o en la nube, por ejemplo Aiven)
- *(Opcional para modo Cloud en Android)* Proyecto de **Firebase** con Firestore habilitado

---

## Cómo ejecutar el proyecto

### 1. Backend (`BackendCletaEats`)

1. Ingresa al directorio del servidor e instala las dependencias:
   ```bash
   cd BackendCletaEats
   npm install
   ```
2. Crea un archivo `.env` en `BackendCletaEats/.env` con las credenciales de tu base de datos MySQL:
   ```env
   DB_HOST=tu_host_mysql
   DB_PORT=3306
   DB_NAME=tu_base_de_datos
   DB_USER=tu_usuario
   DB_PASSWORD=tu_contrasena
   PORT=3000
   ```
3. Inicia el servidor:
   ```bash
   node src/index.js
   ```
   Al iniciar, Sequelize probará la conexión y sincronizará las tablas automáticamente.

### 2. Panel Web Administrativo (`FrontendCletaEats`)

1. Ingresa al directorio del frontend e instala las dependencias:
   ```bash
   cd FrontendCletaEats
   npm install
   ```
2. *(Opcional)* Si deseas apuntar a tu backend local en lugar de la URL remota desplegada, actualiza las constantes `API` / `API_URL` en los componentes de `FrontendCletaEats/src/components/`.
3. Ejecuta el servidor de desarrollo:
   ```bash
   npm run dev
   ```

### 3. Aplicación Móvil (`Movil`)

1. Abre la carpeta `Movil/` en **Android Studio**.
2. Asegúrate de contar con:
   - `Movil/local.properties` apuntando a tu Android SDK (`sdk.dir=...`).
   - `Movil/app/google-services.json` (archivo de configuración de Firebase necesario para compilar con el plugin `com.google.gms.google-services` y usar el modo `CletaCloud`).
3. Si deseas apuntar a un backend local en lugar del despliegue remoto, actualiza `BASE_URL` en `Movil/app/src/main/java/com/una/cletaeats/utils/Constants.kt`.
4. Sincroniza Gradle y ejecuta la aplicación en un emulador o dispositivo físico Android.

---

## Nota académica

Proyecto universitario desarrollado en equipo para la **Universidad Nacional de Costa Rica (UNA)**.
