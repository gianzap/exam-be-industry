package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.WorkOrder; // entity base della gerarchia
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.data.jpa.repository.EntityGraph; // relazioni da caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // ricerca con Specification

import java.util.UUID; // tipo della chiave

public interface WorkOrderRepository extends JpaRepository<WorkOrder, UUID>, JpaSpecificationExecutor<WorkOrder> {

    boolean existsByAssetId(UUID assetId); // la macchina ha almeno un ordine

    @Override // ridefinisce il metodo ereditato
    @EntityGraph(attributePaths = {"asset", "createdBy", "assignedTo"}) // carica macchina e utenti nella stessa query (evita N+1)
    Page<WorkOrder> findAll(Specification<WorkOrder> spec, Pageable pageable); // ricerca filtrata e paginata
}