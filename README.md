# GourmetCoBackend — Evaluación Parcial 3 (primer hito)

Backend de **Gourmet & Co.** basado en el ejemplo `BackendMongoSitioFull-main` del profesor:
Java 17+, Spring Boot 4.1.2, MongoDB, Spring Data MongoDB, Swagger UI y API REST versionada.

> **Estado:** primer hito implementado: CRUD del catálogo de productos. La integración React,
> autenticación JWT, roles, ventas y pruebas de integración son las siguientes etapas. No publicar
> esta API sin protección: **POST/PUT/DELETE todavía no tienen autenticación.**

## 1. Requisitos
- JDK 17 o superior (para comprobar: `java -version`).
- MongoDB Community + Compass (servidor activo en `localhost:27017`) o MongoDB Atlas.
- Internet la primera vez, para que Maven Wrapper descargue Maven y las dependencias.

## 2. Conectar MongoDB
Se usa `spring.mongodb.uri` (Spring Boot 4):

- Local sin credenciales: `mongodb://localhost:27017/gourmet_co` (configuración por defecto).
- MongoDB Atlas: establece `MONGODB_URI` **en la sesión de PowerShell**, por ejemplo:

```powershell
$env:MONGODB_URI = 'mongodb+srv://USUARIO:CLAVE@CLUSTER.mongodb.net/gourmet_co?retryWrites=true&w=majority'
```

Si la contraseña contiene caracteres especiales, codifícalos para una URI. Nunca entregues
tu URI real ni la subas a GitHub. Si usas Atlas, permite temporalmente solo tu IP en Network Access.

## 3. Ejecutar en Windows (PowerShell)

Entra en la carpeta que contiene `pom.xml` y ejecuta:

```powershell
.\mvnw.cmd spring-boot:run
```

Si ya tienes Maven instalado, también sirve `mvn spring-boot:run`.

Abrir Swagger: <http://localhost:8081/swagger-ui.html>

Abrir el catálogo en JSON: <http://localhost:8081/api/v1/productos>

La primera vez, si no hay documentos en `productos`, se cargarán los **12 productos originales**
desde `src/main/resources/data/productos.json`. Si la colección ya contiene productos, no se
sobrescriben. Para evitar que una colección vacía se repueble en el siguiente reinicio, usa:

```powershell
$env:SEED_PRODUCTS = 'false'
.\mvnw.cmd spring-boot:run
```

## 4. CRUD y estados esperados

| Método | Ruta | Función | HTTP esperado |
|---|---|---|---|
| GET | `/api/v1/productos` | Listar | 200 |
| GET | `/api/v1/productos/{id}` | Detalle | 200 / 404 |
| POST | `/api/v1/productos` | Crear | 201 / 400 / 409 |
| PUT | `/api/v1/productos/{id}` | Actualizar | 200 / 400 / 404 / 409 |
| DELETE | `/api/v1/productos/{id}` | Eliminar | 204 / 404 |

Un ejemplo para crear desde PowerShell:

```powershell
$producto = @{
  codigo='CAF999'; nombre='Cafe de prueba'; categoria='Café & Té';
  precio=3990; stock=10; imagen='https://example.com/cafe.jpg'
} | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:8081/api/v1/productos' -Method Post -ContentType 'application/json; charset=utf-8' -Body ([System.Text.Encoding]::UTF8.GetBytes($producto))
```

No incluyas `id` al crear: el backend lo genera en MongoDB. Se conserva el formato numérico
usado por el frontend React de la evaluación 2.

## 5. Estructura (misma idea del ejemplo del profesor)

- `model/Producto.java`: documento MongoDB con id, código, nombre, categoría, precio, stock e imagen.
- `repository/RepositorioProductos.java`: MongoRepository para guardar, buscar y eliminar.
- `service/ProductosService.java`: validaciones de duplicidad y lógica de negocio CRUD.
- `service/SecuenciaService.java`: IDs numéricos consecutivos mediante incremento atómico.
- `controller/ProductosController.java`: endpoints REST y Swagger.
- `controller/ManejadorErrores.java`: respuestas HTTP legibles para validaciones y conflictos.
- `config/InicializadorProductos.java`: precarga, índice de código único, secuencia.
- `data/productos.json`: catálogo inicial original del frontend React.
- `application.properties`: puerto y cadena de MongoDB.

## 6. Verificar en Compass
Conecta con `mongodb://localhost:27017`, abre base `gourmet_co`, colección `productos`.
Debes encontrar 12 documentos inicialmente. La colección `secuencias` conserva el contador.

## 7. Continuación hacia la rúbrica
1. Conectar React (`App.jsx` / `Admin.jsx`) con `fetch` y manejar errores de HTTP.
2. Crear usuarios, roles, autenticación Spring Security + JWT (contraseñas hasheadas).
3. Crear categorías, boletas y detalles de boleta (modelo Mongo documentado).
4. Pruebas de integración y documentación APIs/Swagger, ERS y manual de usuario.
5. Endurecer reglas de negocio en backend (stock, ventas y restricciones).

**Nota académica:** El Anexo 1 propone un modelo relacional. Al usar MongoDB se debe
justificar o confirmar con el profesor que el modelo documental cumple el caso.

## Comprobación pendiente
El proyecto ha pasado inspección de estructura, XML y JSON en el entorno de generación,
pero no se han ejecutado Maven ni una instancia MongoDB en este entorno. Ejecuta el proyecto
en tu equipo y comparte cualquier error de la terminal para corregirlo.
