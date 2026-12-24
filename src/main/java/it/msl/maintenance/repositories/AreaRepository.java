package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Area; // entity gestita
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // richiesta di pagina e ordinamento
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.data.jpa.repository.EntityGraph; // dice quali relazioni caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // aggiunge findAll(Specification, Pageable)

import java.util.UUID; // tipo della chiave

// JpaSpecificationExecutor permette di cercare con filtri costruiti a runtime
public interface AreaRepository extends JpaRepository<Area, UUID>, JpaSpecificationExecutor<Area> {

    boolean existsByPlantId(UUID plantId); // true se lo stabilimento ha almeno un'area

    boolean existsByPlantIdAndNameIgnoreCase(UUID plantId, String name); // nome già usato in quello stabilimento (creazione)

    boolean existsByPlantIdAndNameIgnoreCaseAndIdNot(UUID plantId, String name, UUID id); // nome usato da un'ALTRA area (modifica)

    @Override // ridefinisce il metodo ereditato per aggiungere l'EntityGraph
    @EntityGraph(attributePaths = "plant") // carica lo stabilimento con la stessa query (evita una query extra per ogni area: problema N+1)
    Page<Area> findAll(Specification<Area> spec, Pageable pageable); // ricerca filtrata e paginata
}