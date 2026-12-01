# POS — Backend

API REST del punto de venta: ventas, cajas, inventario, clientes y crédito, compras, cotizaciones, promociones, finanzas y administración de usuarios. Es un monolito **Spring Boot 4 / Java 21** sobre **MongoDB**; el frontend (`../../frontend`) y el catálogo público (`../../ecommerce`) son clientes estáticos que lo consumen por HTTP.

Este README cubre la **base de la arquitectura** (capas, modelo de datos, seguridad y operación), no cada módulo de negocio.

## Mapa del código

Paquete raíz: `com.bcsystems.siga`

| Paquete | Responsabilidad |
|---|---|
| `controller/` | Endpoints REST (`/api/v1/...`). Validan entrada, aplican `@PreAuthorize` y delegan. 24 controladores. |
| `service/` + `service/impl/` | Reglas de negocio y transacciones (`@Transactional`). Interfaz + implementación. |
| `repository/` | Acceso a MongoDB. Todos extienden `SigaRepository`; las consultas complejas viven en fragmentos `*RepositoryCustom`. |
| `repository/support/` | `SigaRepository`/`SigaMongoRepository` (base) y `Q` (filtros opcionales, sumas, búsqueda). |
| `domain/` | Documentos MongoDB (40 colecciones) y enums de negocio (`domain/en`). |
| `dto/` | Records de entrada y salida. Las entidades nunca se exponen directo. |
| `mongo/` | Infraestructura de datos: `@AutoIncrement`, `@RefValue` y sus callbacks. |
| `auth/` | JWT en cookies, refresh con rotación, filtro de autenticación, límite de intentos. |
| `config/` | Seguridad/CORS, MongoDB, recursos estáticos y seeds de arranque. |
| `exception/` | `GlobalExceptionHandler` y excepciones de dominio. |

## Contexto del sistema

```mermaid
flowchart LR
    UI[Frontend POS] <-->|HTTPS| NGX[nginx]
    CAT[Catálogo público] -->|GET /api/v1/catalogo| NGX
    NGX -->|/api/ y /uploads/| API[Backend API :8045]
    API <-->|Spring Data MongoDB| DB[(MongoDB replica set)]
    API <-->|archivos| FS[(uploads/multimedia)]
```

nginx sirve el frontend estático y hace proxy de `/api/` y `/uploads/` al backend. El backend no mantiene sesión en memoria: la autenticación es stateless (JWT) y el estado vive en MongoDB.

## Flujo de una petición

```mermaid
flowchart LR
    REQ[Petición] --> F[JwtAuthenticationFilter]
    F --> C[Controller<br/>@PreAuthorize]
    C --> S[Service<br/>@Transactional]
    S --> R[Repository<br/>SigaRepository + fragmentos]
    R --> M[(MongoDB)]
    S -. error .-> E[GlobalExceptionHandler]
```

| Capa | Regla |
|---|---|
| Controller | No contiene lógica de negocio. Devuelve DTOs. |
| Service | Único lugar con transacciones y reglas. Registra auditoría (`AuditoriaService`). |
| Repository | Sin lógica de negocio. Los filtros opcionales y agregaciones van en `*RepositoryCustomImpl`. |

## Modelo de datos (MongoDB)

El sistema se migró de MySQL/JPA conservando los contratos hacia el frontend. Estas convenciones son la base y deben respetarse al agregar entidades:

| Tema | Convención |
|---|---|
| Identificadores | Cada documento tiene `_id` (ObjectId, campo `id`) **y** un entero autoincremental (`idVenta`, `idProducto`, ...) con `@AutoIncrement`. La API y los DTOs usan solo el entero. Los contadores viven en la colección `counters` y se incrementan de forma atómica, fuera de la transacción (un rollback puede dejar huecos). |
| Búsqueda por entero | `SigaRepository` ofrece `findById(Integer)`, `existsById(Integer)`, `deleteById(Integer)` y `findAllByIntegerIds(...)`. |
| Relaciones | `@DBRef(lazy = true)` entre colecciones. Las relaciones eager se marcan `@DBRef` sin lazy. |
| Consultas a través de relaciones | Spring Data **no filtra a través de un `@DBRef`**. Por eso cada documento guarda copias desnormalizadas de los ids que se consultan (`@RefValue("caja.sucursal.idSucursal") cajaSucursalIdSucursal`). Se rellenan al guardar y los métodos derivados (`findByCajaSucursalIdSucursal`) las usan. Solo para datos inmutables (ids, fechas de creación). |
| Colecciones hijas | No hay cascada ni `orphanRemoval`. Los `@OneToMany` originales son referencias inversas de solo lectura (`@DocumentReference`); el servicio guarda y borra los detalles explícitamente. |
| Concurrencia | `@Version` (bloqueo optimista) en `Producto`, `InventarioSucursal`, `Caja`, `Cliente` y `Credito`. Un conflicto responde `409`. |
| Transacciones | `MongoTransactionManager`. **Requiere MongoDB como replica set** (Atlas ya lo es). |
| Dinero y cantidades | Cantidades y existencias: `BigDecimal` guardado como `Decimal128`. Precios, totales y saldos: `Double`. |
| Fechas | `LocalDateTime`. La JVM arranca en `America/Mexico_City`; Mongo guarda en UTC. |
| Índices | Se crean al arrancar (`auto-index-creation`). Los campos únicos que admiten nulo son `sparse`. |
| Consultas complejas | Fragmentos `XRepositoryCustom` + `XRepositoryCustomImpl` (Spring Data los detecta por nombre). `Q` aporta filtros opcionales y búsqueda de texto **sin distinguir mayúsculas ni acentos**. |

## Seguridad y sesión

| Elemento | Comportamiento |
|---|---|
| Autenticación | JWT en cookies `HttpOnly`: `SIGA_ACCESS` (15 min, ruta `/`) y `SIGA_REFRESH` (7 días, ruta `/api/v1/auth`). |
| Renovación | `POST /api/v1/auth/refresh-token` con rotación. El token de renovación se consume de forma atómica; reutilizar uno viejo revoca toda la familia de sesión. |
| Tokens en base | Se guardan solo con hash en la colección `token`. Un índice TTL (`expiraEn`) borra los vencidos un día después. |
| Sesión única | Login y renovación revocan los demás tokens del usuario. |
| CSRF | Cookie `XSRF-TOKEN` + cabecera `X-XSRF-TOKEN` en toda petición que modifica. El token se obtiene en `GET /api/v1/auth/csrf`. |
| CORS | Lista exacta de orígenes en `APP_CORS_ORIGINS`. Aplica también a peticiones del mismo dominio, porque el navegador manda `Origin` en los `POST`. |
| Autorización | Cada permiso es una *authority* (`VENTAS_CREAR`, `CAJAS_APERTURA`, ...): permisos del rol + permisos adicionales del usuario. 80 permisos, 147 `@PreAuthorize`. |
| Contraseñas | BCrypt. |
| Límite de intentos | `LoginRateLimiter`: 5 fallos en 15 min por defecto. Es en memoria: no se comparte entre instancias. |
| Cabeceras | HSTS, `X-Frame-Options: DENY`, `nosniff`, `Referrer-Policy`. |
| Rutas públicas | `/api/v1/auth/login`, `register`, `refresh-token`, `logout` y `csrf`; `/api/v1/catalogo/**` y `/uploads/**`. Todo lo demás exige sesión. `register` solo funciona con el permiso `PERSONAS_CREAR`, salvo mientras no exista ningún usuario. |

## Transversal

| Tema | Comportamiento |
|---|---|
| Errores | `GlobalExceptionHandler`: `NotFound` → 404, `InvalidEntry` y validación → 400, duplicado → 409, conflicto de concurrencia → 409, resto → 500. Cuerpo `{ "error": "..." }`. |
| Auditoría | Colección `auditoria`, escrita por los servicios en operaciones relevantes. |
| Archivos | Fotos de productos e INE en `app.upload.dir` (`./uploads/multimedia`), servidos en `/uploads/**`. Máximo 50 MB por archivo. |
| Tareas programadas | Revisión automática de lista negra (diaria, 03:00) y limpieza de reservas de carrito vencidas (cada 5 min). |
| Datos de arranque | `DataSeedRunner` (permisos, roles y, si no hay usuarios y se definen `SEED_ADMIN_*`, el administrador), `DataInitializer` (tipos de pago y cuentas financieras) y `DatosInicialesService` (sucursal y cajas). Son idempotentes. |

## Contratos compartidos

| Valor | Contrato |
|---|---|
| Identificadores en la API | Enteros (`idVenta`, `idCliente`, ...), nunca el ObjectId. |
| Fechas en JSON | ISO-8601 sin zona, en hora de `America/Mexico_City`. |
| Paginación | `page`, `size`, `sort=campo,ASC\|DESC`. Solo se puede ordenar por campos propios del documento. |
| Errores | `{ "error": "mensaje" }` con el código HTTP correspondiente. |

## Configuración

Variables de entorno (valores por defecto en `application.properties`):

| Variable | Por defecto | Descripción |
|---|---|---|
| `MONGODB_URI` | Mongo local `:27018` | URL de conexión, con el nombre de la base en la ruta. |
| `JWT_SECRET_KEY` | — **obligatoria** | Secreto de firma (base64 largo). Cambiarlo cierra las sesiones. |
| `APP_CORS_ORIGINS` | `https://db.smarttech.icu` | Orígenes permitidos, separados por coma, sin barra final. |
| `SECURE_COOKIES` | `true` | Debe ser `false` solo en desarrollo con `http`. |
| `COOKIE_SAME_SITE` | `Lax` | Política `SameSite` de las cookies. |
| `JWT_ACCESS_EXPIRATION` / `JWT_REFRESH_EXPIRATION` | 900000 / 604800000 ms | Vigencia de los tokens. |
| `LOGIN_MAX_ATTEMPTS` / `LOGIN_WINDOW_SECONDS` | 5 / 900 | Límite de intentos de login. |
| `SEED_ADMIN_USERNAME` / `SEED_ADMIN_PASSWORD` | vacío | Crean el primer administrador si la colección `persona` está vacía. |

`.env.example` lista las variables con ejemplos. Spring no lee archivos `.env`: se exportan en la terminal o se cargan con `EnvironmentFile` en systemd.

## Ejecución local

1. MongoDB como replica set. Local con Docker (puerto `27018`):
   ```bash
   docker compose -f docker-compose.mongo.yml up -d
   ```
   O una URL de Atlas en `MONGODB_URI`.
2. Variables mínimas y arranque:
   ```bash
   export JWT_SECRET_KEY="$(head -c 48 /dev/urandom | base64 -w0)"
   export SECURE_COOKIES=false
   export SEED_ADMIN_USERNAME=admin
   export SEED_ADMIN_PASSWORD='cambia-esto'
   ./mvnw spring-boot:run
   ```
3. La API queda en `http://localhost:8045`. El frontend detecta `localhost` y apunta ahí; para orígenes distintos, agrégalos a `APP_CORS_ORIGINS`.

Empaquetado: `./mvnw -DskipTests clean package` genera `target/siga-0.0.1-SNAPSHOT.jar`.

## Despliegue

El backend corre como servicio (systemd) con `EnvironmentFile`. nginx:

- `root` → carpeta `frontend/`.
- `location /api/` y `location /uploads/` → `proxy_pass http://127.0.0.1:8045`.
- `client_max_body_size 50M`.

## Restricciones operativas

- MongoDB **debe** ser un replica set: sin él fallan los `@Transactional`.
- Dos peticiones que modifiquen a la vez el mismo producto, caja, cliente o crédito: una responde `409` y debe reintentarse.
- Al arrancar contra una base vacía se ejecutan los seeds. Para importar datos existentes, hacerlo **antes** del primer arranque o vaciar lo sembrado, porque los ids enteros y los campos únicos chocarían.
- Los documentos de las colecciones con `@Version` importados desde fuera deben llevar `version: 0`; sin ese campo el primer `save` intenta insertar.
- `LoginRateLimiter` y la sesión única asumen **una sola instancia** del backend.
- Mientras la colección `persona` esté vacía, `POST /api/v1/auth/register` acepta crear el primer usuario sin autenticarse. Define `SEED_ADMIN_*` antes del primer arranque para que el administrador exista desde el inicio.

## Arquitectura anterior (obsoleta)

MySQL, JPA/Hibernate y Envers ya no forman parte del sistema. Los scripts `migracion_*.sql` quedan solo como referencia histórica del esquema relacional.
