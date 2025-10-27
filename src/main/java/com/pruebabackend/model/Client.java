package com.pruebabackend.model;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.UUID;

@Entity
@Table(name = "clientes") // nombre de la tabla
public class Client extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    public UUID id;

    @NotBlank
    @Column(name = "primer_nombre", nullable = false)
    public String primerNombre;

    @Column(name = "segundo_nombre")
    public String segundoNombre;

    @NotBlank
    @Column(name = "primer_apellido", nullable = false)
    public String primerApellido;

    @Column(name = "segundo_apellido")
    public String segundoApellido;

    @Email
    @NotBlank
    @Column(name = "correo", nullable = false, unique = true)
    public String correo;

    @NotBlank
    @Column(name = "direccion", nullable = false)
    public String direccion;

    @NotBlank
    @Column(name = "telefono", nullable = false)
    public String telefono;

    @NotBlank
    @Column(name = "codigo_pais", length = 3, nullable = false)
    public String codigoPais; // ISO 3166

    @Column(name = "gentilicio")
    public String gentilicio; // obtenido desde API externa
}