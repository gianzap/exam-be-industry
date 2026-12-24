package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotNull; // vieta il valore null

import java.util.UUID; // tipo dell'id

public record AssignRequest( // dati per assegnare un ordine
        @NotNull(message = "Il tecnico è obbligatorio") UUID technicianId // id del tecnico a cui assegnare
) {
}
