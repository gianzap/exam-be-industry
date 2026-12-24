package it.msl.maintenance.config; // package della configurazione

import com.cloudinary.Cloudinary; // client ufficiale di Cloudinary
import com.cloudinary.utils.ObjectUtils; // utilità per costruire le opzioni
import org.springframework.beans.factory.annotation.Value; // legge i valori da application.properties
import org.springframework.context.annotation.Bean; // dichiara un bean
import org.springframework.context.annotation.Configuration; // classe di configurazione

@Configuration // classe letta da Spring all'avvio
public class CloudinaryConfig { // crea il client Cloudinary

    @Bean // l'oggetto restituito diventa un bean iniettabile
    public Cloudinary cloudinary(@Value("${cloudinary.cloud-name}") String cloudName, // nome dell'account
                                 @Value("${cloudinary.api-key}") String apiKey, // chiave pubblica
                                 @Value("${cloudinary.api-secret}") String apiSecret) { // chiave segreta (mai nel codice)
        return new Cloudinary(ObjectUtils.asMap( // costruisce il client con le credenziali
                "cloud_name", cloudName, // account
                "api_key", apiKey, // chiave pubblica
                "api_secret", apiSecret, // chiave segreta
                "secure", true)); // usa sempre indirizzi https
    }
}
