package it.msl.maintenance.security;

import io.jsonwebtoken.Claims; // contenuto (payload) del token
import io.jsonwebtoken.JwtException; // eccezione base di JJWT (firma errata, token scaduto, ...)
import io.jsonwebtoken.Jwts; // punto di ingresso per creare e leggere i token
import io.jsonwebtoken.security.Keys; // costruisce la chiave di firma
import it.msl.maintenance.entities.User; // l'utente per cui generare il token
import org.springframework.beans.factory.annotation.Value; // legge i valori da application.properties
import org.springframework.stereotype.Service; // dice a Spring di creare un'istanza di questa classe

import javax.crypto.SecretKey; // tipo della chiave segreta
import java.nio.charset.StandardCharsets; // codifica UTF-8
import java.util.Date; // data usata da JJWT per emissione e scadenza

@Service // bean gestito da Spring: lo potremo iniettare in altre classi
public class JwtService { // genera e valida i token JWT

    private final SecretKey key; // chiave con cui si firma e si verifica
    private final long expirationMs; // durata del token in millisecondi

    // Spring chiama questo costruttore e passa i valori presi da application.properties
    public JwtService(@Value("${jwt.secret}") String secret, // chiave segreta in chiaro
                      @Value("${jwt.expiration-ms}") long expirationMs) { // durata del token
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); // trasforma il testo in chiave HMAC (servono almeno 32 byte)
        this.expirationMs = expirationMs; // salva la durata
    }

    public String generateToken(User user) { // crea un token per l'utente
        Date now = new Date(); // momento attuale
        return Jwts.builder() // inizia a costruire il token
                .subject(user.getEmail()) // "subject" = a chi appartiene il token (l'email)
                .claim("role", user.getRole().name()) // dato extra: il ruolo come testo
                .issuedAt(now) // quando è stato emesso
                .expiration(new Date(now.getTime() + expirationMs)) // quando scade
                .signWith(key) // firma con la chiave segreta
                .compact(); // produce la stringa finale "xxxxx.yyyyy.zzzzz"
    }

    public String extractEmail(String token) { // legge l'email contenuta nel token
        return parse(token).getSubject(); // il subject è l'email
    }

    public boolean isValid(String token) { // controlla firma e scadenza
        try { // se parse() non lancia eccezioni, il token è valido
            parse(token); // verifica firma e scadenza
            return true; // token valido
        } catch (JwtException | IllegalArgumentException e) { // firma errata, scaduto, malformato o vuoto
            return false; // token non valido
        }
    }

    private Claims parse(String token) { // verifica il token e ne restituisce il contenuto
        return Jwts.parser() // crea il parser
                .verifyWith(key) // verifica la firma con la nostra chiave
                .build() // costruisce il parser
                .parseSignedClaims(token) // legge il token firmato; lancia eccezione se non valido
                .getPayload(); // restituisce il contenuto (claims)
    }
}