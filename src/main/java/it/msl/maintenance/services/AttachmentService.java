package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.AttachmentResponse; // dati in uscita
import it.msl.maintenance.entities.Attachment; // entity
import it.msl.maintenance.entities.User; // utente
import it.msl.maintenance.entities.WorkOrder; // ordine
import it.msl.maintenance.enums.Role; // ruoli
import it.msl.maintenance.enums.WorkOrderStatus; // stati
import it.msl.maintenance.repositories.AttachmentRepository; // accesso agli allegati
import it.msl.maintenance.repositories.UserRepository; // accesso agli utenti
import it.msl.maintenance.repositories.WorkOrderRepository; // accesso agli ordini
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.multipart.MultipartFile; // file ricevuto
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.List; // lista
import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class AttachmentService { // logica sugli allegati

    private final AttachmentRepository attachmentRepository; // accesso agli allegati
    private final WorkOrderRepository workOrderRepository; // accesso agli ordini
    private final UserRepository userRepository; // accesso agli utenti
    private final StorageService storageService; // archiviazione su Cloudinary

    public AttachmentService(AttachmentRepository attachmentRepository, WorkOrderRepository workOrderRepository,
                             UserRepository userRepository, StorageService storageService) { // Spring inietta le dipendenze
        this.attachmentRepository = attachmentRepository; // salva il repository degli allegati
        this.workOrderRepository = workOrderRepository; // salva il repository degli ordini
        this.userRepository = userRepository; // salva il repository degli utenti
        this.storageService = storageService; // salva il servizio di archiviazione
    }

    public List<AttachmentResponse> findByOrder(UUID orderId, String email) { // allegati di un ordine
        WorkOrder order = getVisibleOrder(orderId, getUser(email)); // ordine, con controllo di visibilità
        return attachmentRepository.findByWorkOrderIdOrderByUploadedAtDesc(order.getId()).stream() // allegati dal più recente
                .map(AttachmentResponse::from) // converte in DTO
                .toList(); // raccoglie in una lista
    }

    @Transactional // transazione di scrittura
    public AttachmentResponse upload(UUID orderId, MultipartFile file, String email) { // carica un allegato
        User me = getUser(email); // chi carica
        WorkOrder order = getVisibleOrder(orderId, me); // ordine, con controllo di visibilità
        if (order.getStatus() == WorkOrderStatus.CHIUSO) { // un ordine chiuso è definitivo
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un ordine chiuso non accetta nuovi allegati"); // 409
        }
        StorageService.StoredFile stored = storageService.upload(file, "maintenance/orders/" + orderId, null, false); // carica su Cloudinary (immagini e PDF)
        try { // se il salvataggio nel database fallisce non deve restare un file orfano
            Attachment attachment = new Attachment(); // nuovo allegato
            attachment.setWorkOrder(order); // ordine
            attachment.setUploadedBy(me); // chi l'ha caricato (l'utente autenticato)
            attachment.setUrl(stored.url()); // indirizzo https del file
            attachment.setPublicId(stored.publicId()); // id su Cloudinary
            attachment.setOriginalName(file.getOriginalFilename()); // nome originale
            attachment.setFileType(file.getContentType()); // tipo del file
            return AttachmentResponse.from(attachmentRepository.save(attachment)); // salva e restituisce il DTO
        } catch (RuntimeException e) { // errore nel database
            storageService.delete(stored.publicId()); // toglie il file appena caricato
            throw e; // rilancia l'errore originale
        }
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id, String email) { // cancella un allegato
        User me = getUser(email); // chi cancella
        Attachment attachment = attachmentRepository.findWithDetailsById(id) // cerca l'allegato con le relazioni
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Allegato non trovato")); // 404
        boolean staff = me.getRole() != Role.TECNICO; // ADMIN o MANAGER
        boolean owner = attachment.getUploadedBy().getId().equals(me.getId()); // l'ha caricato lui?
        if (!staff && !owner) { // un tecnico cancella solo i propri allegati
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Puoi cancellare solo i tuoi allegati"); // 403
        }
        attachmentRepository.delete(attachment); // cancella dal database
        storageService.delete(attachment.getPublicId()); // cancella anche da Cloudinary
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
