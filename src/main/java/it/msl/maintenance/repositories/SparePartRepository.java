package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.SparePart; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // ricerca con Specification

import java.util.Optional; // valore presente o assente
import java.util.UUID; // tipo della chiave

public interface SparePartRepository extends JpaRepository<SparePart, UUID>, JpaSpecificationExecutor<SparePart> {

    Optional<SparePart> findByCode(String code); // cerca per codice articolo

    boolean existsByCode(String code); // codice già usato (creazione)

    boolean existsByCodeAndIdNot(String code, UUID id); // codice usato da un ALTRO ricambio (modifica)
}