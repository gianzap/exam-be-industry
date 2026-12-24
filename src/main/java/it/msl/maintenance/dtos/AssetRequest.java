package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.enums.AssetStatus; // stato della macchina
import it.msl.maintenance.enums.AssetType; // tipo della macchina
import jakarta.validation.constraints.*; // regole di validazione

import java.time.LocalDate; // data senza ora
import java.util.UUID; // tipo dell'id

public record AssetRequest( // dati per creare o modificare una macchina
                            @NotNull(message = "Il tipo è obbligatorio") AssetType type, // PLC, ROBOT o DRIVE

                            @NotBlank(message = "Il codice è obbligatorio") // obbligatorio
                            @Size(max = 50, message = "Il codice può avere al massimo 50 caratteri") // limite
                            String code, // codice di inventario

                            @NotBlank(message = "Il nome è obbligatorio") // obbligatorio
                            @Size(max = 150, message = "Il nome può avere al massimo 150 caratteri") // limite
                            String name, // nome descrittivo

                            @Size(max = 100, message = "Il costruttore può avere al massimo 100 caratteri") String manufacturer, // costruttore (facoltativo)
                            @Size(max = 100, message = "Il modello può avere al massimo 100 caratteri") String model, // modello (facoltativo)
                            @Size(max = 100, message = "Il numero di serie può avere al massimo 100 caratteri") String serialNumber, // numero di serie (facoltativo)

                            @PastOrPresent(message = "La data di installazione non può essere nel futuro") // niente date future
                            LocalDate installDate, // data di installazione (facoltativa), formato 2024-05-10

                            @NotNull(message = "Lo stato è obbligatorio") AssetStatus status, // stato operativo
                            @NotNull(message = "L'area è obbligatoria") UUID areaId, // id dell'area in cui si trova

                            // campi specifici dei PLC (ignorati per gli altri tipi)
                            @Size(max = 50, message = "Il firmware può avere al massimo 50 caratteri") String firmwareVersion, // versione firmware
                            @Size(max = 150, message = "Il nome programma può avere al massimo 150 caratteri") String programName, // programma caricato

                            // campi specifici dei robot
                            @Positive(message = "Gli assi devono essere un numero positivo") Integer axes, // numero di assi
                            @Positive(message = "La portata deve essere positiva") Double payloadKg, // portata in kg

                            // campi specifici degli inverter
                            @Positive(message = "La potenza deve essere positiva") Double powerKw, // potenza in kW
                            @Positive(message = "La corrente deve essere positiva") Double ratedCurrentA // corrente nominale in A
) {
}