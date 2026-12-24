package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.InterventionRequest; // dati in ingresso
import it.msl.maintenance.dtos.InterventionResponse; // dati in uscita
import it.msl.maintenance.services.InterventionService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/work-orders/{orderId}/interventions") // gli interventi sono "dentro" un ordine
public class InterventionController { // endpoint degli interventi

    private final InterventionService interventionService; // logica

    public InterventionController(InterventionService interventionService) { // Spring inietta il service
        this.interventionService = interventionService; // salva il service
    }

    @GetMapping // GET /api/work-orders/{orderId}/interventions
    public List<InterventionResponse> list(@PathVariable UUID orderId, Authentication authentication) { // ordine e utente
        return interventionService.findByOrder(orderId, authentication.getName()); // delega al service
    }

    @PostMapping // POST /api/work-orders/{orderId}/interventions
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public InterventionResponse create(@PathVariable UUID orderId, // ordine dall'URL
                                       @Valid @RequestBody InterventionRequest request, // dati dal JSON
                                       Authentication authentication) { // chi registra
        return interventionService.create(orderId, request, authentication.getName()); // i permessi sono nel service
    }
}