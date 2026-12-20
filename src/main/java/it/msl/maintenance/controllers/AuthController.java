package it.msl.maintenance.controllers; // package dei controller (livello REST)

import it.msl.maintenance.dtos.AuthResponse; // risposta con token
import it.msl.maintenance.dtos.LoginRequest; // dati di login
import it.msl.maintenance.dtos.RegisterRequest; // dati di registrazione
import it.msl.maintenance.services.AuthService; // logica di autenticazione
import jakarta.validation.Valid; // attiva la validazione del DTO
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.web.bind.annotation.*; // annotazioni REST

@RestController // classe che risponde a richieste HTTP restituendo JSON
@RequestMapping("/api/auth") // prefisso comune di tutti gli endpoint di questa classe
public class AuthController { // endpoint di registrazione e login

    private final AuthService authService; // service con la logica

    public AuthController(AuthService authService) { // Spring inietta il service
        this.authService = authService; // salva il service
    }

    @PostMapping("/register") // POST /api/auth/register
    @ResponseStatus(HttpStatus.CREATED) // risponde 201 invece di 200
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) { // @Valid controlla le regole del DTO, @RequestBody legge il JSON
        return authService.register(request); // delega al service
    }

    @PostMapping("/login") // POST /api/auth/login
    public AuthResponse login(@Valid @RequestBody LoginRequest request) { // valida e legge il JSON
        return authService.login(request); // delega al service
    }
}