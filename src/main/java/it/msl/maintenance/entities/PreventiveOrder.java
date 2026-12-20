package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDate; // data senza ora

@Entity // classe mappata su una tabella
@Table(name = "preventive_orders") // campi specifici dei preventivi
public class PreventiveOrder extends WorkOrder { // manutenzione programmata

    private Integer frequencyDays; // ogni quanti giorni si ripete

    private LocalDate nextDueDate; // prossima scadenza

    public Integer getFrequencyDays() { return frequencyDays; } // legge la frequenza
    public void setFrequencyDays(Integer frequencyDays) { this.frequencyDays = frequencyDays; } // scrive la frequenza

    public LocalDate getNextDueDate() { return nextDueDate; } // legge la prossima scadenza
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; } // scrive la prossima scadenza
}