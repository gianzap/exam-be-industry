package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.CommentRequest; // dati in ingresso
import it.msl.maintenance.dtos.CommentResponse; // dati in uscita
import it.msl.maintenance.entities.Comment; // entity
import it.msl.maintenance.entities.User; // utente
import it.msl.maintenance.entities.WorkOrder; // ordine
import it.msl.maintenance.enums.Role; // ruoli
import it.msl.maintenance.enums.WorkOrderStatus; // stati
import it.msl.maintenance.repositories.CommentRepository; // accesso ai commenti
import it.msl.maintenance.repositories.UserRepository; // accesso agli utenti
import it.msl.maintenance.repositories.WorkOrderRepository; // accesso agli ordini
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class CommentService { // logica sui commenti

    private final CommentRepository commentRepository; // accesso ai commenti
    private final WorkOrderRepository workOrderRepository; // accesso agli ordini
    private final UserRepository userRepository; // accesso agli utenti

    public CommentService(CommentRepository commentRepository, WorkOrderRepository workOrderRepository,
                          UserRepository userRepository) { // Spring inietta i repository
        this.commentRepository = commentRepository; // salva il repository dei commenti
        this.workOrderRepository = workOrderRepository; // salva il repository degli ordini
        this.userRepository = userRepository; // salva il repository degli utenti
    }

    public List<CommentResponse> findByOrder(UUID orderId, String email) { // commenti di un ordine
        WorkOrder order = getVisibleOrder(orderId, getUser(email)); // ordine, con controllo di visibilità
        return commentRepository.findByWorkOrderIdOrderByCreatedAtAsc(order.getId()).stream() // commenti in ordine di data
                .map(CommentResponse::from) // converte in DTO
                .toList(); // raccoglie in una lista
    }

    @Transactional // transazione di scrittura
    public CommentResponse create(UUID orderId, CommentRequest request, String email) { // scrive un commento
        User me = getUser(email); // chi scrive
        WorkOrder order = getVisibleOrder(orderId, me); // ordine, con controllo di visibilità
        if (order.getStatus() == WorkOrderStatus.CHIUSO) { // un ordine chiuso non si discute più
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un ordine chiuso non può essere commentato"); // 409
        }
        Comment comment = new Comment(); // nuovo commento
        comment.setWorkOrder(order); // ordine
        comment.setAuthor(me); // l'autore è l'utente autenticato (non lo decide il client)
        comment.setBody(request.body().trim()); // testo senza spazi ai bordi
        return CommentResponse.from(commentRepository.save(comment)); // salva e restituisce il DTO
    }

    private WorkOrder getVisibleOrder(UUID orderId, User me) { // cerca l'ordine e controlla che l'utente possa vederlo
        WorkOrder order = workOrderRepository.findById(orderId) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato")); // 404
        if (me.getRole() == Role.TECNICO) { // il tecnico vede solo i suoi ordini
            boolean created = order.getCreatedBy().getId().equals(me.getId()); // l'ho creato io?
            boolean assigned = order.getAssignedTo() != null && order.getAssignedTo().getId().equals(me.getId()); // è assegnato a me?
            if (!created && !assigned) { // né l'uno né l'altro
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Non hai accesso a questo ordine"); // 403
            }
        }
        return order; // ordine visibile
    }

    private User getUser(String email) { // cerca l'utente autenticato
        return userRepository.findByEmail(email) // cerca per email
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utente non valido")); // 401
    }
}
