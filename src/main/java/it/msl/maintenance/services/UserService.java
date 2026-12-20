package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.entities.User; // entity utente
import it.msl.maintenance.enums.Role; // enum dei ruoli
import it.msl.maintenance.repositories.UserRepository; // accesso ai dati
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
public class UserService { // logica sugli utenti

    private final UserRepository userRepository; // accesso ai dati

    public UserService(UserRepository userRepository) { // Spring inietta il repository
        this.userRepository = userRepository; // salva il repository
    }

    public UserResponse getByEmail(String email) { // restituisce un utente dato l'email
        User user = userRepository.findByEmail(email) // cerca nel database
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utente non trovato")); // 404 se non esiste
        return UserResponse.from(user); // converte in DTO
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