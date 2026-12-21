package service.http;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import domain.http.HttpAgency;

@Path("/registration-status")
@RegisterRestClient(configKey = "registration-api-status")
public interface RegistrationStatusHttpService {

    @GET
    @Path("{cnpj}")
    HttpAgency searchByCnpj(String cnpj);
}
