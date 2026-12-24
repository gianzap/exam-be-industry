package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Intervention; // entity gestita
import org.springframework.data.jpa.repository.EntityGraph; // relazioni da caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto

import java.util.List; // lista
import java.util.UUID; // tipo della chiave

public interface InterventionRepository extends JpaRepository<Intervention, UUID> { // Spring genera l'implementazione

    @EntityGraph(attributePaths = "technician") // carica il tecnico nella stessa query
    List<Intervention> findByWorkOrderIdOrderByStartTimeAsc(UUID workOrderId); // interventi di un ordine, dal più vecchio
}