package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.RoleUpdateRequest; // body del cambio ruolo
import it.msl.maintenance.dtos.UserResponse; // DTO di risposta
import it.msl.maintenance.services.UserService; // logica
import jakarta.validation.Valid; // attiva la validazione
import org.springframework.http.MediaType; // tipi di contenuto
import org.springframework.security.access.prepost.PreAuthorize; // controllo del ruolo prima di eseguire il metodo
import org.springframework.security.core.Authentication; // utente autenticato
import org.springframework.web.bind.annotation.*; // annotazioni REST
import org.springframework.web.multipart.MultipartFile; // file ricevuto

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

    @PostMapping(value = "/me/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE) // POST /api/users/me/profile-image
    public UserResponse updateProfileImage(@RequestParam("file") MultipartFile file, Authentication authentication) { // file e utente
        return userService.updateProfileImage(authentication.getName(), file); // delega al service
    }

    @DeleteMapping("/me/profile-image") // DELETE /api/users/me/profile-image
    public UserResponse deleteProfileImage(Authentication authentication) { // utente autenticato
        return userService.deleteProfileImage(authentication.getName()); // delega al service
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