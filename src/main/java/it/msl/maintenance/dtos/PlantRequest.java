package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotBlank; // vieta null, vuoto e solo spazi
import jakarta.validation.constraints.Size; // limita la lunghezza

public record PlantRequest( // dati per creare o modificare uno stabilimento
                            @NotBlank(message = "Il nome è obbligatorio") // obbligatorio
                            @Size(max = 150, message = "Il nome può avere al massimo 150 caratteri") // limite
                            String name, // nome dello stabilimento

                            @Size(max = 100, message = "La città può avere al massimo 100 caratteri") // limite (campo facoltativo)
                            String city, // città

                            @Size(max = 255, message = "L'indirizzo può avere al massimo 255 caratteri") // limite (campo facoltativo)
                            String address // indirizzo
) {
}