package service.http;

import io.smallrye.mutiny.Uni;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import domain.http.HttpAgency;

@Path("/registration-status")
@RegisterRestClient(configKey = "registration-api-status")
public interface RegistrationStatusHttpService {

    @GET
    @Path("{cnpj}")
    Uni<HttpAgency> searchByCnpj(String cnpj);
}
