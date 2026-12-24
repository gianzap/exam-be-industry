package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.AssetRequest; // dati in ingresso
import it.msl.maintenance.dtos.AssetResponse; // dati in uscita
import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.enums.AssetStatus; // stato
import it.msl.maintenance.enums.AssetType; // tipo
import it.msl.maintenance.services.AssetService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.data.domain.Pageable; // pagina e ordinamento
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo dei ruoli
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/assets") // prefisso degli endpoint
public class AssetController { // endpoint delle macchine

    private final AssetService assetService; // logica

    public AssetController(AssetService assetService) { // Spring inietta il service
        this.assetService = assetService; // salva il service
    }

    @GetMapping // GET /api/assets?areaId=&plantId=&type=PLC&status=OPERATIVO&q=testo&page=0&size=10&sort=code,asc
    public PageResponse<AssetResponse> list(@RequestParam(required = false) UUID areaId, // filtro area
                                            @RequestParam(required = false) UUID plantId, // filtro stabilimento
                                            @RequestParam(required = false) AssetType type, // filtro tipo
                                            @RequestParam(required = false) AssetStatus status, // filtro stato
                                            @RequestParam(required = false) String q, // ricerca su nome e codice
                                            Pageable pageable) { // pagina, dimensione, ordinamento
        return assetService.findAll(areaId, plantId, type, status, q, pageable); // delega al service
    }

    @GetMapping("/{id}") // GET /api/assets/{id}
    public AssetResponse get(@PathVariable UUID id) { // id dall'URL
        return assetService.findById(id); // delega al service
    }

    @PostMapping // POST /api/assets
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public AssetResponse create(@Valid @RequestBody AssetRequest request) { // valida e legge il JSON
        return assetService.create(request); // delega al service
    }

    @PutMapping("/{id}") // PUT /api/assets/{id}
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN e MANAGER
    public AssetResponse update(@PathVariable UUID id, @Valid @RequestBody AssetRequest request) { // id e dati
        return assetService.update(id, request); // delega al service
    }

    @DeleteMapping("/{id}") // DELETE /api/assets/{id}
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204
    public void delete(@PathVariable UUID id) { // id dall'URL
        assetService.delete(id); // delega al service
    }
}