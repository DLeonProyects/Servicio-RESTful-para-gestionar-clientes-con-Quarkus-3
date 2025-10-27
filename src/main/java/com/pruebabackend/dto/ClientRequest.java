package com.pruebabackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear clientes.
 * Incluye validaciones mínimas para asegurar datos requeridos y correo válido.
 */
public class ClientRequest {

    @NotBlank(message = "El campo primerNombre es obligatorio")
    public String primerNombre;

    public String segundoNombre;

    @NotBlank(message = "El campo primerApellido es obligatorio")
    public String primerApellido;

    public String segundoApellido;

    @Email(message = "El campo correo debe ser un correo válido")
    @NotBlank(message = "El campo correo es obligatorio")
    public String correo;

    @NotBlank(message = "El campo direccion es obligatorio")
    @Size(max = 255, message = "El campo direccion no debe exceder 255 caracteres")
    public String direccion;

    @NotBlank(message = "El campo telefono es obligatorio")
    @Size(max = 30, message = "El campo telefono no debe exceder 30 caracteres")
    public String telefono;

    @NotBlank(message = "El campo codigoPais es obligatorio")
    @Size(min = 2, max = 3, message = "El campo codigoPais debe tener 2 o 3 caracteres")
    public String codigoPais; // ISO 3166 alpha-2 o alpha-3
}
