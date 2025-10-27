package com.pruebabackend.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Mapea IllegalArgumentException a 409 Conflict.
 * Se usa, por ejemplo, para reportar correos duplicados con un mensaje claro.
 */
@Provider
public class IllegalArgumentExceptionMapper implements ExceptionMapper<IllegalArgumentException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(IllegalArgumentException exception) {
        ApiError error = new ApiError(exception.getMessage(), uriInfo != null ? uriInfo.getPath() : null, Response.Status.CONFLICT.getStatusCode());
        return Response.status(Response.Status.CONFLICT).entity(error).build();
    }
}
