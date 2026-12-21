package service;

import domain.Address;
import domain.Agency;
import domain.http.HttpAgency;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import repository.AgencyRepository;
import service.http.RegistrationStatusHttpService;

@QuarkusTest
public class AgencyServiceTest {

    @InjectMock
    private AgencyRepository agencyRepository;

    @InjectMock
    @RestClient
    private RegistrationStatusHttpService registrationStatusHttpService;

    @Inject
    AgencyService agencyService;

    @Test
    public void mustNotRegisterWhenClientReturnsNull(){
        Agency agency = createdAgency();
        Mockito.when(registrationStatusHttpService.searchByCnpj("123")).thenReturn(null);

        Assertions.assertThrows(IllegalStateException.class, () -> agencyService.created(agency));

        Mockito.verify(agencyRepository, Mockito.never()).persist(agency);
    }

    @Test
    public void shouldRegisterWhenClientReturnsActiveRegistrationStatus(){
        Agency agency = createdAgency();
        Mockito.when(registrationStatusHttpService.searchByCnpj("123")).thenReturn(createdHttpAgency());

        agencyService.created(agency);

        Mockito.verify(agencyRepository).persist(agency);
    }

    private Agency createdAgency(){
        Address address = new Address(1, "", "", 1);
        return new Agency(1, "", "", "123", address);
    }

    private HttpAgency createdHttpAgency(){
        return new HttpAgency("", "", "123", "ACTIVE");
    }
}
