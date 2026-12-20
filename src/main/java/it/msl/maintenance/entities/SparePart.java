package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.math.BigDecimal; // decimale esatto per i prezzi
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "spare_parts") // tabella dei ricambi
public class SparePart { // ricambio con giacenza e scorta minima

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @Column(nullable = false, unique = true) // obbligatorio e univoco
    private String code; // codice articolo

    @Column(nullable = false) // obbligatorio
    private String name; // descrizione del ricambio

    @Column(nullable = false) // obbligatorio
    private Integer stockQuantity; // quantità in magazzino

    @Column(nullable = false) // obbligatorio
    private Integer minStock; // scorta minima: sotto questa soglia va riordinato

    private BigDecimal unitCost; // costo unitario (facoltativo)

    public UUID getId() { return id; } // legge l'id

    public String getCode() { return code; } // legge il codice
    public void setCode(String code) { this.code = code; } // scrive il codice

    public String getName() { return name; } // legge il nome
    public void setName(String name) { this.name = name; } // scrive il nome

    public Integer getStockQuantity() { return stockQuantity; } // legge la giacenza
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; } // scrive la giacenza

    public Integer getMinStock() { return minStock; } // legge la scorta minima
    public void setMinStock(Integer minStock) { this.minStock = minStock; } // scrive la scorta minima

    public BigDecimal getUnitCost() { return unitCost; } // legge il costo unitario
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; } // scrive il costo unitario
}