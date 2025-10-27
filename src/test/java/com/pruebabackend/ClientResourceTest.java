package com.pruebabackend;

import com.pruebabackend.repository.ClientRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class ClientResourceTest {

    @Inject
    ClientRepository repository;

    @BeforeEach
    @Transactional
    void cleanDb() {
        repository.deleteAll();
    }

    // 1 Caso: Listar clientes (sin o con resultados)
    @Test
    void list_should_return_200_or_204() {
        given()
                .when().get("/api/clients")
                .then()
                .statusCode(anyOf(is(200), is(204)));
    }

    // 2 Caso: Crear un nuevo cliente correctamente
    @Test
    void create_should_return_201_and_persist_client() {
        String json = """
            {
                "primerNombre": "Daniel",
                "primerApellido": "Ortega",
                "correo": "daniel.tester@example.com",
                "direccion": "Calle 123 #45-67",
                "telefono": "555-1234",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(json)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .body("correo", is("daniel.tester@example.com"));
    }

    // 3 Caso: Intentar crear otro cliente con el mismo correo (debe fallar)
    @Test
    void create_should_fail_when_email_exists() {
        String jsonCreate = """
            {
                "primerNombre": "Daniel",
                "primerApellido": "Ortega",
                "correo": "daniel.tester@example.com",
                "direccion": "Calle 1",
                "telefono": "555-0000",
                "codigoPais": "CO"
            }
            """;

        // Primero creamos
        given()
                .contentType("application/json")
                .body(jsonCreate)
                .when().post("/api/clients")
                .then()
                .statusCode(201);

        // Mismo correo debería fallar
        String jsonDuplicate = """
            {
                "primerNombre": "Daniel",
                "primerApellido": "Ortega",
                "correo": "daniel.tester@example.com",
                "direccion": "Otra calle 99",
                "telefono": "555-9999",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(jsonDuplicate)
                .when().post("/api/clients")
                .then()
                .statusCode(anyOf(is(400), is(409))); // 400: validation, 409: duplicate
    }

    // 4 Caso: Validación de campos (@Valid) - faltan requeridos
    @Test
    void create_should_return_400_when_missing_required_fields() {
        // Falta primerNombre y correo (ambos requeridos)
        String invalidJson = """
            {
                "primerApellido": "Ortega",
                "direccion": "Calle 123",
                "telefono": "555-1234",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(invalidJson)
                .when().post("/api/clients")
                .then()
                .statusCode(400)
                .body("message", allOf(
                        containsString("primerNombre: El campo primerNombre es obligatorio"),
                        containsString("correo: El campo correo es obligatorio")
                )); // ConstraintViolationException -> 400 con mensajes claros
    }

    // 4b Caso: Validación de email inválido con mensaje claro
    @Test
    void create_should_return_400_with_clear_email_message() {
        String invalidEmailJson = """
            {
                "primerNombre": "Daniel",
                "primerApellido": "Ortega",
                "correo": "no-es-email",
                "direccion": "Calle 123",
                "telefono": "555-1234",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(invalidEmailJson)
                .when().post("/api/clients")
                .then()
                .statusCode(400)
                .body("message", containsString("correo: El campo correo debe ser un correo válido"));
    }

    // 4c Caso: Validar máximos de direccion (255) y telefono (30)
    @Test
    void create_should_return_400_when_length_exceeds_limits() {
        String tooLongDireccion = "x".repeat(260);
        String tooLongTelefono = "9".repeat(35);

        String invalidJson = String.format("""
            {
                "primerNombre": "Dan",
                "primerApellido": "Ort",
                "correo": "len@test.com",
                "direccion": "%s",
                "telefono": "%s",
                "codigoPais": "CO"
            }
            """, tooLongDireccion, tooLongTelefono);

        given()
                .contentType("application/json")
                .body(invalidJson)
                .when().post("/api/clients")
                .then()
                .statusCode(400)
                .body("message", allOf(
                        containsString("direccion: El campo direccion no debe exceder 255 caracteres"),
                        containsString("telefono: El campo telefono no debe exceder 30 caracteres")
                ));
    }

    // 5 Caso: Actualizar cliente (PUT) modificando campos permitidos (correo, dirección, teléfono y país)
    @Test
    void update_should_modify_allowed_fields() {
        // Primero creamos un cliente base
        String createJson = """
            {
                "primerNombre": "Ana",
                "primerApellido": "García",
                "correo": "ana.update@example.com",
                "direccion": "Calle A",
                "telefono": "555-1000",
                "codigoPais": "CO"
            }
            """;

        String id = given()
                .contentType("application/json")
                .body(createJson)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        // Ahora actualizamos algunos campos permitidos
        String updateJson = """
            {
                "correo": "ana.update2@example.com",
                "direccion": "Calle B",
                "telefono": "555-2000",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(updateJson)
                .when().put("/api/clients/" + id)
                .then()
                .statusCode(200)
                .body("correo", is("ana.update2@example.com"))
                .body("direccion", is("Calle B"))
                .body("telefono", is("555-2000"))
                .body("codigoPais", is("CO"));
    }

    // 5b Caso: PUT con email inválido debe dar mensaje claro
    @Test
    void update_should_return_400_with_clear_email_message() {
        String createJson = """
            {
                "primerNombre": "Ana",
                "primerApellido": "García",
                "correo": "ana.valid@example.com",
                "direccion": "Calle A",
                "telefono": "555-1000",
                "codigoPais": "CO"
            }
            """;

        String id = given()
                .contentType("application/json")
                .body(createJson)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        String invalidPut = """
            {
                "correo": "no-email",
                "direccion": "Calle B",
                "telefono": "555-2000",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(invalidPut)
                .when().put("/api/clients/" + id)
                .then()
                .statusCode(400)
                .body("message", containsString("correo: El campo correo debe ser un correo válido"));
    }

    // 5c Caso: PUT con dirección/teléfono excedidos
    @Test
    void update_should_return_400_when_length_exceeds_limits() {
        String createJson = """
            {
                "primerNombre": "Ana",
                "primerApellido": "García",
                "correo": "ana.len@example.com",
                "direccion": "Calle A",
                "telefono": "555-1000",
                "codigoPais": "CO"
            }
            """;

        String id = given()
                .contentType("application/json")
                .body(createJson)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        String tooLongDireccion = "x".repeat(260);
        String tooLongTelefono = "9".repeat(35);

        String invalidPut = String.format("""
            {
                "correo": "ana.len@example.com",
                "direccion": "%s",
                "telefono": "%s",
                "codigoPais": "CO"
            }
            """, tooLongDireccion, tooLongTelefono);

        given()
                .contentType("application/json")
                .body(invalidPut)
                .when().put("/api/clients/" + id)
                .then()
                .statusCode(400)
                .body("message", allOf(
                        containsString("direccion: El campo direccion no debe exceder 255 caracteres"),
                        containsString("telefono: El campo telefono no debe exceder 30 caracteres")
                ));
    }

    // 6 Caso: Eliminar cliente (DELETE)
    @Test
    void delete_should_remove_client() {
        // Crear un cliente que vamos a eliminar
        String createJson = """
            {
                "primerNombre": "Luis",
                "primerApellido": "Ruiz",
                "correo": "luis.delete@example.com",
                "direccion": "Calle X",
                "telefono": "555-3000",
                "codigoPais": "CO"
            }
            """;

        String id = given()
                .contentType("application/json")
                .body(createJson)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        // Eliminar
        given()
                .when().delete("/api/clients/" + id)
                .then()
                .statusCode(204);

        // Verificar que ya no existe
        given()
                .when().get("/api/clients/" + id)
                .then()
                .statusCode(404);
    }

    // 7 Caso: Actualizar con correo duplicado debe devolver 409 y mensaje claro
    @Test
    void update_should_return_409_when_email_already_exists() {
        // Crear cliente A
        String createA = """
            {
                "primerNombre": "A",
                "primerApellido": "Uno",
                "correo": "a.dup@test.com",
                "direccion": "Dir A",
                "telefono": "555-0001",
                "codigoPais": "CO"
            }
            """;

    given()
        .contentType("application/json")
        .body(createA)
        .when().post("/api/clients")
        .then()
        .statusCode(201);

        // Crear cliente B
        String createB = """
            {
                "primerNombre": "B",
                "primerApellido": "Dos",
                "correo": "b.dup@test.com",
                "direccion": "Dir B",
                "telefono": "555-0002",
                "codigoPais": "CO"
            }
            """;

        String idB = given()
                .contentType("application/json")
                .body(createB)
                .when().post("/api/clients")
                .then()
                .statusCode(201)
                .extract().jsonPath().getString("id");

        // Intentar actualizar B para usar el correo de A
        String updateB = """
            {
                "correo": "a.dup@test.com",
                "direccion": "Dir B2",
                "telefono": "555-0003",
                "codigoPais": "CO"
            }
            """;

        given()
                .contentType("application/json")
                .body(updateB)
                .when().put("/api/clients/" + idB)
                .then()
                .statusCode(409)
                .body("message", containsString("Ya este correo existe"));
    }
}