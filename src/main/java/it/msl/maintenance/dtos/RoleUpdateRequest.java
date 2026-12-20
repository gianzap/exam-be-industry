package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.enums.Role; // enum dei ruoli
import jakarta.validation.constraints.NotNull; // vieta il valore null

public record RoleUpdateRequest( // body della richiesta di cambio ruolo
                                 @NotNull(message = "Il ruolo è obbligatorio") // il campo deve essere presente
                                 Role role // nuovo ruolo: Jackson converte il testo "ADMIN" nell'enum
) {
}