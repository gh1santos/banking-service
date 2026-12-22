package service;

import domain.Agency;
import domain.http.HttpAgency;
import domain.http.RegistrationStatus;
import io.micrometer.core.instrument.MeterRegistry;
import io.quarkus.hibernate.reactive.panache.common.WithSession;
import io.quarkus.hibernate.reactive.panache.common.WithTransaction;
import io.quarkus.logging.Log;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Fallback;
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

    @WithTransaction
    @CircuitBreaker(
            requestVolumeThreshold = 5,
            failureRatio = 0.5,
            delay = 2000,
            successThreshold = 2
    )
    @Fallback(fallbackMethod = "callFallback")
    public Uni<Void> created(Agency agency) {
        Uni<HttpAgency> httpAgency =
                registrationStatusHttpService.searchByCnpj(agency.getCnpj());
        return httpAgency
                .onItem()
                .ifNull()
                .failWith(IllegalStateException::new)
                .onItem().transformToUni(item -> persistIfActive(agency, item));
    }

    private Uni<Void> persistIfActive(Agency agency, HttpAgency httpAgency) {
        if(httpAgency.getRegistrationStatus().equals(RegistrationStatus.ACTIVE)){
            Log.info("Agency with CNPJ " + agency.getCnpj() + " has been registered");
            meterRegistry.counter("agency-created-counter").increment();
            return agencyRepository.persist(agency).replaceWithVoid();
        }else {
            Log.info("Agency with CNPJ " + agency.getCnpj() + " was not registered");
            meterRegistry.counter("agency-not-created-counter").increment();
            return Uni.createFrom().failure(new IllegalStateException("Agency with CNPJ " + agency.getCnpj() + " was not registered"));
        }
    }

    private Uni<Void> callFallback(Agency agency) {
        Log.info("Agency with CNPJ " + agency.getCnpj() + " it was not added because an error occurred.");
        return Uni.createFrom().nullItem();
    }

    @WithSession
    public Uni<Agency> searchById(Long id) {
        return agencyRepository.findById(id);
    }

    @WithTransaction
    public Uni<Void> delete(Long id) {
        Log.info("Agency with CNPJ " + id + " it was deleted");
        return agencyRepository.deleteById(id).replaceWithVoid();
    }

    @WithTransaction
    public Uni<Void> change(Agency agency) {
        Log.info("Agency with CNPJ " + agency.getCnpj() + " it was changed");
        return agencyRepository.update("name = ?1, companyName = ?2, taxId = ?3 where id = ?4",
                agency.getName(),
                agency.getLegalName(),
                agency.getCnpj(),
                agency.getId()).replaceWithVoid();
    }
}
