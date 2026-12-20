package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.RoleUpdateRequest; // body del cambio ruolo
import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.services.UserService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.security.access.prepost.PreAuthorize; // controllo del ruolo prima di eseguire il metodo
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@RestController // controller che restituisce JSON
@RequestMapping("/api/users") // prefisso degli endpoint
public class UserController { // endpoint sugli utenti

    private final UserService userService; // logica

    public UserController(UserService userService) { // Spring inietta il service
        this.userService = userService; // salva il service
    }

    @GetMapping("/me") // GET /api/users/me
    public UserResponse me(Authentication authentication) { // utente autenticato messo dal filtro JWT
        return userService.getByEmail(authentication.getName()); // getName() è l'email
    }

    @GetMapping // GET /api/users
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // solo ADMIN o MANAGER; gli altri ricevono 403
    public List<UserResponse> list() { // elenco utenti
        return userService.findAll(); // delega al service
    }

    @PatchMapping("/{id}/role") // PATCH /api/users/{id}/role
    @PreAuthorize("hasRole('ADMIN')") // solo ADMIN
    public UserResponse updateRole(@PathVariable UUID id, // id preso dall'URL
                                   @Valid @RequestBody RoleUpdateRequest request, // nuovo ruolo dal JSON
                                   Authentication authentication) { // chi sta facendo la richiesta
        return userService.updateRole(id, request.role(), authentication.getName()); // delega al service
    }
}