package it.msl.maintenance.services; // package dei service (logica applicativa)

import it.msl.maintenance.dtos.AuthResponse; // risposta con token
import it.msl.maintenance.dtos.LoginRequest; // dati di login
import it.msl.maintenance.dtos.RegisterRequest; // dati di registrazione
import it.msl.maintenance.entities.User; // entity utente
import it.msl.maintenance.enums.Role; // ruoli
import it.msl.maintenance.repositories.UserRepository; // accesso ai dati degli utenti
import it.msl.maintenance.security.JwtService; // generazione token
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.crypto.password.PasswordEncoder; // hash delle password
import org.springframework.stereotype.Service; // bean di tipo service
import org.springframework.web.server.ResponseStatusException; // eccezione che diventa una risposta HTTP

@Service // Spring crea un'istanza di questa classe
public class AuthService { // logica di registrazione e login

    private final UserRepository userRepository; // per leggere e salvare gli utenti
    private final PasswordEncoder passwordEncoder; // per hashare e confrontare le password
    private final JwtService jwtService; // per creare il token

    // iniezione delle dipendenze via costruttore: Spring passa le istanze già create
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository; // salva il repository
        this.passwordEncoder = passwordEncoder; // salva l'encoder
        this.jwtService = jwtService; // salva il servizio JWT
    }

    public AuthResponse register(RegisterRequest request) { // registra un nuovo utente
        String email = request.email().trim().toLowerCase(); // normalizza l'email per evitare duplicati "A@x.it" / "a@x.it"
        if (userRepository.existsByEmail(email)) { // email già usata?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email già registrata"); // risponde 409
        }
        User user = new User(); // crea un nuovo utente vuoto
        user.setEmail(email); // imposta l'email normalizzata
        user.setPassword(passwordEncoder.encode(request.password())); // salva solo l'hash, mai la password in chiaro
        user.setName(request.name().trim()); // imposta il nome
        user.setSurname(request.surname().trim()); // imposta il cognome
        user.setRole(Role.TECNICO); // ruolo deciso dal server: ognuno si registra come tecnico
        userRepository.save(user); // salva sul database
        return toResponse(user); // restituisce il token
    }

    public AuthResponse login(LoginRequest request) { // autentica un utente esistente
        String email = request.email().trim().toLowerCase(); // stessa normalizzazione della registrazione
        User user = userRepository.findByEmail(email) // cerca l'utente per email
                .orElseThrow(this::invalidCredentials); // se non esiste: errore 401
        if (!passwordEncoder.matches(request.password(), user.getPassword())) { // confronta password e hash
            throw invalidCredentials(); // password errata: stesso errore 401
        }
        return toResponse(user); // restituisce il token
    }

    private AuthResponse toResponse(User user) { // costruisce la risposta di autenticazione
        return new AuthResponse(jwtService.generateToken(user), user.getEmail(), user.getRole().name()); // token, email, ruolo
    }

    private ResponseStatusException invalidCredentials() { // errore unico per login fallito
        // stesso messaggio sia per email sconosciuta sia per password errata: non si rivela quali email esistono
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenziali non valide"); // risponde 401
    }
}