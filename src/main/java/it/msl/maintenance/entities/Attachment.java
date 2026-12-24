package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "attachments") // tabella degli allegati
public class Attachment { // foto o documento collegato a un ordine

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti allegati per un ordine
    @JoinColumn(name = "work_order_id", nullable = false) // chiave esterna verso work_orders
    private WorkOrder workOrder; // ordine a cui è allegato

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti allegati caricati dallo stesso utente
    @JoinColumn(name = "uploaded_by_id", nullable = false) // chiave esterna verso users
    private User uploadedBy; // chi ha caricato il file

    @Column(nullable = false) // obbligatorio
    private String url; // indirizzo del file su Cloudinary

    private String originalName; // nome originale del file

    private String fileType; // tipo del file (es. "image/png"); "type" da solo è ambiguo in SQL

    private String publicId; // identificativo del file su Cloudinary (serve per cancellarlo)

    @Column(nullable = false, updatable = false) // obbligatorio e non modificabile
    private LocalDateTime uploadedAt; // data di caricamento

    @PrePersist // eseguito prima dell'inserimento
    void onCreate() { // callback JPA
        this.uploadedAt = LocalDateTime.now(); // imposta la data a "adesso"
    }

    public UUID getId() { return id; } // legge l'id

    public WorkOrder getWorkOrder() { return workOrder; } // legge l'ordine
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; } // scrive l'ordine

    public User getUploadedBy() { return uploadedBy; } // legge chi ha caricato
    public void setUploadedBy(User uploadedBy) { this.uploadedBy = uploadedBy; } // scrive chi ha caricato

    public String getUrl() { return url; } // legge l'URL
    public void setUrl(String url) { this.url = url; } // scrive l'URL

    public String getOriginalName() { return originalName; } // legge il nome originale
    public void setOriginalName(String originalName) { this.originalName = originalName; } // scrive il nome originale

    public String getFileType() { return fileType; } // legge il tipo di file
    public void setFileType(String fileType) { this.fileType = fileType; } // scrive il tipo di file

    public String getPublicId() { return publicId; } // legge l'id su Cloudinary
    public void setPublicId(String publicId) { this.publicId = publicId; } // scrive l'id su Cloudinary

    public LocalDateTime getUploadedAt() { return uploadedAt; } // legge la data di caricamento
}