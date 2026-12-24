package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.CommentRequest; // dati in ingresso
import it.msl.maintenance.dtos.CommentResponse; // dati in uscita
import it.msl.maintenance.services.CommentService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/work-orders/{orderId}/comments") // i commenti sono "dentro" un ordine
public class CommentController { // endpoint dei commenti

    private final CommentService commentService; // logica

    public CommentController(CommentService commentService) { // Spring inietta il service
        this.commentService = commentService; // salva il service
    }

    @GetMapping // GET /api/work-orders/{orderId}/comments
    public List<CommentResponse> list(@PathVariable UUID orderId, Authentication authentication) { // ordine e utente
        return commentService.findByOrder(orderId, authentication.getName()); // delega al service
    }

    @PostMapping // POST /api/work-orders/{orderId}/comments
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public CommentResponse create(@PathVariable UUID orderId, // ordine dall'URL
                                  @Valid @RequestBody CommentRequest request, // testo dal JSON
                                  Authentication authentication) { // chi scrive
        return commentService.create(orderId, request, authentication.getName()); // i permessi sono nel service
    }
}
