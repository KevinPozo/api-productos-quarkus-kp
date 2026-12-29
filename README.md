# API RESTful de Productos — Java 21 + Quarkus + PostgreSQL (AWS RDS)

API RESTful CRUD desarrollada con **Java 21** y **Quarkus 3.15 (LTS)** para gestionar la entidad `Producto`, diseñada para ejecutarse detrás de un **Application Load Balancer (ALB)** en múltiples instancias **Amazon EC2** conectadas a una única base de datos compartida **Amazon RDS PostgreSQL**.

## Entidad de negocio: `Producto`

| Atributo | Tipo | Restricción | Descripción |
|---|---|---|---|
| `id` | `Long` | `PK`, autogenerado | Identificador único del producto |
| `nombre` | `String` | Obligatorio, máx. 120 | Nombre comercial del producto |
| `categoria` | `String` | Obligatorio, máx. 80 | Categoría del producto |
| `precio` | `BigDecimal` | Obligatorio, `>= 0` | Precio unitario (`NUMERIC(12,2)`) |
| `stock` | `Integer` | Obligatorio, `>= 0` | Cantidad disponible en inventario |
| `descripcion` | `String` | Opcional, máx. 500 | Descripción detallada |
| `creadoEn` | `LocalDateTime` | Automático | Fecha/hora de creación |
| `actualizadoEn` | `LocalDateTime` | Automático | Fecha/hora de última modificación |

## Endpoints implementados

| Método | Ruta | Código HTTP | Operación |
|---|---|---|---|
| `POST` | `/productos` | `201 Created` | Crear un nuevo producto |
| `GET` | `/productos` | `200 OK` | Consultar todos los productos |
| `GET` | `/productos/{id}` | `200 OK` / `404 Not Found` | Consultar un producto por ID |
| `PUT` | `/productos/{id}` | `200 OK` / `404 Not Found` | Actualizar un producto existente |
| `DELETE` | `/productos/{id}` | `200 OK` / `404 Not Found` | Eliminar un producto por ID |
| `GET` | `/health` | `200 OK` / `503` | Health check para el Target Group del ALB (valida conexión a RDS) |

## Identificación de instancia EC2

Todas las respuestas JSON incluyen el bloque `instancia` con `hostname`, `ipPrivada` y `zonaDisponibilidad` de la instancia EC2 que atendió la solicitud, además de las cabeceras HTTP `X-EC2-Hostname`, `X-EC2-Private-IP` y `X-EC2-Availability-Zone`.

## Variables de entorno en producción

- `API_PORT`: Puerto HTTP de escucha (por defecto `8080`)
- `DB_JDBC_URL`: Cadena JDBC PostgreSQL (ej. `jdbc:postgresql://<rds-endpoint>:5432/productosdb?sslmode=require`)
- `DB_USERNAME`: Usuario de PostgreSQL
- `DB_PASSWORD`: Contraseña de PostgreSQL
- `EC2_HOSTNAME`, `EC2_PRIVATE_IP`, `EC2_AZ`: Metadatos obtenidos automáticamente desde IMDSv2 en el arranque

## Ejecución y pruebas locales

```bash
./mvnw test
./mvnw package -Dquarkus.package.jar.type=uber-jar
```
