package com.pruebabackend.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.List;

/**
 * Mapea errores de Bean Validation (jakarta.validation) a 400 Bad Request,
 * concatenando los mensajes de violación para facilitar el diagnóstico.
 */
@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
    List<String> msgs = exception.getConstraintViolations().stream()
        .map(this::format)
        .toList();
        ApiError error = new ApiError(String.join("; ", msgs), uriInfo != null ? uriInfo.getPath() : null, Response.Status.BAD_REQUEST.getStatusCode());
        return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
    }

    private String format(ConstraintViolation<?> v) {
        String leaf = extractLeafProperty(v.getPropertyPath());
        return (leaf != null ? leaf : v.getPropertyPath().toString()) + ": " + v.getMessage();
    }

    private String extractLeafProperty(Path path) {
        String last = null;
        for (Path.Node n : path) {
            if (n.getName() != null) {
                last = n.getName();
            }
        }
        return last;
    }
}
