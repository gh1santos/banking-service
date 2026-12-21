package controller;

import domain.Agency;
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
    public RestResponse<Void> created(Agency agency, @Context UriInfo uriInfo) {
        this.agencyService.created(agency);
        return RestResponse.created(uriInfo.getAbsolutePath());
    }

    @GET
    @Path("{id}")
    public RestResponse<Agency> searchById(Long id) {
        Agency agency = this.agencyService.searchById(id);
        return RestResponse.ok();
    }

    @DELETE
    @Transactional
    @Path("{id}")
    public RestResponse<Void> delete(Long id) {
        this.agencyService.delete(id);
        return RestResponse.ok();
    }

    @PUT
    @Transactional
    public RestResponse<Void> change(Agency agency) {
        this.agencyService.change(agency);
        return RestResponse.ok();
    }
}
