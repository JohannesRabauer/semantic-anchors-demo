package dev.rabauer.rest;

import dev.rabauer.rest.dto.StationCreateRequest;
import dev.rabauer.rest.dto.StationDTO;
import dev.rabauer.service.StationService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/stations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StationResource {

    @Inject
    StationService service;

    @POST
    public Response create(@Valid StationCreateRequest request) {
        return Response.status(201).entity(service.create(request)).build();
    }

    @GET
    public List<StationDTO> list() {
        return service.listAll();
    }

    @GET
    @Path("/{id}")
    public StationDTO get(@PathParam("id") Long id) {
        return service.findById(id);
    }
}
