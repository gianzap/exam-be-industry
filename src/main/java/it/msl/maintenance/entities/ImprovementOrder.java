package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.math.BigDecimal; // numero decimale esatto, adatto ai soldi

@Entity // classe mappata su una tabella
@Table(name = "improvement_orders") // campi specifici delle migliorie
public class ImprovementOrder extends WorkOrder { // modifica per migliorare l'impianto

    private BigDecimal estimatedCost; // costo stimato in euro

    @Column(length = 1000) // testo fino a 1000 caratteri
    private String justification; // motivazione dell'intervento

    public BigDecimal getEstimatedCost() { return estimatedCost; } // legge il costo
    public void setEstimatedCost(BigDecimal estimatedCost) { this.estimatedCost = estimatedCost; } // scrive il costo

    public String getJustification() { return justification; } // legge la motivazione
    public void setJustification(String justification) { this.justification = justification; } // scrive la motivazione
}