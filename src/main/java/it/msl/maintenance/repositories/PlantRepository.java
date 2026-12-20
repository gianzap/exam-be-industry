package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Plant; // entity gestita
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // richiesta di pagina e ordinamento
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface PlantRepository extends JpaRepository<Plant, UUID> { // Spring genera l'implementazione

    boolean existsByName(String name); // true se esiste uno stabilimento con quel nome (usato in creazione)

    boolean existsByNameAndIdNot(String name, UUID id); // true se il nome è usato da un ALTRO stabilimento (usato in modifica)

    // genera: WHERE LOWER(name) LIKE LOWER('%testo%'), con paginazione e ordinamento dal Pageable
    Page<Plant> findByNameContainingIgnoreCase(String name, Pageable pageable); // ricerca per nome parziale
}