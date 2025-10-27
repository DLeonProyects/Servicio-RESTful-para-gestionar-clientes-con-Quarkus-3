package com.pruebabackend.external;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.ext.ResponseExceptionMapper;

/**
 * Maps non-success HTTP responses from RestCountries to WebApplicationException
 * so the application can respond with a meaningful 5xx (Bad Gateway / Gateway Timeout).
 *
 * Notes:
 * - 5xx from upstream -> 502 Bad Gateway
 * - 408 from upstream -> 504 Gateway Timeout
 * - Other statuses are ignored (return null) to let the client handle normally
 */
public class RestCountriesResponseExceptionMapper implements ResponseExceptionMapper<WebApplicationException> {

    @Override
    public WebApplicationException toThrowable(Response response) {
        if (response == null) return null;
        int status = response.getStatus();
        if (status >= 500) {
            return new WebApplicationException("RestCountries upstream error (" + status + ")",
                    Response.Status.BAD_GATEWAY);
        }
        if (status == 408) {
            return new WebApplicationException("RestCountries upstream timeout (408)",
                    Response.Status.GATEWAY_TIMEOUT);
        }
        return null; // do not map other statuses
    }
}
