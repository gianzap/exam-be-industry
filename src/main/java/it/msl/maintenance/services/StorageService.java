package it.msl.maintenance.services; // package dei service

import com.cloudinary.Cloudinary; // client di Cloudinary
import com.cloudinary.utils.ObjectUtils; // utilità per le opzioni
import org.slf4j.Logger; // logger
import org.slf4j.LoggerFactory; // crea il logger
import org.springframework.beans.factory.annotation.Value; // legge application.properties
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.web.multipart.MultipartFile; // file ricevuto dal client
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.Map; // mappa
import java.util.Set; // insieme

@Service // bean gestito da Spring
public class StorageService { // salva e cancella file su Cloudinary

    private static final Logger log = LoggerFactory.getLogger(StorageService.class); // logger della classe
    private static final Set<String> IMAGE_TYPES = Set.of("image/jpeg", "image/png", "image/webp"); // immagini ammesse
    private static final Set<String> DOCUMENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "application/pdf"); // immagini e PDF

    public record StoredFile(String url, String publicId) { // risultato di un caricamento
    }

    private final Cloudinary cloudinary; // client Cloudinary
    private final String cloudName; // nome account, per capire se è configurato

    public StorageService(Cloudinary cloudinary, @Value("${cloudinary.cloud-name}") String cloudName) { // Spring inietta client e nome
        this.cloudinary = cloudinary; // salva il client
        this.cloudName = cloudName; // salva il nome account
    }

    public StoredFile upload(MultipartFile file, String folder, String publicId, boolean imagesOnly) { // carica un file
        if (cloudName == null || cloudName.isBlank()) { // credenziali mancanti
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Archiviazione file non configurata"); // 503
        }
        if (file == null || file.isEmpty()) { // nessun file o file vuoto
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il file è obbligatorio e non può essere vuoto"); // 400
        }
        Set<String> allowed = imagesOnly ? IMAGE_TYPES : DOCUMENT_TYPES; // tipi consentiti per questo caricamento
        if (file.getContentType() == null || !allowed.contains(file.getContentType())) { // tipo non ammesso
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, // 415
                    "Tipo di file non ammesso: sono accettati " + String.join(", ", allowed)); // elenca i tipi validi
        }
        try { // la chiamata a Cloudinary può fallire
            Map<String, Object> options = new java.util.HashMap<>(); // opzioni di caricamento
            options.put("folder", folder); // cartella su Cloudinary
            options.put("resource_type", "auto"); // lascia scegliere il tipo a Cloudinary
            if (publicId != null) { // nome fisso (es. foto profilo)
                options.put("public_id", publicId); // nome del file su Cloudinary
                options.put("overwrite", true); // sostituisce quello vecchio
                options.put("invalidate", true); // svuota la cache della CDN
            }
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), options); // carica i byte del file
            return new StoredFile((String) result.get("secure_url"), (String) result.get("public_id")); // indirizzo https e id pubblico
        } catch (Exception e) { // rete, credenziali errate o file rifiutato
            log.error("Caricamento su Cloudinary fallito", e); // dettaglio nei log
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Caricamento del file non riuscito"); // 502 senza dettagli interni
        }
    }

    public void delete(String publicId) { // cancella un file da Cloudinary
        if (publicId == null || publicId.isBlank() || cloudName == null || cloudName.isBlank()) { // niente da cancellare
            return; // esce
        }
        try { // la chiamata può fallire
            cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap()); // cancella il file
        } catch (Exception e) { // un errore qui non deve bloccare l'operazione dell'utente
            log.warn("Impossibile cancellare {} da Cloudinary", publicId, e); // lo scrive nei log
        }
    }
}
