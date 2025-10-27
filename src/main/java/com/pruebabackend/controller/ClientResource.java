package com.pruebabackend.controller;

import com.pruebabackend.dto.ClientRequest;
import com.pruebabackend.dto.ClientResponse;
import com.pruebabackend.dto.ClientUpdateRequest;
import com.pruebabackend.service.ClientService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Recurso REST de Clientes.
 *
 * - @Valid activa Bean Validation sobre los DTOs de entrada.
 * - En POST se retorna 201 con Location; en DELETE 204 sin cuerpo.
 * - Los errores se mapean a ApiError (400/404/409), ver package exception.
 */
@Path("/api/clients")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ClientResource {

    @Inject
    ClientService service;

    @GET
    public List<ClientResponse> listAll(@QueryParam("country") String country) {
        if (country != null && !country.isBlank()) {
            return service.findByCountry(country);
        }
        return service.findAll();
    }

    @GET
    @Path("/{id}")
    public ClientResponse getById(@PathParam("id") UUID id) {
        return service.findById(id);
    }

    @POST
    public Response create(@Valid ClientRequest request) {
        ClientResponse created = service.create(request);
        URI location = UriBuilder.fromPath("/api/clients/{id}").build(created.id);
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public ClientResponse update(@PathParam("id") UUID id, @Valid ClientUpdateRequest request) {
        return service.update(id, request);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") UUID id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
