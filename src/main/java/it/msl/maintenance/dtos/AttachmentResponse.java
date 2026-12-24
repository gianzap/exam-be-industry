package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Attachment; // entity di partenza

import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo dell'id

public record AttachmentResponse( // allegato restituito al client
        UUID id, UUID workOrderId, // identità e ordine
        UUID uploadedById, String uploadedByName, // chi l'ha caricato
        String url, String originalName, String fileType, LocalDateTime uploadedAt // file e data
) {
    public static AttachmentResponse from(Attachment a) { // converte entity in DTO
        return new AttachmentResponse(a.getId(), a.getWorkOrder().getId(), // identità e ordine
                a.getUploadedBy().getId(), a.getUploadedBy().getName() + " " + a.getUploadedBy().getSurname(), // chi l'ha caricato
                a.getUrl(), a.getOriginalName(), a.getFileType(), a.getUploadedAt()); // file e data
    }
}
