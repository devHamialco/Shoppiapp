# Shoppiapp

Aplicación móvil Android (versión beta) desarrollada en Kotlin y Jetpack Compose orientada a **minisúpers y tiendas de abarrotes**. Permite a los clientes registrarse, explorar un catálogo de productos por categorías, administrar su carrito con validación de cupones, simular pedidos con seguimiento de estado y gestionar su perfil con visualización de domicilio en mapa.

![Vista principal del proyecto](app/src/main/assets/portada.jpeg)

## 1. Descripción general

### 1.1. Propósito

Shoppiapp nace como una versión beta desarrollada para la asignatura **Programación para Dispositivos Móviles**, con la visión de evolucionar hacia una plataforma completa de comercio móvil para **minisúpers y tiendas de abarrotes**. En esta primera etapa se prioriza una arquitectura limpia por capas, persistencia relacional con transacciones atómicas, seguridad básica de credenciales, diseño adaptable y validación de flujos esenciales de compra.

### 1.2. Funcionalidades principales

- **Autenticación y multicuenta**: registro con campos estructurados (*Nombre(s)*, *Apellido(s)*, teléfono de 10 dígitos, contraseña con confirmación e ícono de visibilidad, y dirección separada en calle, número exterior, número interior opcional, colonia y ciudad), inicio de sesión con selector para cambiar de cuenta y creación de nuevas cuentas.
- **Catálogo y búsqueda**: catálogo de muestra organizado por categorías, carrusel promocional 4:3 con avance automático cada 3 segundos, barra de búsqueda fija por nombre de producto y filtrado por categoría desde el menú lateral.
- **Carrito persistente y cupones**: ajuste rápido de cantidades, eliminación de líneas, persistencia por usuario en SQLite y validación de cupones desde base de datos (verificación de vigencia, monto mínimo y aplicación de porcentaje de descuento).
- **Checkout y seguimiento de pedidos**: confirmación atómica en modalidad *A domicilio* o *Pickup* con folio único (`PED-YYYYMMDD-NNNN`), historial ordenado del más reciente al más antiguo, transiciones de estado basadas en marcas de tiempo persistidas (`Pendiente` → `En camino` / `Listo para recoger` → `Entregado`) y cancelación condicional únicamente en estado `Pendiente`.
- **Perfil ("Mis datos") con mapa**: edición de datos personales, cambio opcional de contraseña, registro de la última fecha de inicio de sesión y visualización del domicilio mediante geocodificación con OpenStreetMap (Nominatim) y mosaicos CARTO Voyager con controles de zoom.

## 2. Stack tecnológico

| Tecnología | Versión | Propósito |
| :---- | :---- | :---- |
| Kotlin | 2.2.10 | Lenguaje principal de desarrollo Android |
| Jetpack Compose (BOM) + Material 3 | 2026.02.01 | Construcción declarativa de interfaces de usuario y accesibilidad |
| Android Gradle Plugin (AGP) | 9.4.1 | Compilación y empaquetado del proyecto (`minSdk` 24, `targetSdk`/`compileSdk` 37) |
| SQLite nativo (`SQLiteOpenHelper`) | Esquema v4 | Persistencia local multicuenta, transacciones atómicas y migraciones |
| OpenStreetMap Nominatim + CARTO Raster Tiles | REST / PNG | Geocodificación de direcciones y renderizado nativo de mosaicos del mapa |
| JUnit 4 | 4.13.2 | Pruebas unitarias de dominio, validadores, cupones y seguridad |

## 3. Arquitectura del sistema

### 3.1. Diseño arquitectónico

La aplicación sigue una arquitectura **MVVM por capas** (`domain`, `data`, `ui`) con flujo de estado unidireccional (`StateFlow<ShoppiUiState>`):

- **Capa `domain`**: modelos inmutables (`User`, `Address`, `Product`, `CartLine`, `Order`, `Coupon`), reglas de negocio (`OrderTimingConfig`, `CouponEvaluator`), validadores (`InputValidators`), formateadores monetarios en centavos enteros (`CurrencyFormatter`) y derivación de contraseñas con salt (`PasswordHasher`).
- **Capa `data`**: esquema relacional y migraciones v1→v4 (`ShoppiDatabaseHelper`), DAOs especializados (`UserDao`, `ProductDao`, `CartDao`, `OrderDao`, `CouponDao`), catálogo de muestra (`InitialCatalog`) y repositorio (`ShoppiRepository`) que ejecuta toda E/S en `Dispatchers.IO`.
- **Capa `ui`**: `ShoppiViewModel` para coordinación de estado y navegación, pantallas declarativas stateless (`AuthScreens`, `FeedScreen`, `CartScreen`, `OrdersScreen`, `ProfileScreen`), tema personalizado y componentes reutilizables (`AssetImage`, `AddressFormFields`, `AddressMapCard`, `ResponsiveButtonText`).

### 3.2. Estructura del repositorio

```text
Shoppiapp/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/
│       │   │   ├── carrusel/          # Banners promocionales de muestra
│       │   │   ├── productos/         # Imágenes de muestra por categoría
│       │   │   └── portada.jpeg
│       │   ├── java/com/example/shoppiapp/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/              # catalog, local (SQLite + DAOs), repository
│       │   │   ├── domain/            # formatting, model, security, validation
│       │   │   └── ui/                # components, screens, state, theme
│       │   └── res/                   # app_logo.png, app_icon.png, mipmaps adaptativos
│       └── test/java/com/example/shoppiapp/
│           └── ShoppiDomainTest.kt    # Pruebas unitarias de dominio
├── docs/
│   └── Documentacion_integral.pdf
├── gradle/libs.versions.toml
└── README.md
```

## 4. Instalación y ejecución

### 4.1. Requisitos previos

- **Android Studio** reciente con soporte para AGP 9.4.1 y Kotlin 2.2.10.
- **JDK 11** o superior.
- **Android SDK 37** instalado y emulador o dispositivo físico con **Android 7.0 (API 24)** o superior.
- *(Opcional para el mapa)* Una API Key gratuita de **CARTO Basemaps** (si no se configura, el mapa utiliza el servidor de respaldo de OpenStreetMap).

### 4.2. Instalación y configuración

1. Clonar el repositorio:
   ```bash
   git clone <URL_DEL_REPOSITORIO>
   cd Shoppiapp
   ```
2. Abrir el proyecto en Android Studio para generar `local.properties` con la ruta `sdk.dir`.
3. Agregar tu clave de CARTO en `local.properties` (archivo ignorado por Git):
   ```properties
   CARTO_API_KEY=tu_api_key_de_carto
   ```

### 4.3. Ejecución

- **Desde Android Studio**: seleccionar un emulador o dispositivo físico y pulsar **Run (`app`)**.
- **Desde terminal (Windows PowerShell)**:
  ```powershell
  .\gradlew.bat testDebugUnitTest assembleDebug
  ```
  El APK de depuración se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## 5. Demostración

### 5.1. Interfaces del sistema

Flujos principales disponibles en la versión beta:
1. **Registro e inicio de sesión**: creación de cuenta con dirección estructurada, cambio de cuenta y validación de formularios.
2. **Feed principal**: navbar con buscador fijo, logo interactivo, carrusel promocional 4:3, cuadrícula de productos en dos columnas y barra inferior de carrito.
3. **Mi Carrito**: gestión de cantidades, ingreso y validación de cupones, resumen de subtotal/descuento/total y selección de entrega (*A domicilio* o *Pickup*).
4. **Mis pedidos**: historial cronológico con estados simulados y cancelación condicional.
5. **Mis datos**: edición de perfil, última fecha de inicio de sesión y minimapa con controles de zoom.

### 5.2. Acceso al producto

- **Código fuente**: disponible en este repositorio de GitHub.
- **Ejecutable**: compilable localmente en formato APK mediante `assembleDebug` o distribuible desde la sección *Releases* del repositorio.

## 6. Estado del proyecto

### 6.1. Estado actual

**Versión Beta (v0.1 / prototipo funcional)**: implementa el flujo completo del lado del cliente con datos locales de muestra, persistencia SQLite v4, cupones, seguimiento simulado de pedidos, perfil editable con mapa y texto responsivo en botones, respaldado por pruebas unitarias.

### 6.2. Limitaciones y mejoras futuras

- **Limitaciones actuales**: opera de forma local en el dispositivo con catálogo de muestra, sin servidor backend, pagos reales ni sincronización multi-dispositivo.
- **Hoja de ruta (evolución hacia producto para minisúpers y abarrotes)**:
  - **Módulo para el comercio**: versión o panel administrativo para que la tienda actualice su inventario en tiempo real y gestione pedidos entrantes.
  - **Pagos en línea**: integración de pasarela de pagos segura para cobros digitales.
  - **Backend y sincronización**: API remota, autenticación en la nube y notificaciones push de estado de pedido.

## 7. Documentación complementaria

- [Documentación Integral de Ingeniería Implementada](docs/Documentacion_integral.pdf)

## 8. Contexto académico

| Información | Detalles |
| :---- | :---- |
| Institución | Universidad Autónoma de Occidente |
| Programa educativo | Ingeniería de Software |
| Asignatura | Programación para Dispositivos Móviles |
| Asesor académico | M.C. Sergio Galván Martínez |
| Periodo | Agosto – Diciembre 2026 |

## 9. Autoría y contribuciones

| Integrante | Rol | Contribuciones |
| :---- | :---- | :---- |
| Hadasa Miriam Alanis Contreras | Desarrolladora Android / Autora | Diseño funcional, arquitectura MVVM, implementación en Kotlin y Jetpack Compose, persistencia SQLite, pruebas y documentación |

## 10. Licencia

Este proyecto se desarrolla inicialmente con fines académicos y como base de un producto en evolución. Puedes consultar y estudiar el código fuente citando la autoría original.
