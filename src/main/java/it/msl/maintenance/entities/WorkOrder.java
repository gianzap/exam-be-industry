package it.msl.maintenance.entities; // package delle entity

import it.msl.maintenance.enums.Priority; // priorità
import it.msl.maintenance.enums.WorkOrderStatus; // stato
import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "work_orders") // tabella con i dati comuni a tutti gli ordini
@Inheritance(strategy = InheritanceType.JOINED) // una tabella per classe, collegate dalla chiave primaria
public abstract class WorkOrder { // astratta: ogni ordine è sempre correttivo, preventivo o miglioria

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @Column(nullable = false) // obbligatorio
    private String title; // titolo breve del lavoro

    @Column(length = 2000) // testo lungo, fino a 2000 caratteri
    private String description; // descrizione dettagliata (facoltativa)

    @Enumerated(EnumType.STRING) // salva il nome dell'enum come testo
    @Column(nullable = false) // obbligatorio
    private Priority priority; // priorità

    @Enumerated(EnumType.STRING) // salva il nome dell'enum come testo
    @Column(nullable = false) // obbligatorio
    private WorkOrderStatus status; // stato attuale

    @Column(nullable = false, updatable = false) // obbligatorio e non modificabile
    private LocalDateTime createdAt; // data di creazione

    private LocalDateTime closedAt; // data di chiusura (nulla finché l'ordine è aperto)

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti ordini per una macchina
    @JoinColumn(name = "asset_id", nullable = false) // chiave esterna verso assets
    private Asset asset; // macchina su cui si interviene

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti ordini creati dallo stesso utente
    @JoinColumn(name = "created_by_id", nullable = false) // chiave esterna verso users
    private User createdBy; // chi ha aperto l'ordine

    @ManyToOne(fetch = FetchType.LAZY) // facoltativo: all'inizio l'ordine non ha un tecnico
    @JoinColumn(name = "assigned_to_id") // chiave esterna verso users (può essere nulla)
    private User assignedTo; // tecnico assegnato

    @PrePersist // eseguito prima dell'inserimento
    void onCreate() { // callback JPA
        this.createdAt = LocalDateTime.now(); // imposta la data di creazione a "adesso"
        if (this.status == null) { // se lo stato non è stato impostato
            this.status = WorkOrderStatus.APERTO; // parte come APERTO
        }
    }

    public UUID getId() { return id; } // legge l'id

    public String getTitle() { return title; } // legge il titolo
    public void setTitle(String title) { this.title = title; } // scrive il titolo

    public String getDescription() { return description; } // legge la descrizione
    public void setDescription(String description) { this.description = description; } // scrive la descrizione

    public Priority getPriority() { return priority; } // legge la priorità
    public void setPriority(Priority priority) { this.priority = priority; } // scrive la priorità

    public WorkOrderStatus getStatus() { return status; } // legge lo stato
    public void setStatus(WorkOrderStatus status) { this.status = status; } // scrive lo stato

    public LocalDateTime getCreatedAt() { return createdAt; } // legge la data di creazione

    public LocalDateTime getClosedAt() { return closedAt; } // legge la data di chiusura
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; } // scrive la data di chiusura

    public Asset getAsset() { return asset; } // legge la macchina
    public void setAsset(Asset asset) { this.asset = asset; } // scrive la macchina

    public User getCreatedBy() { return createdBy; } // legge chi l'ha creato
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; } // scrive chi l'ha creato

    public User getAssignedTo() { return assignedTo; } // legge il tecnico assegnato
    public void setAssignedTo(User assignedTo) { this.assignedTo = assignedTo; } // scrive il tecnico assegnato
}