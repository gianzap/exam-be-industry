package it.msl.maintenance.entities;


import it.msl.maintenance.enums.Role;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity //classe mappata su tabella
@Table(name = "users") //user è riservata in postgreSQL
public class User {

    @Id //PK
    @GeneratedValue(strategy =  GenerationType.UUID)//viene generato da Hiberrnate
    private UUID id; //identificatore univoco della riga

    @Column(nullable = false, unique = true) //obbligatoria e con valore univoco
    private String email; //email usata anche per il login

    @Column(nullable = false)
    private String password; //password salvata come hash BCrypt

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String surname;

    private String phone;

    private String profileImageUrl;

    @Column(nullable = false,updatable = false) //obbligatoria e non modificabile
    private LocalDateTime registeredAt;

    @Enumerated(EnumType.STRING) //salva il nome enum come testo
    @Column(nullable = false)
    private Role role;

    @PrePersist //esegui questo metodo prima di inserire la riga nel db
    void onCreate(){
        this.registeredAt =LocalDateTime.now();
    }
}
