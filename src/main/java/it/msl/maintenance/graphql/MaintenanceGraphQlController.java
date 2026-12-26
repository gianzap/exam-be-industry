package it.msl.maintenance.graphql; // package delle query GraphQL

import it.msl.maintenance.entities.Asset; // macchina
import it.msl.maintenance.entities.WorkOrder; // ordine di lavoro
import it.msl.maintenance.repositories.AssetRepository; // accesso alle macchine
import it.msl.maintenance.repositories.WorkOrderRepository; // accesso agli ordini
import org.springframework.graphql.data.method.annotation.Argument; // legge gli argomenti della query
import org.springframework.graphql.data.method.annotation.QueryMapping; // collega il metodo a una query dello schema
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.stereotype.Controller; // controller GraphQL
import org.springframework.transaction.annotation.Transactional; // serve per leggere i dati lazy (open-in-view è disattivato)

import java.util.List; // liste

@Controller // controller (non REST) per GraphQL
public class MaintenanceGraphQlController { // risponde alle query dello schema

    public record AssetView(String id, String code, String name, String status, String area) { } // forma restituita per le macchine

    public record WorkOrderView(String id, String title, String status, String priority, String assetCode, String assignedTo) { } // forma restituita per gli ordini

    private final AssetRepository assetRepository; // repository macchine
    private final WorkOrderRepository workOrderRepository; // repository ordini

    public MaintenanceGraphQlController(AssetRepository assetRepository, WorkOrderRepository workOrderRepository) { // iniezione
        this.assetRepository = assetRepository; // salva il repository macchine
        this.workOrderRepository = workOrderRepository; // salva il repository ordini
    }

    @QueryMapping // query "assets" dello schema
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER, come per le API REST
    @Transactional(readOnly = true) // transazione di sola lettura: l'area viene caricata qui dentro
    public List<AssetView> assets(@Argument String status, @Argument String search) { // filtri facoltativi
        return assetRepository.findAll().stream() // legge tutte le macchine
                .filter(a -> status == null || a.getStatus().name().equalsIgnoreCase(status)) // filtro per stato
                .filter(a -> search == null || contiene(a, search)) // filtro testuale
                .map(a -> new AssetView(a.getId().toString(), a.getCode(), a.getName(), // converte nella vista
                        a.getStatus().name(), a.getArea().getName())) // stato e nome dell'area
                .toList(); // lista finale
    }

    @QueryMapping // query "workOrders" dello schema
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    @Transactional(readOnly = true) // transazione di sola lettura
    public List<WorkOrderView> workOrders(@Argument String status, @Argument String priority) { // filtri facoltativi
        return workOrderRepository.findAll().stream() // legge tutti gli ordini
                .filter(o -> status == null || o.getStatus().name().equalsIgnoreCase(status)) // filtro per stato
                .filter(o -> priority == null || o.getPriority().name().equalsIgnoreCase(priority)) // filtro per priorità
                .map(this::vista) // converte nella vista
                .toList(); // lista finale
    }

    private boolean contiene(Asset a, String testo) { // cerca il testo in nome o codice
        String t = testo.toLowerCase(); // ignora maiuscole
        return a.getName().toLowerCase().contains(t) || a.getCode().toLowerCase().contains(t); // nome o codice
    }

    private WorkOrderView vista(WorkOrder o) { // trasforma un ordine nella vista GraphQL
        String tecnico = o.getAssignedTo() == null ? null : o.getAssignedTo().getEmail(); // email del tecnico, se assegnato
        return new WorkOrderView(o.getId().toString(), o.getTitle(), o.getStatus().name(), // id, titolo, stato
                o.getPriority().name(), o.getAsset().getCode(), tecnico); // priorità, codice macchina, tecnico
    }
}
