package com.pruebabackend.repository;

import com.pruebabackend.model.Client;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.UUID;

/**
 * Repositorio de acceso a datos para la entidad Client usando Panache.
 *
 * Decisiones:
 * - Se expone un helper para buscar por país (filtro simple por columna normalizada).
 * - Se incluyen helpers para validar unicidad de "correo" previo a persistir/actualizar
 *   (además del constraint único en BD) para devolver 409 de forma amigable.
 */
@ApplicationScoped
public class ClientRepository implements PanacheRepositoryBase<Client, UUID> {

    /** Lista clientes por código de país exacto (ISO alpha-2/3 en mayúsculas). */
    public List<Client> findByCountry(String codigoPais) {
        return list("codigoPais", codigoPais);
    }

    /** Verifica si ya existe un cliente con el correo dado. */
    public boolean existsByCorreo(String correo) {
        return count("correo", correo) > 0;
    }

    /**
     * Verifica si el correo pertenece a otro registro distinto del proporcionado
     * (útil para validar en PUT sin false positives sobre el mismo registro).
     */
    public boolean existsByCorreoExcludingId(String correo, java.util.UUID excludeId) {
        return count("correo = ?1 and id <> ?2", correo, excludeId) > 0;
    }
}
