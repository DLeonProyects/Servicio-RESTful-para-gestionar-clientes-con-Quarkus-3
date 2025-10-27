# 📘 API de pruebabackend

Servicio RESTful en Quarkus 3.x para gestionar clientes con persistencia en PostgreSQL, validación de datos y enriquecimiento del campo "gentilicio" usando la API pública de RestCountries.

- Runtime: Quarkus 3.x (REST, Jackson, Panache)
- Java: 21+ (probado en 25)
- DB: PostgreSQL
- Externo: https://restcountries.com/

## 🚀 Cómo ejecutar

- Dev mode (hot reload):

```bash
./mvnw quarkus:dev
```

- Configuración DB en `src/main/resources/application.properties`:

```properties
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=TU_USUARIO
quarkus.datasource.password=TU_PASSWORD
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/pruebabackend

quarkus.hibernate-orm.database.generation=update
quarkus.hibernate-orm.log.sql=true

# REST Countries
quarkus.rest-client."restcountries".url=https://restcountries.com
quarkus.rest-client."restcountries".connect-timeout=5000
quarkus.rest-client."restcountries".read-timeout=5000
```

## 🧠 Modelo de datos (resumen)

- ID: UUID (generado por la BD)
- Campos requeridos: primerNombre, primerApellido, correo, direccion, telefono, codigoPais
- Campos opcionales: segundoNombre, segundoApellido
- Gentilicio: se obtiene de RestCountries a partir de `codigoPais` (ISO 3166 alpha-2 o alpha-3)

## 🔗 Endpoints

Base URL: `/api/clients`

### 1) Crear cliente
- Método: POST
- URL: `/api/clients`
- Headers: `Content-Type: application/json`
- Body (ejemplo):

```json
{
  "primerNombre": "Daniel",
  "segundoNombre": "Alejandro",
  "primerApellido": "Ortega",
  "segundoApellido": "Del León",
  "correo": "daniel.ortega@test.com",
  "direccion": "Calle 123 #45-67",
  "telefono": "555-1234",
  "codigoPais": "DO"
}
```

- Respuesta: 201 Created
- Ejemplo de respuesta:

```json
{
  "id": "3b9e1807-8702-4693-8fd3-88e3a4d9a9d4",
  "primerNombre": "Daniel",
  "segundoNombre": "Alejandro",
  "primerApellido": "Ortega",
  "segundoApellido": "Del León",
  "correo": "daniel.ortega@test.com",
  "direccion": "Calle 123 #45-67",
  "telefono": "555-1234",
  "codigoPais": "DO",
  "gentilicio": "Dominican"  
}
```

- cURL de ejemplo:

```bash
curl -i \
  -H "Content-Type: application/json" \
  -d '{
    "primerNombre":"Daniel",
    "segundoNombre":"Alejandro",
    "primerApellido":"Ortega",
    "segundoApellido":"Del León",
    "correo":"daniel.ortega@test.com",
    "direccion":"Calle 123 #45-67",
    "telefono":"555-1234",
    "codigoPais":"DO"
  }' \
  http://localhost:8080/api/clients
```

Notas:
- Si el correo ya existe, devuelve 409 Conflict.
- Si faltan campos requeridos o el email es inválido, devuelve 400 Bad Request.

---

### 2) Listar clientes
- Método: GET
- URL: `/api/clients`
- Respuesta: 200 OK (o 204 si no hay datos)

cURL:
```bash
curl -i http://localhost:8080/api/clients
```

---

### 3) Listar por país
- Método: GET
- URL: `/api/clients?country=DO`
- Respuesta: 200 OK (o 204 si no hay datos)

cURL:
```bash
curl -i "http://localhost:8080/api/clients?country=DO"
```

---

### 4) Obtener por ID
- Método: GET
- URL: `/api/clients/{id}`
- Respuesta: 200 OK o 404 Not Found

cURL:
```bash
curl -i http://localhost:8080/api/clients/3b9e1807-8702-4693-8fd3-88e3a4d9a9d4
```

---

### 5) Actualizar datos permitidos
- Método: PUT
- URL: `/api/clients/{id}`
- Sólo permite actualizar: `correo`, `direccion`, `telefono`, `codigoPais`
- Body:

```json
{
  "correo": "nuevo.correo@test.com",
  "direccion": "Nueva dirección 456",
  "telefono": "555-9876",
  "codigoPais": "COL"
}
```

- Respuesta: 200 OK (o 404 si no existe). Si cambia `codigoPais`, se recalcula el `gentilicio`.

cURL:
```bash
curl -i -X PUT \
  -H "Content-Type: application/json" \
  -d '{
    "correo": "nuevo.correo@test.com",
    "direccion": "Nueva dirección 456",
    "telefono": "555-9876",
    "codigoPais": "COL"
  }' \
  http://localhost:8080/api/clients/3b9e1807-8702-4693-8fd3-88e3a4d9a9d4
```

---

### 6) Eliminar cliente
- Método: DELETE
- URL: `/api/clients/{id}`
- Respuesta: 204 No Content (o 404 Not Found)

cURL:
```bash
curl -i -X DELETE http://localhost:8080/api/clients/3b9e1807-8702-4693-8fd3-88e3a4d9a9d4
```

## ✅ Validaciones
- `@NotBlank` en campos requeridos
- `@Email` en `correo`
- `direccion` máximo 255 caracteres
- `telefono` máximo 30 caracteres
- `codigoPais` con longitud 2 o 3 (ISO 3166 alpha-2 o alpha-3)
- `correo` único (constraint de BD + verificación de servicio)

Notas sobre mensajes:
- Mensajes de validación en español y concisos (muestran solo el nombre del campo). Ejemplos: "correo: debe ser un email válido", "direccion: no debe estar en blanco".

## ❌ Errores estandarizados
Las respuestas de error usan el esquema:

```json
{
  "message": "Detalle del error",
  "path": "ruta/endpoint",
  "status": 400,
  "timestamp": "2025-10-26T15:00:00-04:00"
}
```

- 400 Bad Request: validaciones Jakarta Bean Validation
- 404 Not Found: entidad no encontrada
- 409 Conflict: registros duplicados (correo existente)

## 🧪 Pruebas rápidas
- Crear y luego intentar crear con el mismo correo (debe dar 409):

```bash
# Crear
curl -i -H "Content-Type: application/json" -d '{
  "primerNombre":"Daniel",
  "primerApellido":"Ortega",
  "correo":"dup@test.com",
  "direccion":"Calle X",
  "telefono":"555-0000",
  "codigoPais":"CO"
}' http://localhost:8080/api/clients

# Duplicado
curl -i -H "Content-Type: application/json" -d '{
  "primerNombre":"Daniel",
  "primerApellido":"Ortega",
  "correo":"dup@test.com",
  "direccion":"Otra",
  "telefono":"555-1111",
  "codigoPais":"CO"
}' http://localhost:8080/api/clients
```

## 📁 Estructura relevante
- `controller/ClientResource.java` → Endpoints
- `service/ClientService.java` → Lógica de negocio y consumo de RestCountries
- `repository/ClientRepository.java` → Acceso a datos (Panache)
- `model/Client.java` → Entidad JPA (UUID id)
- `dto/*.java` → DTOs de entrada/salida
- `exception/*.java` → Mapeo de errores (400, 404, 409)

## 📌 Notas
- `codigoPais` se normaliza a mayúsculas.
- Al cambiar `codigoPais` en PUT, se recalcula el `gentilicio` (se usa `demonyms.eng.m` por defecto; si no está, primer valor disponible).
- Puedes usar `CO` o `COL`; la columna está definida con longitud 3.
