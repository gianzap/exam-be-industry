package it.msl.maintenance.entities;


import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name =  "plants")
public class Plant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false,unique = true)
    private String name;

    private String city;

    private String address;

    public UUID getId() { return id;}

    public String getName() { return name; } // legge il nome
    public void setName(String name) { this.name = name; } // scrive il nome

    public String getCity() { return city; } // legge la città
    public void setCity(String city) { this.city = city; } // scrive la città

    public String getAddress() { return address; } // legge l'indirizzo
    public void setAddress(String address) { this.address = address; } // scrive l'indirizzo


}
