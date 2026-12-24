package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.entities.User; // entity utente
import it.msl.maintenance.enums.Role; // enum dei ruoli
import it.msl.maintenance.repositories.UserRepository; // accesso ai dati
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.web.multipart.MultipartFile; // file ricevuto
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
public class UserService { // logica sugli utenti

    private final UserRepository userRepository; // accesso ai dati
    private final StorageService storageService; // archiviazione su Cloudinary

    public UserService(UserRepository userRepository, StorageService storageService) { // Spring inietta repository e archiviazione
        this.userRepository = userRepository; // salva il repository
        this.storageService = storageService; // salva il servizio di archiviazione
    }

    public UserResponse getByEmail(String email) { // restituisce un utente dato l'email
        User user = userRepository.findByEmail(email) // cerca nel database
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato")); // 404 se non esiste
        return UserResponse.from(user); // converte in DTO
    }

    public UserResponse updateProfileImage(String email, MultipartFile file) { // carica o sostituisce la foto profilo
        User user = findUser(email); // utente autenticato
        StorageService.StoredFile stored = storageService.upload(file, "maintenance/profiles", user.getId().toString(), true); // nome fisso: la nuova foto sostituisce la vecchia
        user.setProfileImageUrl(stored.url()); // salva il nuovo indirizzo
        return UserResponse.from(userRepository.save(user)); // salva e restituisce il DTO
    }

    public UserResponse deleteProfileImage(String email) { // rimuove la foto profilo
        User user = findUser(email); // utente autenticato
        if (user.getProfileImageUrl() != null) { // c'è una foto da togliere
            storageService.delete("maintenance/profiles/" + user.getId()); // la cancella da Cloudinary
            user.setProfileImageUrl(null); // azzera l'indirizzo
        }
        return UserResponse.from(userRepository.save(user)); // salva e restituisce il DTO
    }

    private User findUser(String email) { // cerca l'utente per email o lancia 404
        return userRepository.findByEmail(email) // cerca nel database
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato")); // 404
    }

    public List<UserResponse> findAll() { // elenco di tutti gli utenti
        return userRepository.findAll().stream() // legge tutti gli utenti come flusso
                .map(UserResponse::from) // converte ogni entity in DTO
                .toList(); // raccoglie in una lista
    }

    public UserResponse updateRole(UUID id, Role role, String currentEmail) { // cambia il ruolo di un utente
        User user = userRepository.findById(id) // cerca l'utente per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato")); // 404 se non esiste
        if (user.getEmail().equals(currentEmail)) { // l'admin sta modificando se stesso?
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Non puoi modificare il tuo stesso ruolo"); // evita di restare senza admin
        }
        user.setRole(role); // imposta il nuovo ruolo
        return UserResponse.from(userRepository.save(user)); // salva e restituisce il DTO aggiornato
    }
}