package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.Valid; // controlla anche gli elementi della lista
import jakarta.validation.constraints.NotNull; // vieta il valore null
import jakarta.validation.constraints.Size; // limita la lunghezza

import java.time.LocalDateTime; // data e ora
import java.util.List; // lista

public record InterventionRequest( // dati per registrare un intervento
                                   @NotNull(message = "L'inizio è obbligatorio") LocalDateTime startTime, // formato 2026-12-24T09:00:00
                                   @NotNull(message = "La fine è obbligatoria") LocalDateTime endTime, // deve essere dopo l'inizio

                                   @Size(max = 2000, message = "Le note possono avere al massimo 2000 caratteri") // limite
                                   String notes, // note del tecnico (facoltative)

                                   @Valid List<PartUsageRequest> parts // ricambi usati (facoltativi); @Valid controlla ogni elemento
) {
}