package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.PlantRequest; // dati in ingresso
import it.msl.maintenance.dtos.PlantResponse; // dati in uscita
import it.msl.maintenance.services.PlantService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.data.domain.Pageable; // pagina, dimensione e ordinamento dalla query string
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/plants") // prefisso degli endpoint
public class PlantController { // endpoint degli stabilimenti

    private final PlantService plantService; // logica

    public PlantController(PlantService plantService) { // Spring inietta il service
        this.plantService = plantService; // salva il service
    }

    @GetMapping // GET /api/plants?name=...&page=0&size=10&sort=name,asc
    public PageResponse<PlantResponse> list(@RequestParam(required = false) String name, // filtro facoltativo sul nome
                                            Pageable pageable) { // Spring legge page, size e sort dall'URL
        return plantService.findAll(name, pageable); // delega al service
    }

    @GetMapping("/{id}") // GET /api/plants/{id}
    public PlantResponse get(@PathVariable UUID id) { // id preso dall'URL
        return plantService.findById(id); // delega al service
    }

    @PostMapping // POST /api/plants
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public PlantResponse create(@Valid @RequestBody PlantRequest request) { // valida e legge il JSON
        return plantService.create(request); // delega al service
    }

    @PutMapping("/{id}") // PUT /api/plants/{id}
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public PlantResponse update(@PathVariable UUID id, @Valid @RequestBody PlantRequest request) { // id dall'URL, dati dal JSON
        return plantService.update(id, request); // delega al service
    }

    @DeleteMapping("/{id}") // DELETE /api/plants/{id}
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204, senza corpo
    public void delete(@PathVariable UUID id) { // id dall'URL
        plantService.delete(id); // delega al service
    }
}