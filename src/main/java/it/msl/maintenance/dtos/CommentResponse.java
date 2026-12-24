package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Comment; // entity di partenza

import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo dell'id

public record CommentResponse( // commento restituito al client
        UUID id, UUID workOrderId, // identità e ordine
        UUID authorId, String authorName, // chi ha scritto
        String body, LocalDateTime createdAt // testo e data
) {
    public static CommentResponse from(Comment c) { // converte entity in DTO
        return new CommentResponse(c.getId(), c.getWorkOrder().getId(), // identità e ordine
                c.getAuthor().getId(), c.getAuthor().getName() + " " + c.getAuthor().getSurname(), // autore
                c.getBody(), c.getCreatedAt()); // testo e data
    }
}
