package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.AttachmentResponse; // dati in uscita
import it.msl.maintenance.services.AttachmentService; // logica
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.http.MediaType; // tipi di contenuto
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST
import org.springframework.web.multipart.MultipartFile; // file ricevuto

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api") // prefisso comune
public class AttachmentController { // endpoint degli allegati

    private final AttachmentService attachmentService; // logica

    public AttachmentController(AttachmentService attachmentService) { // Spring inietta il service
        this.attachmentService = attachmentService; // salva il service
    }

    @GetMapping("/work-orders/{orderId}/attachments") // GET /api/work-orders/{orderId}/attachments
    public List<AttachmentResponse> list(@PathVariable UUID orderId, Authentication authentication) { // ordine e utente
        return attachmentService.findByOrder(orderId, authentication.getName()); // delega al service
    }

    @PostMapping(value = "/work-orders/{orderId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) // POST multipart
    @ResponseStatus(HttpStatus.CREATED) // risponde 201
    public AttachmentResponse upload(@PathVariable UUID orderId, // ordine dall'URL
                                     @RequestParam("file") MultipartFile file, // file dal campo "file" del form
                                     Authentication authentication) { // chi carica
        return attachmentService.upload(orderId, file, authentication.getName()); // i permessi sono nel service
    }

    @DeleteMapping("/attachments/{id}") // DELETE /api/attachments/{id}
    @ResponseStatus(HttpStatus.NO_CONTENT) // risponde 204
    public void delete(@PathVariable UUID id, Authentication authentication) { // allegato e utente
        attachmentService.delete(id, authentication.getName()); // delega al service
    }
}
