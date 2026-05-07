package dev.rabauer.service;

import dev.rabauer.domain.Station;
import dev.rabauer.infrastructure.StationRepository;
import dev.rabauer.rest.dto.StationCreateRequest;
import dev.rabauer.rest.dto.StationDTO;
import dev.rabauer.rest.error.ErrorResponse;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@ApplicationScoped
public class StationService {

    @Inject
    StationRepository repository;

    @Transactional
    public StationDTO create(StationCreateRequest request) {
        var trimmed = request.name().trim();
        repository.findByNameIgnoreCase(trimmed).ifPresent(existing -> {
            throw new WebApplicationException(Response.status(409)
                    .entity(new ErrorResponse("Station '" + trimmed + "' already exists"))
                    .build());
        });
        var station = new Station();
        station.setName(trimmed);
        repository.persist(station);
        return toDTO(station);
    }

    public List<StationDTO> listAll() {
        return repository.listAll(Sort.by("id").ascending())
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public StationDTO findById(Long id) {
        return repository.findByIdOptional(id)
                .map(this::toDTO)
                .orElseThrow(() -> new WebApplicationException(
                        Response.status(404)
                                .entity(new ErrorResponse("Station " + id + " not found"))
                                .build()));
    }

    private StationDTO toDTO(Station s) {
        return new StationDTO(s.getId(), s.getName());
    }
}
