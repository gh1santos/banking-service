package domain;

import jakarta.persistence.*;

@Entity
public class Address {

    public Address() {
    }

    public Address(Integer id, String street, String publicPlace, Integer number) {
        this.id = id;
        this.street = street;
        this.publicPlace = publicPlace;
        this.number = number;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String street;
    @Column(name = "public_place")
    private String publicPlace;
    private Integer number;

    public Integer getId() {
        return id;
    }

    public Integer getNumber() {
        return number;
    }

    public String getPublicPlace() {
        return publicPlace;
    }

    public String getStreet() {
        return street;
    }
}
