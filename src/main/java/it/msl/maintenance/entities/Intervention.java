package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "interventions") // tabella degli interventi
public class Intervention { // un tecnico lavora su un ordine in un certo intervallo di tempo

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti interventi per un ordine
    @JoinColumn(name = "work_order_id", nullable = false) // chiave esterna verso work_orders
    private WorkOrder workOrder; // ordine su cui si è lavorato

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti interventi per un tecnico
    @JoinColumn(name = "technician_id", nullable = false) // chiave esterna verso users
    private User technician; // tecnico che ha eseguito l'intervento

    @Column(nullable = false) // obbligatorio
    private LocalDateTime startTime; // inizio dell'intervento

    private LocalDateTime endTime; // fine dell'intervento (nulla se ancora in corso)

    @Column(length = 2000) // testo fino a 2000 caratteri
    private String notes; // note del tecnico

    public UUID getId() { return id; } // legge l'id

    public WorkOrder getWorkOrder() { return workOrder; } // legge l'ordine
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; } // scrive l'ordine

    public User getTechnician() { return technician; } // legge il tecnico
    public void setTechnician(User technician) { this.technician = technician; } // scrive il tecnico

    public LocalDateTime getStartTime() { return startTime; } // legge l'inizio
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; } // scrive l'inizio

    public LocalDateTime getEndTime() { return endTime; } // legge la fine
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; } // scrive la fine

    public String getNotes() { return notes; } // legge le note
    public void setNotes(String notes) { this.notes = notes; } // scrive le note
}