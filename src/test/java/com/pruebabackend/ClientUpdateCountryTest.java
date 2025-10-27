package com.pruebabackend;

import com.pruebabackend.external.RestCountriesClient;
import com.pruebabackend.repository.ClientRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusMock;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.enterprise.util.AnnotationLiteral;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;

/**
 * Prueba de integración de la ruta PUT /api/clients/{id} que valida:
 * - Al cambiar el codigoPais, el servicio recalcula el gentilicio usando RestCountries.
 * - Se usa @InjectMock para controlar la respuesta del cliente externo sin llamadas reales.
 */
@QuarkusTest
class ClientUpdateCountryTest {

    @Inject
    ClientRepository repository;

    // Mock programático del cliente externo con calificador @RestClient
    RestCountriesClient restCountriesClient;

    /**
     * Limpia la base de datos antes de cada test para garantizar aislamiento y determinismo.
     */
    @BeforeEach
    @Transactional
    void cleanDbAndInstallMock() {
        repository.deleteAll();
        // Crear y registrar mock para el bean inyectado con @RestClient
        restCountriesClient = Mockito.mock(RestCountriesClient.class);
    QuarkusMock.installMockForType(
        restCountriesClient,
        RestCountriesClient.class,
        new AnnotationLiteral<RestClient>() {}
    );
    }

    @Test
    void put_should_update_country_and_recalculate_gentilicio() {
        // Arrange mocks para CO (creación inicial)
        RestCountriesClient.Country co = new RestCountriesClient.Country();
        co.demonyms = new HashMap<>();
        co.demonyms.put("eng", Map.of("m", "Colombian", "f", "Colombian"));
        Mockito.when(restCountriesClient.byAlpha("CO")).thenReturn(List.of(co));
        Mockito.when(restCountriesClient.byAlpha("COL")).thenReturn(List.of(co)); // por si se envía en alpha-3

        // Crear cliente inicial con CO
        String createJson = """
            {
              "primerNombre": "Juan",
              "primerApellido": "Pérez",
              "correo": "juan.update@test.com",
              "direccion": "Calle 1",
              "telefono": "555-0000",
              "codigoPais": "CO"
            }
            """;

        String id =
                given()
                        .contentType("application/json")
                        .body(createJson)
                        .when().post("/api/clients")
                        .then()
                        .statusCode(201)
                        .body("codigoPais", is("CO"))
                        .body("gentilicio", is("Colombian"))
                        .extract().jsonPath().getString("id");

        // Arrange mocks para DO (actualización)
        RestCountriesClient.Country dom = new RestCountriesClient.Country();
        dom.demonyms = new HashMap<>();
        dom.demonyms.put("eng", Map.of("m", "Dominican", "f", "Dominican"));
        Mockito.when(restCountriesClient.byAlpha("DO")).thenReturn(List.of(dom));
        Mockito.when(restCountriesClient.byAlpha("DOM")).thenReturn(List.of(dom));

        // Ejecutar PUT cambiando a DO; debe recalcular gentilicio
        String updateJson = """
            {
              "correo": "juan.update@test.com",
              "direccion": "Calle 2",
              "telefono": "555-1111",
              "codigoPais": "DO"
            }
            """;

        given()
                .contentType("application/json")
                .body(updateJson)
                .when().put("/api/clients/" + id)
                .then()
                .statusCode(200)
                .body("codigoPais", is("DO"))
                .body("gentilicio", is("Dominican"));
    }
}
