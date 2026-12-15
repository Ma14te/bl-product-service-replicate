# bl-product-service-replicate

Servicio de negocio réplica del catálogo de productos. Implementa el mismo contrato CRUD que el servicio principal sobre su propia base de datos H2 persistente en archivo.

## Requisitos
- Java 17+
- Gradle (incluido vía `./gradlew`)

## Ejecución

### Ejecución normal (puerto 8082)
```bash
./gradlew bootRun
```

### Ejecución con retardo simulado (3000 ms)
```bash
./gradlew bootRun --args='--app.delay-ms=3000'
```

## Consola H2
- **URL:** `http://localhost:8082/h2-console`
- **JDBC URL:** `jdbc:h2:file:./data/products-replicate`
- **User Name:** `sa`
- **Password:** *(dejar vacío)*

## Endpoints
- `POST /products` -> `201` (creado), `200` (idempotente), `409` (conflicto), `400` (inválido)
- `GET /products` -> `200`
- `GET /products/{id}` -> `200`, `404`
- `PUT /products/{id}` -> `200`, `400`, `404`
- `DELETE /products/{id}` -> `204`, `404`
