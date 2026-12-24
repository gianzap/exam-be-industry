package it.msl.maintenance.dtos; // package dei DTO

import jakarta.validation.constraints.*; // regole di validazione

import java.math.BigDecimal; // decimale esatto

public record SparePartRequest( // dati per creare o modificare un ricambio
                                @NotBlank(message = "Il codice è obbligatorio") // obbligatorio
                                @Size(max = 50, message = "Il codice può avere al massimo 50 caratteri") // limite
                                String code, // codice articolo

                                @NotBlank(message = "Il nome è obbligatorio") // obbligatorio
                                @Size(max = 150, message = "Il nome può avere al massimo 150 caratteri") // limite
                                String name, // descrizione del ricambio

                                @NotNull(message = "La giacenza è obbligatoria") // obbligatoria
                                @PositiveOrZero(message = "La giacenza non può essere negativa") // zero o più
                                Integer stockQuantity, // quantità in magazzino

                                @NotNull(message = "La scorta minima è obbligatoria") // obbligatoria
                                @PositiveOrZero(message = "La scorta minima non può essere negativa") // zero o più
                                Integer minStock, // sotto questa soglia va riordinato

                                @PositiveOrZero(message = "Il costo non può essere negativo") // zero o più
                                BigDecimal unitCost // costo unitario (facoltativo)
) {
}