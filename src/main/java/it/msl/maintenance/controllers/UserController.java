package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.services.UserService; // logica
import org.springframework.security.core.Authentication; // utente autenticato della richiesta
import org.springframework.web.bind.annotation.GetMapping; // GET
import org.springframework.web.bind.annotation.RequestMapping; // prefisso URL
import org.springframework.web.bind.annotation.RestController; // controller REST

@RestController // controller che restituisce JSON
@RequestMapping("/api/users") // prefisso degli endpoint
public class UserController { // endpoint sugli utenti

    private final UserService userService; // logica

    public UserController(UserService userService) { // Spring inietta il service
        this.userService = userService; // salva il service
    }

    @GetMapping("/me") // GET /api/users/me
    public UserResponse me(Authentication authentication) { // Spring passa l'utente autenticato (messo dal filtro)
        return userService.getByEmail(authentication.getName()); // getName() è l'email che abbiamo messo come principal
    }
}