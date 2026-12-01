# DiccionarioApp

Aplicación móvil para Android desarrollada en **Java** utilizando **Android Studio** y **SQLite**. Permite registrar, consultar, buscar, editar y eliminar palabras junto con sus definiciones y su ubicación geográfica de manera local en el dispositivo.

## Características principales

- **Pantalla de inicio (`PantallaCarga`):** Muestra el logotipo de la aplicación sobre un fondo personalizado durante unos segundos antes de redirigir automáticamente a la pantalla principal.
- **Listado y búsqueda en tiempo real (`MainActivity`):** Muestra todas las palabras almacenadas mediante un `RecyclerView` y permite filtrarlas dinámicamente usando un `SearchView`.
- **Gestión completa de registros:**
  - **Agregar con geolocalización (`MainActivity2`):** Formulario para guardar nuevas palabras y sus definiciones, capturando automáticamente las coordenadas GPS/Red del lugar donde se registran.
  - **Visualizar y abrir en mapa (`VerActivity`):** Pantalla de detalle para consultar la palabra, su definición, las coordenadas guardadas y abrir la ubicación directamente en la aplicación de mapas del dispositivo.
  - **Editar y eliminar (`editarActivity` / `VerActivity`):** Opciones para modificar el contenido existente o eliminar registros de la base de datos.
- **Almacenamiento local:** Persistencia de datos en el dispositivo mediante SQLite sin necesidad de conexión a internet (solo requiere acceso a mapas externos si se abre la ubicación).

## Estructura del proyecto

```text
app/src/main/java/com/example/myapplication/
├── adaptadores/
│   └── listaPalabrasAdapter.java   # Adaptador para el RecyclerView y lógica de filtrado
├── db/
│   ├── DbHelper.java               # Creación y actualización de la base de datos SQLite
│   └── DbPalabras.java             # Operaciones CRUD (insertar, mostrar, editar, eliminar)
├── entidades/
│   └── Palabras.java               # Modelo de datos (ID, palabra, definición, latitud y longitud)
├── PantallaCarga.java              # Actividad inicial (Launcher / Splash)
├── MainActivity.java               # Pantalla principal con lista y buscador
├── MainActivity2.java              # Pantalla para agregar nuevos registros y capturar ubicación GPS
├── VerActivity.java                # Pantalla de detalle, vista en mapa y opción de borrado
└── editarActivity.java             # Pantalla para editar palabras existentes
```

## Tecnologías y permisos utilizados

- **Lenguaje:** Java
- **Entorno de desarrollo:** Android Studio
- **Base de datos:** SQLite (`SQLiteOpenHelper`, `ContentValues`)
- **Sensores y servicios:** `LocationManager` y `LocationListener` (GPS / Network Provider) e `Intent.ACTION_VIEW` (`geo:`) para integración con mapas
- **Permisos:** `ACCESS_FINE_LOCATION` y `ACCESS_COARSE_LOCATION`
- **Componentes de interfaz:** `ConstraintLayout`, `RelativeLayout`, `RecyclerView`, `SearchView`, `FloatingActionButton`

## Cómo ejecutar el proyecto

1. Clona este repositorio en tu computadora:
   ```bash
   git clone https://github.com/Joaquinb-b/DiccionarioApp.git
   ```
2. Abre **Android Studio** y selecciona **File > Open** buscando la carpeta `DiccionarioApp`.
3. Espera a que **Gradle** termine de sincronizar las dependencias del proyecto.
4. Conecta un dispositivo Android (con depuración USB activada) o inicia un emulador, acepta el permiso de ubicación al agregar una palabra y presiona el botón **Run** (`Shift + F10`).
