package domain;

import jakarta.persistence.*;

@Entity
public class Agency {

    public Agency() {
    }

    public Agency(Integer id, String name, String legalName, String cnpj, Address address){
        this.id = id;
        this.name = name;
        this.legalName = legalName;
        this.cnpj = cnpj;
        this.address = address;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    @Column(name = "legal_name")
    private String legalName;
    private String cnpj;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "address_id")
    private Address address;

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getLegalName() {
        return legalName;
    }

    public Address getAddress() {
        return address;
    }
}
