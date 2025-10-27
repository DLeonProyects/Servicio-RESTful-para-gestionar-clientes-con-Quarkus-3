package com.pruebabackend.dto;

import java.util.UUID;

/**
 * DTO de salida expuesto por la API; evita exponer la entidad JPA directamente.
 */
public class ClientResponse {
    public UUID id;
    public String primerNombre;
    public String segundoNombre;
    public String primerApellido;
    public String segundoApellido;
    public String correo;
    public String direccion;
    public String telefono;
    public String codigoPais;
    public String gentilicio;
}
