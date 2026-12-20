package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.User; // entity di partenza
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo dell'id

public record UserResponse( // dati dell'utente da mostrare al client (senza password)
                            UUID id, // identificatore
                            String email, // email
                            String name, // nome
                            String surname, // cognome
                            String phone, // telefono
                            String profileImageUrl, // URL immagine profilo
                            LocalDateTime registeredAt, // data di registrazione
                            String role // ruolo come testo
) {
    public static UserResponse from(User user) { // converte un'entity in DTO
        return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getSurname(), // copia i campi
                user.getPhone(), user.getProfileImageUrl(), user.getRegisteredAt(), user.getRole().name()); // e il ruolo come testo
    }
}