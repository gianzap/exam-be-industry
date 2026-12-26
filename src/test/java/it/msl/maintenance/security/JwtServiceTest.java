package it.msl.maintenance.security; // stesso package della classe testata

import it.msl.maintenance.entities.User; // utente di prova
import it.msl.maintenance.enums.Role; // ruoli
import org.junit.jupiter.api.Test; // annotazione dei test JUnit 5

import static org.junit.jupiter.api.Assertions.assertEquals; // verifica uguaglianza
import static org.junit.jupiter.api.Assertions.assertFalse; // verifica che sia falso
import static org.junit.jupiter.api.Assertions.assertTrue; // verifica che sia vero

class JwtServiceTest { // test del servizio JWT senza Spring né database

    private static final String SECRET = "chiave-di-test-lunga-almeno-32-caratteri-ok"; // segreto solo per i test

    private User utente() { // crea un utente di prova
        User u = new User(); // utente vuoto
        u.setEmail("prova@msl.demo"); // email di prova
        u.setRole(Role.MANAGER); // ruolo di prova
        return u; // restituisce l'utente
    }

    @Test // un test
    void tokenGeneratoEValidoEContieneEmail() { // giro completo: genera, valida, legge
        JwtService jwt = new JwtService(SECRET, 60_000); // token che dura un minuto
        String token = jwt.generateToken(utente()); // genera il token
        assertTrue(jwt.isValid(token)); // deve essere valido
        assertEquals("prova@msl.demo", jwt.extractEmail(token)); // l'email deve coincidere
    }

    @Test // un test
    void tokenScadutoNonEValido() { // durata negativa = già scaduto
        JwtService jwt = new JwtService(SECRET, -1000); // scaduto da un secondo
        assertFalse(jwt.isValid(jwt.generateToken(utente()))); // deve essere rifiutato
    }

    @Test // un test
    void tokenFirmatoConAltraChiaveNonEValido() { // firma diversa = falso
        JwtService emittente = new JwtService(SECRET, 60_000); // chi crea il token
        JwtService verificatore = new JwtService("un-altro-segreto-lungo-almeno-32-caratteri!", 60_000); // chi lo controlla
        assertFalse(verificatore.isValid(emittente.generateToken(utente()))); // firma non valida
    }

    @Test // un test
    void testoCasualeNonEValido() { // input spazzatura
        JwtService jwt = new JwtService(SECRET, 60_000); // servizio
        assertFalse(jwt.isValid("non.un.token")); // malformato
        assertFalse(jwt.isValid("")); // vuoto
    }
}
