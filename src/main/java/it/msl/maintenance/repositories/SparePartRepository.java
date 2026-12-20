package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.SparePart; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.Optional; // valore presente o assente
import java.util.UUID; // tipo della chiave

public interface SparePartRepository extends JpaRepository<SparePart, UUID> { // Spring genera l'implementazione

    Optional<SparePart> findByCode(String code); // cerca un ricambio per codice articolo
}