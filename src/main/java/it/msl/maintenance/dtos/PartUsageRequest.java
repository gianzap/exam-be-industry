package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.NotNull; // vieta il valore null
import jakarta.validation.constraints.Positive; // numero maggiore di zero

import java.util.UUID; // tipo dell'id

public record PartUsageRequest( // un ricambio usato in un intervento
                                @NotNull(message = "Il ricambio è obbligatorio") UUID sparePartId, // id del ricambio
                                @NotNull(message = "La quantità è obbligatoria") // obbligatoria
                                @Positive(message = "La quantità deve essere maggiore di zero") // almeno 1
                                Integer quantity // pezzi usati
) {
}