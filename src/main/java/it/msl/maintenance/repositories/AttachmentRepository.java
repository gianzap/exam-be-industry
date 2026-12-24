package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Attachment; // entity gestita
import org.springframework.data.jpa.repository.EntityGraph; // relazioni da caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto

import java.util.List; // lista
import java.util.Optional; // valore opzionale
import java.util.UUID; // tipo della chiave

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> { // Spring genera l'implementazione

    @EntityGraph(attributePaths = "uploadedBy") // carica chi ha caricato nella stessa query (evita N+1)
    List<Attachment> findByWorkOrderIdOrderByUploadedAtDesc(UUID workOrderId); // allegati di un ordine, dal più recente

    @EntityGraph(attributePaths = {"workOrder", "uploadedBy"}) // carica ordine e autore insieme
    Optional<Attachment> findWithDetailsById(UUID id); // un allegato con le relazioni già caricate
}
