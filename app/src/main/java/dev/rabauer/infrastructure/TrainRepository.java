package dev.rabauer.infrastructure;

import dev.rabauer.domain.Train;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TrainRepository implements PanacheRepository<Train> {}
