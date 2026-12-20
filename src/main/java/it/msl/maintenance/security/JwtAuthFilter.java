package it.msl.maintenance.security; // package della sicurezza

import it.msl.maintenance.repositories.UserRepository; // per ricaricare l'utente dal database
import jakarta.servlet.FilterChain; // catena dei filtri: serve per passare alla richiesta successiva
import jakarta.servlet.ServletException; // eccezione servlet
import jakarta.servlet.http.HttpServletRequest; // la richiesta HTTP in arrivo
import jakarta.servlet.http.HttpServletResponse; // la risposta HTTP
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // oggetto che rappresenta un utente autenticato
import org.springframework.security.core.authority.SimpleGrantedAuthority; // un permesso/ruolo
import org.springframework.security.core.context.SecurityContextHolder; // dove Spring tiene l'utente autenticato della richiesta
import org.springframework.stereotype.Component; // bean gestito da Spring
import org.springframework.web.filter.OncePerRequestFilter; // filtro eseguito una sola volta per richiesta

import java.io.IOException; // eccezione di input/output
import java.util.List; // lista

@Component // Spring crea l'istanza del filtro
public class JwtAuthFilter extends OncePerRequestFilter { // filtro che legge il token JWT

    private final JwtService jwtService; // verifica i token
    private final UserRepository userRepository; // legge gli utenti

    public JwtAuthFilter(JwtService jwtService, UserRepository userRepository) { // Spring inietta le dipendenze
        this.jwtService = jwtService; // salva il servizio JWT
        this.userRepository = userRepository; // salva il repository
    }

    @Override // sostituisce il metodo della classe padre
    protected void doFilterInternal(HttpServletRequest request, // richiesta in arrivo
                                    HttpServletResponse response, // risposta
                                    FilterChain filterChain) throws ServletException, IOException { // catena
        String header = request.getHeader("Authorization"); // legge l'header Authorization
        if (header != null && header.startsWith("Bearer ")) { // c'è un token nel formato "Bearer xxx"?
            String token = header.substring(7); // toglie "Bearer " (7 caratteri) e tiene il token
            if (jwtService.isValid(token)) { // firma e scadenza corrette?
                String email = jwtService.extractEmail(token); // legge l'email dal token
                userRepository.findByEmail(email).ifPresent(user -> { // ricarica l'utente: se è stato cancellato, il token non vale più
                    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken( // crea l'utente autenticato
                            user.getEmail(), // identità (principal)
                            null, // nessuna credenziale: il token ha già provato chi è
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())) // ruolo preso dal database, con prefisso ROLE_
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication); // registra l'utente per questa richiesta
                });
            }
        }
        filterChain.doFilter(request, response); // passa alla richiesta successiva (obbligatorio)
    }
}