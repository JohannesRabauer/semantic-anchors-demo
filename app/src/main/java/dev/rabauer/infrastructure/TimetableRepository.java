package dev.rabauer.infrastructure;

import dev.rabauer.domain.Timetable;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TimetableRepository implements PanacheRepository<Timetable> {}
