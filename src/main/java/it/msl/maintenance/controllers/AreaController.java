package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.AreaRequest; // dati in ingresso
import it.msl.maintenance.dtos.AreaResponse; // dati in uscita
import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.services.AreaService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/areas") // prefisso degli endpoint
public class AreaController { // endpoint delle aree

    private final AreaService areaService; // logica

    public AreaController(AreaService areaService) { // Spring inietta il service
        this.areaService = areaService; // salva il service
    }

    @GetMapping // GET /api/areas?plantId=...&name=...&page=0&size=10&sort=name,asc
    public PageResponse<AreaResponse> list(@RequestParam(required = false) UUID plantId, // filtro facoltativo per stabilimento
                                           @RequestParam(required = false) String name, // filtro facoltativo per nome
                                           Pageable pageable) { // pagina, dimensione e ordinamento
        return areaService.findAll(plantId, name, pageable); // delega al service
    }

    @GetMapping("/{id}") // GET /api/areas/{id}
    public AreaResponse get(@PathVariable UUID id) { // id dall'URL
        return areaService.findById(id); // delega al service
    }

    @PostMapping // POST /api/areas
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public AreaResponse create(@Valid @RequestBody AreaRequest request) { // valida e legge il JSON
        return areaService.create(request); // delega al service
    }

    @PutMapping("/{id}") // PUT /api/areas/{id}
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public AreaResponse update(@PathVariable UUID id, @Valid @RequestBody AreaRequest request) { // id e dati
        return areaService.update(id, request); // delega al service
    }

    @DeleteMapping("/{id}") // DELETE /api/areas/{id}
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204
    public void delete(@PathVariable UUID id) { // id dall'URL
        areaService.delete(id); // delega al service
    }
}