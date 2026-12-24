package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.AssignRequest; // dati per assegnare
import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.StatusUpdateRequest; // dati per cambiare stato
import it.msl.maintenance.dtos.WorkOrderRequest; // dati in ingresso
import it.msl.maintenance.dtos.WorkOrderResponse; // dati in uscita
import it.msl.maintenance.enums.Priority; // priorità
import it.msl.maintenance.enums.WorkOrderStatus; // stato
import it.msl.maintenance.enums.WorkOrderType; // tipo
import it.msl.maintenance.services.WorkOrderService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.format.annotation.DateTimeFormat; // formato delle date nei parametri
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.time.LocalDate; // data
import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/work-orders") // prefisso degli endpoint
public class WorkOrderController { // endpoint degli ordini di lavoro

    private final WorkOrderService workOrderService; // logica

    public WorkOrderController(WorkOrderService workOrderService) { // Spring inietta il service
        this.workOrderService = workOrderService; // salva il service
    }

    @GetMapping // GET /api/work-orders?status=&priority=&type=&assetId=&assignedToId=&from=2026-01-01&to=2026-12-31&q=testo
    public PageResponse<WorkOrderResponse> list(@RequestParam(required = false) WorkOrderStatus status, // filtro stato
                                                @RequestParam(required = false) Priority priority, // filtro priorità
                                                @RequestParam(required = false) WorkOrderType type, // filtro tipo
                                                @RequestParam(required = false) UUID assetId, // filtro macchina
                                                @RequestParam(required = false) UUID assignedToId, // filtro tecnico
                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, // creati dal
                                                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to, // creati fino al
                                                @RequestParam(required = false) String q, // ricerca nel titolo
                                                Authentication authentication, // chi chiede
                                                Pageable pageable) { // pagina e ordinamento
        return workOrderService.findAll(status, priority, type, assetId, assignedToId, from, to, q, authentication.getName(), pageable); // delega
    }

    @GetMapping("/{id}") // GET /api/work-orders/{id}
    public WorkOrderResponse get(@PathVariable UUID id, Authentication authentication) { // id e utente
        return workOrderService.findById(id, authentication.getName()); // delega al service
    }

    @PostMapping // POST /api/work-orders
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public WorkOrderResponse create(@Valid @RequestBody WorkOrderRequest request, Authentication authentication) { // dati e utente
        return workOrderService.create(request, authentication.getName()); // delega al service (i controlli per ruolo sono lì)
    }

    @PutMapping("/{id}") // PUT /api/work-orders/{id}
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public WorkOrderResponse update(@PathVariable UUID id, @Valid @RequestBody WorkOrderRequest request) { // id e dati
        return workOrderService.update(id, request); // delega al service
    }

    @PatchMapping("/{id}/assign") // PATCH /api/work-orders/{id}/assign
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public WorkOrderResponse assign(@PathVariable UUID id, @Valid @RequestBody AssignRequest request) { // id e tecnico
        return workOrderService.assign(id, request.technicianId()); // delega al service
    }

    @PatchMapping("/{id}/status") // PATCH /api/work-orders/{id}/status
    public WorkOrderResponse changeStatus(@PathVariable UUID id, @Valid @RequestBody StatusUpdateRequest request, // id e nuovo stato
                                          Authentication authentication) { // chi lo chiede
        return workOrderService.changeStatus(id, request.status(), authentication.getName()); // i permessi per ruolo sono nel service
    }

    @DeleteMapping("/{id}") // DELETE /api/work-orders/{id}
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204
    public void delete(@PathVariable UUID id) { // id dall'URL
        workOrderService.delete(id); // delega al service
    }
}