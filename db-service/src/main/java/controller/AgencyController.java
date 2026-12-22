package controller;

import domain.Agency;
import io.smallrye.common.annotation.NonBlocking;
import io.smallrye.faulttolerance.api.RateLimit;
import io.smallrye.mutiny.Uni;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.UriInfo;
import org.jboss.resteasy.reactive.RestResponse;
import service.AgencyService;

@Path("/agencies")
public class AgencyController {

    private final AgencyService agencyService;

    AgencyController(AgencyService agencyService) {
        this.agencyService = agencyService;
    }

    @POST
    @Transactional
    @NonBlocking
    public Uni<RestResponse<Void>> created(Agency agency, @Context UriInfo uriInfo) {
        return this.agencyService.created(agency)
                .replaceWith(RestResponse
                        .created(uriInfo.getAbsolutePathBuilder().build()));
    }

    @GET
    @RateLimit(value = 5, window = 10)
    @Path("{id}")
    public Uni<RestResponse<Agency>> searchById(Long id) {
        return this.agencyService
                .searchById(id)
                .onItem()
                .transform(agency -> RestResponse.ok());
    }

    @DELETE
    @Transactional
    @Path("{id}")
    public Uni<RestResponse<Void>> delete(Long id) {
        return this.agencyService
                .delete(id)
                .replaceWith(RestResponse.ok());
    }

    @PUT
    @Transactional
    public Uni<RestResponse<Void>> change(Agency agency) {
        return this.agencyService
                .change(agency)
                .replaceWith(RestResponse.ok());
    }
}
