# Pruebas de la API (Componente pruebabackend)

Este directorio contiene las pruebas automatizadas de la API de Clientes (Quarkus 3.x).
Incluyen pruebas de endpoints REST (con RestAssured), validaciones y comportamiento frente a cambios de país (mock del cliente RestCountries).

## Cómo ejecutarlas

- Ejecutar todas las pruebas

```bash
./mvnw test
```

- Ejecutar una clase en particular

```bash
# Sólo ClientResourceTest
./mvnw test -Dtest=com.pruebabackend.ClientResourceTest

# Sólo ClientUpdateCountryTest
./mvnw test -Dtest=com.pruebabackend.ClientUpdateCountryTest
```

- Ejecutar un método de prueba específico

```bash
./mvnw test -Dtest=com.pruebabackend.ClientResourceTest#create_should_return_201_and_persist_client
```

Notas sobre el entorno de pruebas
- Actualmente el perfil `%test` está configurado para usar tu PostgreSQL local (DevServices desactivado) y hace `drop-and-create` del esquema para garantizar pruebas limpias.
- El perfil `%dev` mantiene tu PostgreSQL local (sin destruir esquema, usa `update`).
- Opcional: si prefieres usar DevServices con Docker en `%test`, habilita `
  %test.quarkus.datasource.devservices.enabled=true` y elimina las propiedades `%test.quarkus.datasource.jdbc.url/username/password`.

## Qué prueba cada clase

- ClientResourceTest
  - GET /api/clients: lista clientes (200) o no contenido (204) si no hay registros.
  - POST /api/clients: crea un cliente válido (201) y devuelve el payload creado.
  - POST /api/clients (duplicado): mismo `correo` por segunda vez devuelve 400/409 (validación/duplicado).
  - POST /api/clients (inválido): JSON sin campos requeridos devuelve 400 (Bean Validation).
  - PUT /api/clients/{id}: actualiza campos permitidos (correo, dirección, teléfono y país) y devuelve 200.
  - DELETE /api/clients/{id}: elimina (204) y luego GET por id devuelve 404.

- ClientUpdateCountryTest
  - PUT /api/clients/{id} cambiando `codigoPais` recalcula el `gentilicio`.
  - Para evitar dependencias externas en tests, se mockea el cliente de RestCountries con `QuarkusMock.installMockForType` y el calificador `@RestClient`.

## Dependencias de prueba
- RestAssured: consumo de endpoints y aserciones HTTP/JSON.
- Mockito: creación de doubles (mocks/stubs) para el cliente externo.
- Quarkus JUnit 5: soporte de pruebas para el entorno Quarkus.

## Consejos para nuevas pruebas
- Evita redundancia con utilidades compartidas (ej: builders de JSON) si agregas más casos.
- Aísla el estado: limpia la BD en `@BeforeEach` (como en los tests actuales) para que sean determinísticos.
- Para validar reglas de negocio del servicio sin HTTP, crea pruebas unitarias en `service/` mockeando el repositorio y el cliente externo.
- Para probar validaciones de DTO, puedes usar el `Validator` de Bean Validation directamente.

## Troubleshooting
- Si una prueba falla por conexión a base de datos:
  - Verifica que Docker esté disponible (si confías en DevServices), o bien
  - Asegura que el datasource `%test` esté configurado correctamente para tu Postgres local.
- Si una prueba de país/gentilicio aparece inestable, confirma que el cliente externo está mockeado (no debe llamar a la red en tests).
