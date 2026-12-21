package domain.http;

public class HttpAgency {

    public HttpAgency(String name, String legalName, String cnpj, String registrationStatus){
        this.name = name;
        this.legalName = legalName;
        this.cnpj = cnpj;
        this.registrationStatus = RegistrationStatus.valueOf(registrationStatus);
    }

    private String name;
    private String legalName;
    private String cnpj;
    private RegistrationStatus registrationStatus;

    public String getName() {
        return name;
    }

    public String getLegalName() {
        return legalName;
    }

    public String getCnpj() {
        return cnpj;
    }

    public RegistrationStatus getRegistrationStatus() {
        return registrationStatus;
    }
}
