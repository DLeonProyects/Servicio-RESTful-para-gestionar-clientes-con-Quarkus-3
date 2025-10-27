package com.pruebabackend.exception;

import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

/**
 * Maps transport-level errors from the REST client to 502/504 responses.
 * This covers timeouts or connectivity failures where there is no upstream HTTP response.
 */
@Provider
public class RestClientExceptionMapper implements ExceptionMapper<ProcessingException> {

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ProcessingException exception) {
        int status = mapStatus(exception);
        ApiError error = new ApiError(messageFor(status, exception),
                uriInfo != null ? uriInfo.getPath() : null,
                status);
        return Response.status(status).entity(error).build();
    }

    private int mapStatus(Exception ex) {
        Throwable cause = rootCause(ex);
        if (cause instanceof SocketTimeoutException) {
            return Response.Status.GATEWAY_TIMEOUT.getStatusCode(); // 504
        }
        if (cause instanceof UnknownHostException || cause instanceof ConnectException) {
            return Response.Status.BAD_GATEWAY.getStatusCode(); // 502
        }
        // default to 502 for other transport failures
        return Response.Status.BAD_GATEWAY.getStatusCode();
    }

    private Throwable rootCause(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null && cur.getCause() != cur) {
            cur = cur.getCause();
        }
        return cur;
    }

    private String messageFor(int status, Exception ex) {
        if (status == Response.Status.GATEWAY_TIMEOUT.getStatusCode()) {
            return "Timeout al contactar RestCountries";
        }
        return "Error al contactar RestCountries: " + ex.getMessage();
    }
}
