package service;

import domain.Agency;
import domain.http.HttpAgency;
import domain.http.RegistrationStatus;
import io.micrometer.core.instrument.MeterRegistry;
import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import repository.AgencyRepository;
import service.http.RegistrationStatusHttpService;

@ApplicationScoped
public class AgencyService {

    @RestClient
    RegistrationStatusHttpService registrationStatusHttpService;

    private final AgencyRepository agencyRepository;

    private final MeterRegistry meterRegistry;

    AgencyService(AgencyRepository agencyRepository, MeterRegistry meterRegistry) {
        this.agencyRepository = agencyRepository;
        this.meterRegistry = meterRegistry;
    }

    public void created(Agency agency) {
        HttpAgency httpAgency =
                registrationStatusHttpService.searchByCnpj(agency.getCnpj());
        if(httpAgency != null &&
                httpAgency.getRegistrationStatus().equals(RegistrationStatus.ACTIVE)){
            Log.info("Agency with CNPJ " + agency.getCnpj() + " has been registered");
            meterRegistry.counter("agency-created-counter").increment();
            agencyRepository.persist(agency);
        }else {
            Log.info("Agency with CNPJ " + agency.getCnpj() + " was not registered");
            meterRegistry.counter("agency-not-created-counter").increment();
            throw new IllegalStateException("Agency already exists");
        }
    }

    public Agency searchById(Long id) {
        return agencyRepository.findById(id);
    }

    public void delete(Long id) {
        Log.info("Agency with CNPJ " + id + " it was deleted");
        agencyRepository.deleteById(id);
    }

    public void change(Agency agency) {
        Log.info("Agency with CNPJ " + agency.getCnpj() + " it was changed");
        agencyRepository.update("name = ?1, companyName = ?2, taxId = ?3 where id = ?4",
                agency.getName(),
                agency.getLegalName(),
                agency.getCnpj(),
                agency.getId());
    }
}
