package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Asset; // entity base della gerarchia
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.Optional; // valore presente o assente
import java.util.UUID; // tipo della chiave

public interface AssetRepository extends JpaRepository<Asset, UUID> { // un solo repository per tutta la gerarchia

    Optional<Asset> findByCode(String code); // cerca per codice di inventario

    boolean existsByCode(String code); // true se il codice esiste già
}