package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotBlank; // vieta null, vuoto e solo spazi
import jakarta.validation.constraints.NotNull; // vieta null
import jakarta.validation.constraints.Size; // limita la lunghezza

import java.util.UUID; // tipo dell'id

public record AreaRequest( // dati per creare o modificare un'area
                           @NotBlank(message = "Il nome è obbligatorio") // obbligatorio
                           @Size(max = 150, message = "Il nome può avere al massimo 150 caratteri") // limite
                           String name, // nome dell'area

                           @Size(max = 255, message = "La descrizione può avere al massimo 255 caratteri") // limite (campo facoltativo)
                           String description, // descrizione

                           @NotNull(message = "Lo stabilimento è obbligatorio") // l'area deve appartenere a uno stabilimento
                           UUID plantId // id dello stabilimento (nel JSON passi solo l'id, non l'oggetto intero)
) {
}