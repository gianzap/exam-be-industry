package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.enums.Priority; // priorità
import it.msl.maintenance.enums.WorkOrderType; // tipo di ordine
import jakarta.validation.constraints.*; // regole di validazione

import java.math.BigDecimal; // decimale esatto
import java.time.LocalDate; // data senza ora
import java.util.UUID; // tipo dell'id

public record WorkOrderRequest( // dati per creare o modificare un ordine di lavoro
                                @NotNull(message = "Il tipo è obbligatorio") WorkOrderType type, // CORRECTIVE, PREVENTIVE o IMPROVEMENT

                                @NotBlank(message = "Il titolo è obbligatorio") // obbligatorio
                                @Size(max = 200, message = "Il titolo può avere al massimo 200 caratteri") // limite
                                String title, // titolo breve

                                @Size(max = 2000, message = "La descrizione può avere al massimo 2000 caratteri") // limite
                                String description, // descrizione (facoltativa)

                                @NotNull(message = "La priorità è obbligatoria") Priority priority, // BASSA, MEDIA, ALTA, CRITICA
                                @NotNull(message = "La macchina è obbligatoria") UUID assetId, // id della macchina

                                // campi del correttivo
                                @Size(max = 500, message = "La causa può avere al massimo 500 caratteri") String failureCause, // causa del guasto
                                @PositiveOrZero(message = "I minuti di fermo non possono essere negativi") Integer downtimeMinutes, // minuti di fermo

                                // campi del preventivo
                                @Positive(message = "La frequenza deve essere positiva") Integer frequencyDays, // ogni quanti giorni
                                @FutureOrPresent(message = "La scadenza non può essere nel passato") LocalDate nextDueDate, // prossima scadenza

                                // campi della miglioria
                                @PositiveOrZero(message = "Il costo non può essere negativo") BigDecimal estimatedCost, // costo stimato
                                @Size(max = 1000, message = "La motivazione può avere al massimo 1000 caratteri") String justification // motivazione
) {
}