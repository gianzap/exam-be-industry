package it.msl.maintenance.config; // package di configurazione

import it.msl.maintenance.security.JwtAuthFilter; // il nostro filtro JWT
import org.springframework.context.annotation.Bean; // metodo che crea un bean
import org.springframework.context.annotation.Configuration; // classe di configurazione
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // abilita @PreAuthorize
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // costruttore delle regole
import org.springframework.security.config.http.SessionCreationPolicy; // politica delle sessioni
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // algoritmo BCrypt
import org.springframework.security.crypto.password.PasswordEncoder; // interfaccia encoder
import org.springframework.security.web.SecurityFilterChain; // catena di filtri di sicurezza
import org.springframework.security.web.authentication.HttpStatusEntryPoint; // risponde con un codice fisso
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // filtro di riferimento per l'ordine

@Configuration // classe di configurazione Spring
@EnableMethodSecurity // permette @PreAuthorize sui metodi (controlli per ruolo)
public class SecurityConfig { // regole di sicurezza dell'applicazione

    private final JwtAuthFilter jwtAuthFilter; // il filtro da inserire nella catena

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) { // Spring inietta il filtro
        this.jwtAuthFilter = jwtAuthFilter; // salva il filtro
    }

    @Bean // Spring costruisce e usa questa catena di filtri
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception { // definisce le regole HTTP
        http
                .csrf(csrf -> csrf.disable()) // CSRF serve per le sessioni con cookie: con JWT stateless si disattiva
                .formLogin(form -> form.disable()) // niente pagina di login HTML
                .httpBasic(basic -> basic.disable()) // niente autenticazione Basic
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // il server non conserva sessioni
                .authorizeHttpRequests(auth -> auth // regole di accesso per URL
                        .requestMatchers("/api/auth/**", "/hello").permitAll() // registrazione, login e hello sono pubblici
                        .anyRequest().authenticated()) // tutto il resto richiede un token valido
                .exceptionHandling(ex -> ex.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))) // senza token: 401 invece di 403
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class); // il nostro filtro gira prima di quello standard
        return http.build(); // costruisce la catena
    }

    @Bean // un solo PasswordEncoder per tutta l'applicazione
    public PasswordEncoder passwordEncoder() { // encoder per le password
        return new BCryptPasswordEncoder(); // BCrypt: hash lento con salt casuale
    }
}