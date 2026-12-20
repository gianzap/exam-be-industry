package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.Plant; // entity gestita
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface PlantRepository extends JpaRepository<Plant, UUID> { // Spring genera l'implementazione
}