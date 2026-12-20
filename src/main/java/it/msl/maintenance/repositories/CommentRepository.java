package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Comment; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface CommentRepository extends JpaRepository<Comment, UUID> { // Spring genera l'implementazione
}