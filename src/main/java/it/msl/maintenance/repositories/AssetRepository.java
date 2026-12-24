package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Asset; // entity base della gerarchia
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.data.jpa.repository.EntityGraph; // relazioni da caricare insieme
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // ricerca con Specification

import java.util.Optional; // valore presente o assente
import java.util.UUID; // tipo della chiave

public interface AssetRepository extends JpaRepository<Asset, UUID>, JpaSpecificationExecutor<Asset> { // un repository per tutta la gerarchia

    Optional<Asset> findByCode(String code); // cerca per codice

    boolean existsByCode(String code); // codice già usato (creazione)

    boolean existsByCodeAndIdNot(String code, UUID id); // codice usato da un'ALTRA macchina (modifica)

    boolean existsByAreaId(UUID areaId); // l'area contiene almeno una macchina

    @Override // ridefinisce il metodo ereditato
    @EntityGraph(attributePaths = "area") // carica l'area nella stessa query (evita N+1)
    Page<Asset> findAll(Specification<Asset> spec, Pageable pageable); // ricerca filtrata e paginata
}