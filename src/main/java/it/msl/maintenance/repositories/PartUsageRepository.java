package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.PartUsage; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface PartUsageRepository extends JpaRepository<PartUsage, UUID> { // Spring genera l'implementazione

    boolean existsBySparePartId(UUID sparePartId); // il ricambio è stato usato in almeno un intervento
}