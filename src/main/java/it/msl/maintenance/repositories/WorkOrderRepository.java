package it.msl.maintenance.repositories; // package dei repository

import it.msl.maintenance.entities.WorkOrder; // entity base della gerarchia
import org.springframework.data.jpa.repository.JpaRepository; // CRUD pronto
import java.util.UUID; // tipo della chiave

public interface WorkOrderRepository extends JpaRepository<WorkOrder, UUID> { // un repository per tutta la gerarchia
}