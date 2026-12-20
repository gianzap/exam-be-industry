package it.msl.maintenance.dtos; // package dei DTO

// risposta di login e registrazione: nessuna password, solo ciò che serve al client
public record AuthResponse( // risposta di autenticazione
                            String token, // il JWT da mandare nelle richieste successive
                            String email, // email dell'utente
                            String role // ruolo come testo (ADMIN, MANAGER, TECNICO)
) {
}