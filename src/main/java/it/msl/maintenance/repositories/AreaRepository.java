package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Area; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface AreaRepository extends JpaRepository<Area, UUID> { // Spring genera l'implementazione
}