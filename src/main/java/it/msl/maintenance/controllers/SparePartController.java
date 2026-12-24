package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.SparePartRequest; // dati in ingresso
import it.msl.maintenance.dtos.SparePartResponse; // dati in uscita
import it.msl.maintenance.services.SparePartService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/spare-parts") // prefisso degli endpoint
public class SparePartController { // endpoint dei ricambi

    private final SparePartService sparePartService; // logica

    public SparePartController(SparePartService sparePartService) { // Spring inietta il service
        this.sparePartService = sparePartService; // salva il service
    }

    @GetMapping // GET /api/spare-parts?q=cinghia&belowMinStock=true&sort=name,asc
    public PageResponse<SparePartResponse> list(@RequestParam(required = false) String q, // ricerca su codice e nome
                                                @RequestParam(required = false) Boolean belowMinStock, // solo sotto scorta
                                                Pageable pageable) { // pagina e ordinamento
        return sparePartService.findAll(q, belowMinStock, pageable); // delega al service
    }

    @GetMapping("/{id}") // GET /api/spare-parts/{id}
    public SparePartResponse get(@PathVariable UUID id) { // id dall'URL
        return sparePartService.findById(id); // delega al service
    }

    @PostMapping // POST /api/spare-parts
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public SparePartResponse create(@Valid @RequestBody SparePartRequest request) { // valida e legge il JSON
        return sparePartService.create(request); // delega al service
    }

    @PutMapping("/{id}") // PUT /api/spare-parts/{id}
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public SparePartResponse update(@PathVariable UUID id, @Valid @RequestBody SparePartRequest request) { // id e dati
        return sparePartService.update(id, request); // delega al service
    }

    @DeleteMapping("/{id}") // DELETE /api/spare-parts/{id}
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204
    public void delete(@PathVariable UUID id) { // id dall'URL
        sparePartService.delete(id); // delega al service
    }
}