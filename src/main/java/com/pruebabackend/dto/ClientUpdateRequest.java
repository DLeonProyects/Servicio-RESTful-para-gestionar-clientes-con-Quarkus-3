package com.pruebabackend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para actualizar clientes vía PUT.
 * Sólo permite modificar correo, dirección, teléfono y país.
 */
public class ClientUpdateRequest {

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
    public String codigoPais; // al cambiar país, se actualizará gentilicio
}
