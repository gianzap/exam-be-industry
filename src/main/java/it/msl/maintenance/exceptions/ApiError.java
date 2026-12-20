package it.msl.maintenance.exceptions; // package della gestione errori

import java.time.LocalDateTime; // data e ora
import java.util.Map; // mappa chiave-valore

public record ApiError( // formato unico di tutti gli errori dell'API
                        LocalDateTime timestamp, // quando è avvenuto l'errore
                        int status, // codice HTTP (400, 404, ...)
                        String error, // nome del codice HTTP ("Bad Request", ...)
                        String message, // spiegazione leggibile
                        String path, // URL della richiesta
                        Map<String, String> fieldErrors // errori per campo (solo per la validazione, altrimenti null)
) {
}