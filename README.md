# Gestión de productos e inventario

API REST para registrar productos, consultar existencias y actualizar precios. Al retirar un artículo, la API conserva su registro en PostgreSQL y lo excluye del listado de productos activos.

**Java 21 · Quarkus 4.0.2.1 · Hibernate ORM con Panache · PostgreSQL 18 · Docker Compose**

[Ejecutar las pruebas](#pruebas-y-cobertura) · [Iniciar la API](#desarrollo-local) · [Consultar los endpoints](#endpoints)

## Pruebas y cobertura

Para probar el proyecto desde Windows se necesita Git, un JDK 21 y Docker Desktop en ejecución. El repositorio incluye Maven Wrapper. Ejecuta los comandos en PowerShell.

```powershell
git clone https://github.com/Marita-Quispe-Rodriguez/gestion-productos-quarkus.git
Set-Location gestion-productos-quarkus
.\mvnw.cmd clean test
```

El perfil de pruebas inicia PostgreSQL en un contenedor temporal mediante Quarkus Dev Services y Testcontainers. Antes de cada prueba se comprueba que la conexión apunte a `productos_test`. La API de pruebas usa el puerto 8081. Puedes ejecutar las pruebas sin iniciar la base de desarrollo.

JUnit y REST Assured comprueban las operaciones HTTP, las validaciones y los errores. Una consulta SQL verifica que, después de eliminar un producto, la fila sigue en la tabla con `activo = false`.

Para abrir el informe de JaCoCo después de ejecutar las pruebas:

```powershell
Start-Process .\target\jacoco-report\index.html
```

| Métrica | Cobertura observada en la ejecución local |
| --- | ---: |
| Instrucciones | 208 de 208 (100 %) |
| Ramas | 8 de 8 (100 %) |
| Líneas | 56 de 56 (100 %) |
| Métodos | 23 de 23 (100 %) |
| Clases | 7 de 7 (100 %) |

La búsqueda por nombre ilustra la diferencia entre cubrir líneas y cubrir ramas. Omitir el parámetro activa la comprobación de valor nulo. Enviar solo espacios permite comprobar también la condición `nombre.isBlank()`. Ambos casos deben devolver HTTP 400.

## Desarrollo local

Desde la raíz del repositorio, crea un archivo `.env` si aún no existe. Para una instalación nueva, elige una contraseña local y reemplaza el valor de ejemplo. Conserva las credenciales originales si ya tienes un volumen inicializado.

```dotenv
POSTGRES_DB=productos_db
POSTGRES_USER=quarkus
POSTGRES_PASSWORD=reemplazar_por_una_clave_local
```

El archivo `.env` y los respaldos `*.dump` están excluidos del control de versiones. Comprueba la configuración de Compose e inicia PostgreSQL.

```powershell
docker compose config --quiet
docker compose up -d --wait postgres
docker compose ps
```

La conexión de desarrollo apunta a `127.0.0.1:5433/productos_db`. El perfil de desarrollo usa `validate`, que comprueba las tablas existentes.

**Si ya tienes la tabla de productos**, inicia la API con el comando habitual.

```powershell
.\mvnw.cmd quarkus:dev
```

**Solo para una base local nueva y vacía**, inicia una vez con la creación de esquema habilitada para ese proceso. Si ya tienes datos, omite este paso.

```powershell
.\mvnw.cmd quarkus:dev "-Dquarkus.hibernate-orm.schema-management.strategy=create"
```

Cuando la aplicación termine de iniciar, detenla con Ctrl+C y vuelve a ejecutar `.\mvnw.cmd quarkus:dev` para comprobar el esquema con la configuración habitual.

- [Swagger UI](http://localhost:8082/q/swagger-ui/) permite probar los endpoints.
- [OpenAPI](http://localhost:8082/q/openapi) expone la especificación de la API.
- [Dev UI](http://localhost:8082/q/dev/) muestra las herramientas de desarrollo.

Para finalizar la sesión, detén Quarkus con Ctrl+C y ejecuta `docker compose stop`. En Windows, detén también cualquier instancia de desarrollo antes de usar `clean` si Maven indica que el archivo JAR está ocupado.

## Endpoints

| Método | Ruta | Operación | Respuestas previstas |
| --- | --- | --- | --- |
| GET | `/productos` | Listar productos activos | 200 |
| GET | `/productos/{id}` | Consultar un producto activo | 200, 404 |
| GET | `/productos/buscar?nombre=Laptop` | Buscar por nombre | 200, 400 |
| POST | `/productos` | Registrar un producto | 201, 400 |
| PUT | `/productos/{id}` | Actualizar un producto | 200, 400, 404 |
| DELETE | `/productos/{id}` | Desactivar un producto | 204, 404 |

### Registrar y consultar un producto

En Swagger UI, abre `POST /productos` y envía este JSON. El nombre es obligatorio, el precio debe ser mayor que cero y el stock puede ser cero o positivo.

```json
{
  "nombre": "Laptop Lenovo",
  "descripcion": "Laptop Intel Core i7 con 16 GB de RAM",
  "precio": 2500.00,
  "stock": 15
}
```

La API responde con HTTP 201. Usa el identificador devuelto para consultar el producto en `GET /productos/{id}`. Si lo desactivas mediante `DELETE`, la API responde con HTTP 204 y una nueva consulta devuelve HTTP 404. Un identificador inexistente recibe el mismo tratamiento.

Ejemplo de respuesta para un ID inexistente:

```json
{
  "codigo": 404,
  "mensaje": "Producto con ID 999 no encontrado"
}
```

## Arquitectura

```mermaid
flowchart LR
    A[ProductoResource] --> B[ProductoService]
    B --> C[ProductoRepository]
    C --> D[(PostgreSQL)]
```

`ProductoResource` recibe las solicitudes HTTP y valida los datos de entrada mediante `ProductoDTO`. `ProductoService` aplica las reglas de negocio y gestiona las transacciones. `ProductoRepository` consulta la entidad `Producto` con Panache. Ante un producto inexistente o inactivo, `ProductoNoEncontradoMapper` convierte la excepción en una respuesta JSON con HTTP 404.

## Evidencias del proyecto

### Documentación interactiva con Swagger UI

La API dispone de seis endpoints para registrar, consultar,
buscar, actualizar y eliminar productos de forma lógica.

![Documentación de la API REST con Swagger UI](docs/images/swagger-ui.png)

### Cobertura de código con JaCoCo

Las pruebas automatizadas alcanzaron el 100 % de cobertura
de instrucciones, ramas, líneas, métodos y clases en la
ejecución local.

![Reporte de cobertura con JaCoCo](docs/images/jacoco-coverage.png)


## Autora

[Marita Quispe Rodriguez](https://github.com/Marita-Quispe-Rodriguez) · Egresada de Ingeniería de Sistemas, Universidad Tecnológica del Perú.
