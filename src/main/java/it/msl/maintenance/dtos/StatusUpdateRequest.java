package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.enums.WorkOrderStatus; // stati possibili
import jakarta.validation.constraints.NotNull; // vieta il valore null

public record StatusUpdateRequest( // dati per cambiare stato
        @NotNull(message = "Lo stato è obbligatorio") WorkOrderStatus status // nuovo stato richiesto
) {
}
