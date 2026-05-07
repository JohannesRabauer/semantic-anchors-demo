package dev.rabauer.service;

import dev.rabauer.domain.Station;
import dev.rabauer.infrastructure.StationRepository;
import dev.rabauer.rest.dto.StationCreateRequest;
import dev.rabauer.rest.dto.StationDTO;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StationServiceTest {

    @Mock
    StationRepository repository;

    @InjectMocks
    StationService service;

    // --- UC-01 / SYS-01: create ---

    @Test
    void uc01_createStation_persistsAndReturnsDTO() {
        when(repository.findByNameIgnoreCase("Hamburg Hbf")).thenReturn(Optional.empty());
        doAnswer(inv -> {
            Station s = inv.getArgument(0);
            // simulate Hibernate setting ID on persist
            setId(s, 1L);
            return null;
        }).when(repository).persist(any(Station.class));

        StationDTO result = service.create(new StationCreateRequest("Hamburg Hbf"));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Hamburg Hbf");
        verify(repository).persist(any(Station.class));
    }

    @Test
    void uc01_createStation_trimsWhitespace() {
        when(repository.findByNameIgnoreCase("Hamburg Hbf")).thenReturn(Optional.empty());
        doAnswer(inv -> { setId(inv.getArgument(0), 1L); return null; })
                .when(repository).persist(any(Station.class));

        StationDTO result = service.create(new StationCreateRequest("  Hamburg Hbf  "));

        assertThat(result.name()).isEqualTo("Hamburg Hbf");
    }

    @Test
    void brS01_duplicateName_throws409() {
        when(repository.findByNameIgnoreCase("Hamburg Hbf"))
                .thenReturn(Optional.of(new Station()));

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.create(new StationCreateRequest("Hamburg Hbf")));

        assertThat(ex.getResponse().getStatus()).isEqualTo(409);
        verify(repository, never()).persist(any(Station.class));
    }

    // --- SYS-02: list ---

    @Test
    void sys02_listAll_returnsDTOsInIdOrder() {
        Station s1 = stationWithId(1L, "Bremen Hbf");
        Station s2 = stationWithId(2L, "Hamburg Hbf");
        when(repository.listAll(any())).thenReturn(List.of(s1, s2));

        List<StationDTO> result = service.listAll();

        assertThat(result).extracting(StationDTO::id).containsExactly(1L, 2L);
        assertThat(result).extracting(StationDTO::name).containsExactly("Bremen Hbf", "Hamburg Hbf");
    }

    @Test
    void sys02_listAll_empty_returnsEmptyList() {
        when(repository.listAll(any())).thenReturn(List.of());

        assertThat(service.listAll()).isEmpty();
    }

    // --- SYS-03: findById ---

    @Test
    void sys03_findById_knownId_returnsDTO() {
        when(repository.findByIdOptional(1L))
                .thenReturn(Optional.of(stationWithId(1L, "Hamburg Hbf")));

        StationDTO result = service.findById(1L);

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.name()).isEqualTo("Hamburg Hbf");
    }

    @Test
    void sys03_findById_unknownId_throws404() {
        when(repository.findByIdOptional(9999L)).thenReturn(Optional.empty());

        WebApplicationException ex = assertThrows(WebApplicationException.class,
                () -> service.findById(9999L));

        assertThat(ex.getResponse().getStatus()).isEqualTo(404);
    }

    // helpers

    private Station stationWithId(Long id, String name) {
        Station s = new Station();
        setId(s, id);
        s.setName(name);
        return s;
    }

    private void setId(Station s, Long id) {
        try {
            var field = Station.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(s, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
