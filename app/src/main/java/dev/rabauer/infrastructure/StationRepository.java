package dev.rabauer.infrastructure;

import dev.rabauer.domain.Station;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class StationRepository implements PanacheRepository<Station> {

    public Optional<Station> findByNameIgnoreCase(String name) {
        return find("LOWER(name) = LOWER(?1)", name).firstResultOptional();
    }
}
