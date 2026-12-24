package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.SparePart; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import org.springframework.data.jpa.repository.JpaSpecificationExecutor; // ricerca con Specification
import jakarta.persistence.LockModeType; // tipo di lock
import org.springframework.data.jpa.repository.Lock; // applica un lock alla query
import org.springframework.data.jpa.repository.Query; // query scritta a mano
import org.springframework.data.repository.query.Param; // collega il parametro della query
import java.util.Optional; // valore presente o assente
import java.util.UUID; // tipo della chiave

public interface SparePartRepository extends JpaRepository<SparePart, UUID>, JpaSpecificationExecutor<SparePart> {

    Optional<SparePart> findByCode(String code); // cerca per codice articolo

    boolean existsByCode(String code); // codice già usato (creazione)

    boolean existsByCodeAndIdNot(String code, UUID id); // codice usato da un ALTRO ricambio (modifica)

    @Lock(LockModeType.PESSIMISTIC_WRITE) // blocca la riga fino alla fine della transazione (SELECT ... FOR UPDATE)
    @Query("select p from SparePart p where p.id = :id") // query JPQL per id
    Optional<SparePart> findByIdForUpdate(@Param("id") UUID id); // cerca il ricambio bloccandolo per la modifica
}