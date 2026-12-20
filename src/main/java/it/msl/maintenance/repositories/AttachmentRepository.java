package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Attachment; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface AttachmentRepository extends JpaRepository<Attachment, UUID> { // Spring genera l'implementazione
}