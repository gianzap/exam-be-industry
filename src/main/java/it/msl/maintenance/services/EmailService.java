package it.msl.maintenance.services; // package dei service

import org.slf4j.Logger; // logger per scrivere nei log
import org.slf4j.LoggerFactory; // crea il logger
import org.springframework.beans.factory.annotation.Value; // legge i valori da application.properties
import org.springframework.http.MediaType; // tipi di contenuto HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.util.LinkedMultiValueMap; // mappa chiave -> valori per il form
import org.springframework.util.MultiValueMap; // interfaccia della mappa del form
import org.springframework.web.client.RestClient; // client HTTP di Spring

@Service // bean gestito da Spring
public class EmailService { // invia email tramite l'API REST di Mailgun (API esterna n.2)

    private static final Logger log = LoggerFactory.getLogger(EmailService.class); // logger della classe

    private final RestClient restClient; // client HTTP verso Mailgun
    private final String apiKey; // chiave API di Mailgun
    private final String domain; // dominio di invio configurato su Mailgun
    private final String from; // indirizzo del mittente

    public EmailService(@Value("${mailgun.api-key:}") String apiKey, // chiave letta dalla configurazione
                        @Value("${mailgun.domain:}") String domain, // dominio letto dalla configurazione
                        @Value("${mailgun.from:no-reply@example.com}") String from) { // mittente letto dalla configurazione
        this.apiKey = apiKey; // salva la chiave
        this.domain = domain; // salva il dominio
        this.from = from; // salva il mittente
        this.restClient = RestClient.builder().baseUrl("https://api.mailgun.net/v3").build(); // base URL dell'API Mailgun
    }

    public boolean isConfigured() { // true se le credenziali ci sono
        return apiKey != null && !apiKey.isBlank() && domain != null && !domain.isBlank(); // servono chiave e dominio
    }

    public void send(String to, String subject, String text) { // invia una email di testo
        if (!isConfigured()) { // senza credenziali non invia (l'app funziona lo stesso)
            log.info("Mailgun non configurato: email a {} non inviata", to); // lo scrive nei log
            return; // esce senza errori
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>(); // campi del form richiesto da Mailgun
        form.add("from", from); // mittente
        form.add("to", to); // destinatario
        form.add("subject", subject); // oggetto
        form.add("text", text); // corpo in testo semplice
        try { // la rete può fallire: l'email non deve mai bloccare l'operazione
            restClient.post() // richiesta POST
                    .uri("/{domain}/messages", domain) // POST /v3/{dominio}/messages
                    .headers(h -> h.setBasicAuth("api", apiKey)) // autenticazione Basic con utente "api"
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED) // il corpo è un form
                    .body(form) // i campi dell'email
                    .retrieve() // esegue la chiamata
                    .toBodilessEntity(); // ignora il corpo della risposta
            log.info("Email inviata a {}", to); // conferma nei log
        } catch (Exception e) { // errore di rete, credenziali errate, dominio non valido
            log.warn("Invio email a {} non riuscito: {}", to, e.getMessage()); // solo un avviso, senza interrompere
        }
    }
}
