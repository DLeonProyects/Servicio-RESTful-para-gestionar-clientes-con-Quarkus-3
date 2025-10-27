package com.pruebabackend.exception;

import java.time.OffsetDateTime;

/**
 * Esquema estándar de error para respuestas JSON.
 * Incluye mensaje, path, código HTTP y timestamp.
 */
public class ApiError {
    public String message;
    public String path;
    public int status;
    public OffsetDateTime timestamp = OffsetDateTime.now();

    public ApiError() {}

    public ApiError(String message, String path, int status) {
        this.message = message;
        this.path = path;
        this.status = status;
    }
}
