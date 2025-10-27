package com.pruebabackend.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.annotation.RegisterProvider;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

import java.util.List;
import java.util.Map;

/**
 * Cliente de MicroProfile Rest Client para consultar la API pública RestCountries.
 *
 * Notas:
 * - Se registra un provider para mapear respuestas de error a 502/504.
 * - Este cliente se usa sólo para enriquecer el campo "gentilicio".
 */
@RegisterRestClient(configKey = "restcountries")
@RegisterProvider(RestCountriesResponseExceptionMapper.class)
@Path("/v3.1")
public interface RestCountriesClient {

    @GET
    @Path("/alpha/{code}")
    List<Country> byAlpha(@PathParam("code") String code);

    /**
     * DTO mínimo para leer únicamente la sección "demonyms" del país.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    class Country {
        /** Mapa de gentilicios por idioma (p.ej.: eng -> { m, f }). */
        @JsonProperty("demonyms")
        public Map<String, Map<String, String>> demonyms;
    }
}
