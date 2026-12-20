package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.entities.User; // entity utente
import it.msl.maintenance.repositories.UserRepository; // accesso ai dati
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.web.server.ResponseStatusException; // errore HTTP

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
}