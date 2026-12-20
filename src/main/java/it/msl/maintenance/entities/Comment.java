package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "comments") // tabella dei commenti
public class Comment { // commento di un utente su un ordine

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti commenti per un ordine
    @JoinColumn(name = "work_order_id", nullable = false) // chiave esterna verso work_orders
    private WorkOrder workOrder; // ordine commentato

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti commenti per un utente
    @JoinColumn(name = "author_id", nullable = false) // chiave esterna verso users
    private User author; // chi ha scritto il commento

    @Column(nullable = false, length = 2000) // obbligatorio, fino a 2000 caratteri
    private String body; // testo del commento ("text" è un tipo SQL, quindi usiamo "body")

    @Column(nullable = false, updatable = false) // obbligatorio e non modificabile
    private LocalDateTime createdAt; // data del commento

    @PrePersist // eseguito prima dell'inserimento
    void onCreate() { // callback JPA
        this.createdAt = LocalDateTime.now(); // imposta la data a "adesso"
    }

    public UUID getId() { return id; } // legge l'id

    public WorkOrder getWorkOrder() { return workOrder; } // legge l'ordine
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; } // scrive l'ordine

    public User getAuthor() { return author; } // legge l'autore
    public void setAuthor(User author) { this.author = author; } // scrive l'autore

    public String getBody() { return body; } // legge il testo
    public void setBody(String body) { this.body = body; } // scrive il testo

    public LocalDateTime getCreatedAt() { return createdAt; } // legge la data
}