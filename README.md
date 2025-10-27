## Pruebabackend (Quarkus 3)

Servicio RESTful para gestionar clientes con Quarkus 3, PostgreSQL, validación y enriquecimiento de datos desde RestCountries.

### Arquitectura y decisiones

- Controlador (`controller/ClientResource`): expone endpoints REST y aplica `@Valid` a los DTOs de entrada.
- Servicio (`service/ClientService`): reglas de negocio, normalización de código de país, cálculo de gentilicio.
- Repositorio (`repository/ClientRepository`): acceso a datos con Panache y helpers de unicidad de correo.
- Entidad (`model/Client`): ID `UUID`, restricciones de columnas y validaciones Jakarta.
- DTOs (`dto/*`): separación entrada/salida para no exponer la entidad.
- Externo (`external/RestCountriesClient`): cliente MicroProfile; se usa sólo para obtener el gentilicio.
- Errores (`exception/*`): mapeo consistente a JSON (`ApiError`) para 400/404/409 y fallos del cliente externo 502/504.

### Diagrama de arquitectura

![Diagrama de arquitectura](https://i.imgur.com/fvHHHoa.png)

Si el visor no renderiza la imagen, ábrela aquí: https://imgur.com/fvHHHoa

Decisiones clave:
- ID como `UUID` para evitar exposición de secuencias y facilitar distribuidos.
- Unicidad de `correo`: índice único en BD + pre-validación en servicio para devolver 409 con mensaje claro (“Ya este correo existe”).
- Gentilicio: consulta RestCountries (`demonyms.eng.m` por defecto). Si no hay dato o falla la llamada, se continúa sin romper el flujo (fallback conservador).

### Endpoints

Consulta el detalle con ejemplos en `API.md`.

- POST /api/clients → crea (201 + Location)
- GET /api/clients → lista (200) o 204 si vacío
- GET /api/clients?country=XX → filtro por país
- GET /api/clients/{id} → detalle (200/404)
- PUT /api/clients/{id} → actualiza (correo/dirección/teléfono/código país) y recalcula gentilicio si cambia
- DELETE /api/clients/{id} → elimina (204/404)

### Manejo de errores

- 400 Bad Request: violaciones de Bean Validation (mensajes concatenados)
- 404 Not Found: entidad no existe
- 409 Conflict: conflictos de negocio (p. ej., correo duplicado)
- 502/504: fallos al llamar a RestCountries (mappers disponibles). Por diseño, el servicio usa fallback y no los propaga, salvo que cambies esa estrategia.

### Configuración y ejecución

Todo lo necesario para configurar y ejecutar el proyecto está aquí. Evita commitear credenciales: el `application.properties` usa variables de entorno con valores por defecto seguros.

Variables relevantes en `src/main/resources/application.properties` (placeholders por defecto):

```properties
# Perfil DEV (tu PostgreSQL local)
%dev.quarkus.datasource.db-kind=postgresql
%dev.quarkus.datasource.username=${DB_USER:postgres}
%dev.quarkus.datasource.password=${DB_PASSWORD:}
%dev.quarkus.datasource.jdbc.url=${DB_JDBC_URL:jdbc:postgresql://localhost:5432/pruebabackend}
%dev.quarkus.hibernate-orm.database.generation=update
```

Cliente RestCountries:

```properties
quarkus.rest-client."restcountries".url=https://restcountries.com
quarkus.rest-client."restcountries".connect-timeout=5000
quarkus.rest-client."restcountries".read-timeout=5000
```

Perfiles y separación de bases

- %dev: tu base de desarrollo (no destruye, `update`).
- %test: pruebas automatizadas (por defecto `drop-and-create`). Para no tocar tu base de dev, usa otra base para tests o habilita DevServices.

Opción A: apuntar %test a otra base (recomendado si no usas Docker):

```properties
%test.quarkus.datasource.devservices.enabled=false
%test.quarkus.datasource.jdbc.url=${TEST_DB_JDBC_URL:jdbc:postgresql://localhost:5432/pruebabackend_test}
%test.quarkus.datasource.username=${TEST_DB_USER:postgres}
%test.quarkus.datasource.password=${TEST_DB_PASSWORD:}
%test.quarkus.hibernate-orm.database.generation=drop-and-create
```

Opción B: usar DevServices en %test (requiere Docker, no toca tu Postgres local):

```properties
%test.quarkus.datasource.devservices.enabled=true
# Elimina/ignora url/username/password en %test si activas DevServices
```

Tip: si no quieres que las pruebas corran automáticamente al iniciar `quarkus:dev` (continuous testing), desactívalo:

```properties
%dev.quarkus.test.continuous-testing=disabled
```

Ejecutar en dev (hot reload):

```bash
./mvnw quarkus:dev
```

### Instalación de PostgreSQL y ejecución por sistema operativo

macOS
- Instalar PostgreSQL con Homebrew:
	```bash
	brew install postgresql@16
	brew services start postgresql@16
	```
- Crear base de datos (opcional si no existe):
	```bash
	createdb pruebabackend
	createdb pruebabackend_test
	```
- Variables de entorno para dev (zsh/bash):
	```bash
	export DB_USER=postgres
	export DB_PASSWORD=
	export DB_JDBC_URL=jdbc:postgresql://localhost:5432/pruebabackend
	```
- Ejecutar la app:
	```bash
	./mvnw quarkus:dev
	```

Windows
- Instalar PostgreSQL:
	- Vía instalador oficial: https://www.postgresql.org/download/windows/
	- O con Chocolatey (administrador):
		```powershell
		choco install postgresql
		```
	- O con Winget:
		```powershell
		winget install PostgreSQL.PostgreSQL
		```
- Crear base de datos (abrir “SQL Shell (psql)” o usar `createdb` si está en PATH):
	```sql
	CREATE DATABASE pruebabackend;
	CREATE DATABASE pruebabackend_test;
	```
- Variables de entorno para dev (PowerShell):
	```powershell
	$env:DB_USER = "postgres"
	$env:DB_PASSWORD = ""
	$env:DB_JDBC_URL = "jdbc:postgresql://localhost:5432/pruebabackend"
	```
- Ejecutar la app:
	```powershell
	.\mvnw.cmd quarkus:dev
	```

Linux (opcional)
- Instalación: https://www.postgresql.org/download/
- Servicios: usa el gestor de tu distro (systemd, service, etc.).

Notas sobre tests
- El perfil `%test` usa `drop-and-create` para garantizar un esquema limpio en cada ejecución.
- Asegúrate de que `%test` apunte a una base distinta (p. ej., `pruebabackend_test`) o deshabilita el continuous testing en dev si no quieres que afecte tu base de desarrollo:
	```properties
	%dev.quarkus.test.continuous-testing=disabled
	```

### Pruebas

Guía completa en `src/test/java/com/pruebabackend/README.md`.

Ejecutar todo:

```bash
./mvnw test
```

Ejecutar pruebas específicas:

```bash
# Sólo ClientResourceTest
./mvnw test -Dtest=com.pruebabackend.ClientResourceTest

# Sólo ClientUpdateCountryTest
./mvnw test -Dtest=com.pruebabackend.ClientUpdateCountryTest
```

Cobertura de casos clave:
- Creación 201 y validaciones 400
- Duplicado de correo en POST/PUT → 409 con “Ya este correo existe”
- Recalcular gentilicio al cambiar `codigoPais` (mock de RestCountries en test)
- Eliminación 204 y 404 posterior

### Estructura relevante

- `controller/ClientResource.java` → Endpoints REST
- `service/ClientService.java` → Reglas de negocio + RestCountries
- `repository/ClientRepository.java` → Panache + helpers de unicidad
- `model/Client.java` → Entidad JPA (UUID)
- `dto/*.java` → DTOs entrada/salida
- `exception/*.java` → Mapeo uniforme de errores
- `API.md` → Documentación de endpoints con ejemplos

### Próximos pasos sugeridos

- Habilitar propagación opcional de 502/504 desde servicio (bandera de config).
- Agregar migraciones con Flyway.
- Pipeline CI (GitHub Actions) con Postgres de servicio o DevServices.

### Variables de entorno soportadas

- `DB_USER`, `DB_PASSWORD`, `DB_JDBC_URL` → perfil %dev
- `TEST_DB_USER`, `TEST_DB_PASSWORD`, `TEST_DB_JDBC_URL` → perfil %test

Si no defines estas variables, se usan los valores por defecto mostrados en `application.properties`.
