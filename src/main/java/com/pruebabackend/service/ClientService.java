package com.pruebabackend.service;

import com.pruebabackend.dto.ClientRequest;
import com.pruebabackend.dto.ClientResponse;
import com.pruebabackend.dto.ClientUpdateRequest;
import com.pruebabackend.external.RestCountriesClient;
import com.pruebabackend.model.Client;
import com.pruebabackend.repository.ClientRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Capa de negocio para gestionar clientes.
 *
 * Decisiones de diseño:
 * - IDs como UUID para evitar colisiones y exposición de secuencias.
 * - Validación de unicidad de correo antes de persistir/actualizar para devolver 409
 *   con mensaje claro (además del índice único en BD como última línea de defensa).
 * - Enriquecimiento del campo "gentilicio" consultando RestCountries; en caso de error,
 *   no se propaga (fallback silencioso) para no romper el flujo del usuario.
 */
@ApplicationScoped
public class ClientService {

    @Inject
    ClientRepository repository;

    @Inject
    @RestClient
    RestCountriesClient restCountriesClient;

    /** Devuelve todos los clientes mapeados a DTO de respuesta. */
    public List<ClientResponse> findAll() {
        return repository.listAll().stream().map(this::toResponse).toList();
    }

    /** Filtra clientes por código de país normalizado. */
    public List<ClientResponse> findByCountry(String codigoPais) {
        return repository.findByCountry(codigoPais).stream().map(this::toResponse).toList();
    }

    /** Busca por id o lanza 404 si no existe. */
    public ClientResponse findById(UUID id) {
        Client entity = repository.findByIdOptional(id).orElseThrow(() -> new NotFoundException("Client not found"));
        return toResponse(entity);
    }

    @Transactional
    public ClientResponse create(ClientRequest req) {
        // correo unique handled by DB, but we can pre-check
        if (repository.existsByCorreo(req.correo)) {
            throw new IllegalArgumentException("Ya este correo existe");
        }

        Client entity = new Client();
        entity.primerNombre = req.primerNombre;
        entity.segundoNombre = req.segundoNombre;
        entity.primerApellido = req.primerApellido;
        entity.segundoApellido = req.segundoApellido;
        entity.correo = req.correo;
        entity.direccion = req.direccion;
        entity.telefono = req.telefono;
        entity.codigoPais = normalizeCode(req.codigoPais);
        entity.gentilicio = fetchGentilicio(entity.codigoPais).orElse(null);

        repository.persist(entity);

        return toResponse(entity);
    }

    @Transactional
    /**
     * Actualiza datos editables. Si cambia el país, recalcula gentilicio.
     * Prevalida correo duplicado para responder 409 en lugar de explotar al commit.
     */
    public ClientResponse update(UUID id, ClientUpdateRequest req) {
        Client entity = repository.findByIdOptional(id).orElseThrow(() -> new NotFoundException("Client not found"));

        // Validar duplicado de correo si cambia o incluso si es igual, pero ya lo tiene otro registro
        if (repository.existsByCorreoExcludingId(req.correo, id)) {
            throw new IllegalArgumentException("Ya este correo existe");
        }
        entity.correo = req.correo;
        entity.direccion = req.direccion;
        entity.telefono = req.telefono;
        String newCode = normalizeCode(req.codigoPais);
        // Siempre actualizamos el código y recalculamos el gentilicio para evitar estados inconsistentes
        entity.codigoPais = newCode;
    entity.gentilicio = fetchGentilicio(entity.codigoPais).orElse(entity.gentilicio);

        return toResponse(entity);
    }

    @Transactional
    public void delete(UUID id) {
        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            throw new NotFoundException("Client not found");
        }
    }

    /** Mapeo entidad -> DTO para no filtrar accidentalmente campos JPA. */
    private ClientResponse toResponse(Client c) {
        ClientResponse r = new ClientResponse();
        r.id = c.id;
        r.primerNombre = c.primerNombre;
        r.segundoNombre = c.segundoNombre;
        r.primerApellido = c.primerApellido;
        r.segundoApellido = c.segundoApellido;
        r.correo = c.correo;
        r.direccion = c.direccion;
        r.telefono = c.telefono;
        r.codigoPais = c.codigoPais;
        r.gentilicio = c.gentilicio;
        return r;
    }

    /**
     * Consulta RestCountries para obtener el gentilicio.
     * Estrategia: usar demonyms.eng.m por defecto; si no está, tomar el primer valor disponible.
     * En caso de excepción, retorna Optional.empty() (fallback, no rompe el flujo).
     */
    private Optional<String> fetchGentilicio(String codigoPais) {
        try {
            var countries = restCountriesClient.byAlpha(codigoPais);
            if (countries == null || countries.isEmpty()) return Optional.empty();
            var c = countries.get(0);
            if (c.demonyms == null || c.demonyms.isEmpty()) return Optional.empty();
            var eng = c.demonyms.get("eng");
            if (eng != null) {
                var m = eng.get("m");
                if (m != null && !m.isBlank()) return Optional.of(m);
            }
            // fallback: first available entry
            var firstLang = c.demonyms.values().stream().findFirst();
            if (firstLang.isPresent()) {
                var map = firstLang.get();
                if (map.containsKey("m")) return Optional.ofNullable(map.get("m"));
                if (map.containsKey("f")) return Optional.ofNullable(map.get("f"));
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    /** Normaliza el código de país a mayúsculas y sin espacios. */
    private String normalizeCode(String codigo) {
        return codigo == null ? null : codigo.trim().toUpperCase();
    }
}
