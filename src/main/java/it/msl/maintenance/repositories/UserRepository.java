package it.msl.maintenance.repositories;

import it.msl.maintenance.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

//gestisce l'entity User la cui PK è UUID
public interface UserRepository extends JpaRepository<User, UUID> {

    //spring legge il nome del metodo e genera query select....
    Optional<User> findByEmail(String email);//optional evita null se non esiste

    //genera SELECT COUNT(*) > 0 FROM users
    Boolean existsByEmail(String email); //vero se l'email è gia registrata(evita i duplicati)
}
