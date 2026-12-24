package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Comment; // entity gestita
import org.springframework.data.jpa.repository.EntityGraph; // relazioni da caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto

import java.util.List; // lista
import java.util.UUID; // tipo della chiave

public interface CommentRepository extends JpaRepository<Comment, UUID> { // Spring genera l'implementazione

    @EntityGraph(attributePaths = "author") // carica l'autore nella stessa query (evita N+1)
    List<Comment> findByWorkOrderIdOrderByCreatedAtAsc(UUID workOrderId); // commenti di un ordine, dal più vecchio
}
