package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.WorkOrderRequest; // dati in ingresso
import it.msl.maintenance.dtos.WorkOrderResponse; // dati in uscita
import it.msl.maintenance.entities.*; // entity
import it.msl.maintenance.enums.*; // enum
import it.msl.maintenance.repositories.AssetRepository; // accesso alle macchine
import it.msl.maintenance.repositories.UserRepository; // accesso agli utenti
import it.msl.maintenance.repositories.WorkOrderRepository; // accesso agli ordini
import jakarta.persistence.criteria.JoinType; // tipo di join
import org.springframework.data.domain.Pageable; // richiesta di pagina
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.time.LocalDate; // data
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class WorkOrderService { // logica sugli ordini di lavoro

    private final WorkOrderRepository workOrderRepository; // accesso agli ordini
    private final AssetRepository assetRepository; // accesso alle macchine
    private final UserRepository userRepository; // accesso agli utenti

    public WorkOrderService(WorkOrderRepository workOrderRepository, AssetRepository assetRepository, UserRepository userRepository) { // inietta i repository
        this.workOrderRepository = workOrderRepository; // salva il repository degli ordini
        this.assetRepository = assetRepository; // salva il repository delle macchine
        this.userRepository = userRepository; // salva il repository degli utenti
    }

    public PageResponse<WorkOrderResponse> findAll(WorkOrderStatus status, Priority priority, WorkOrderType type, // filtri
                                                   UUID assetId, UUID assignedToId, LocalDate from, LocalDate to, // altri filtri
                                                   String q, String email, Pageable pageable) { // ricerca, utente, pagina
        User me = getUser(email); // chi sta chiedendo
        Specification<WorkOrder> spec = (root, query, cb) -> cb.conjunction(); // nessun filtro di partenza
        if (me.getRole() == Role.TECNICO) { // il tecnico vede solo i suoi ordini
            UUID myId = me.getId(); // il mio id
            spec = spec.and((root, query, cb) -> cb.or( // assegnati a me OPPURE creati da me
                    cb.equal(root.join("assignedTo", JoinType.LEFT).get("id"), myId), // LEFT JOIN: gli ordini senza assegnatario non spariscono
                    cb.equal(root.join("createdBy", JoinType.LEFT).get("id"), myId))); // creati da me
        }
        if (status != null) { // filtro per stato
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status)); // status = :status
        }
        if (priority != null) { // filtro per priorità
            spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority)); // priority = :priority
        }
        if (type != null) { // filtro per tipo
            Class<? extends WorkOrder> typeClass = classOf(type); // classe corrispondente
            spec = spec.and((root, query, cb) -> cb.equal(root.type(), typeClass)); // filtra sul sottotipo
        }
        if (assetId != null) { // filtro per macchina
            spec = spec.and((root, query, cb) -> cb.equal(root.get("asset").get("id"), assetId)); // asset.id = :assetId
        }
        if (assignedToId != null) { // filtro per tecnico assegnato
            spec = spec.and((root, query, cb) -> cb.equal(root.get("assignedTo").get("id"), assignedToId)); // assignedTo.id = :id
        }
        if (from != null) { // creati da questa data
            LocalDateTime start = from.atStartOfDay(); // mezzanotte del giorno iniziale
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.<LocalDateTime>get("createdAt"), start)); // createdAt >= start
        }
        if (to != null) { // creati fino a questa data inclusa
            LocalDateTime end = to.plusDays(1).atStartOfDay(); // mezzanotte del giorno dopo
            spec = spec.and((root, query, cb) -> cb.lessThan(root.<LocalDateTime>get("createdAt"), end)); // createdAt < end
        }
        if (q != null && !q.isBlank()) { // ricerca libera sul titolo
            String like = "%" + q.trim().toLowerCase() + "%"; // schema di ricerca parziale
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("title")), like)); // titolo contiene il testo
        }
        return PageResponse.from(workOrderRepository.findAll(spec, pageable).map(WorkOrderResponse::from)); // query e conversione in DTO
    }

    public WorkOrderResponse findById(UUID id, String email) { // un solo ordine
        WorkOrder order = getEntity(id); // lo cerca (404 se non esiste)
        assertCanView(order, getUser(email)); // controlla che l'utente possa vederlo
        return WorkOrderResponse.from(order); // converte in DTO
    }

    @Transactional // transazione di scrittura
    public WorkOrderResponse create(WorkOrderRequest request, String email) { // crea un ordine
        User me = getUser(email); // chi lo crea
        if (me.getRole() == Role.TECNICO && request.type() != WorkOrderType.CORRECTIVE) { // il tecnico può aprire solo correttivi
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "I tecnici possono aprire solo ordini correttivi"); // 403
        }
        validateSpecific(request); // controlla i campi richiesti dal tipo
        Asset asset = getAsset(request.assetId()); // la macchina deve esistere
        WorkOrder order = switch (request.type()) { // sceglie la sottoclasse
            case CORRECTIVE -> new CorrectiveOrder(); // correttivo
            case PREVENTIVE -> new PreventiveOrder(); // preventivo
            case IMPROVEMENT -> new ImprovementOrder(); // miglioria
        };
        order.setCreatedBy(me); // il creatore è l'utente autenticato (non lo decide il client)
        order.setStatus(WorkOrderStatus.APERTO); // ogni ordine parte APERTO
        apply(order, request, asset); // copia i dati
        return WorkOrderResponse.from(workOrderRepository.save(order)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public WorkOrderResponse update(UUID id, WorkOrderRequest request) { // modifica un ordine
        WorkOrder order = getEntity(id); // lo cerca (404 se non esiste)
        if (order.getStatus() == WorkOrderStatus.CHIUSO) { // un ordine chiuso è definitivo
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Un ordine chiuso non può essere modificato"); // 409
        }
        if (WorkOrderType.of(order) != request.type()) { // si tenta di cambiare tipo?
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il tipo di ordine non può essere modificato"); // 400
        }
        validateSpecific(request); // controlla i campi richiesti dal tipo
        apply(order, request, getAsset(request.assetId())); // copia i nuovi dati
        return WorkOrderResponse.from(workOrderRepository.save(order)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id) { // elimina un ordine
        workOrderRepository.delete(getEntity(id)); // cerca ed elimina (se ha interventi collegati il database risponde 409 tramite l'handler)
    }

    private void validateSpecific(WorkOrderRequest r) { // regole che dipendono dal tipo
        if (r.type() == WorkOrderType.PREVENTIVE && r.frequencyDays() == null) { // preventivo senza frequenza
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La frequenza in giorni è obbligatoria per i preventivi"); // 400
        }
        if (r.type() == WorkOrderType.IMPROVEMENT && (r.justification() == null || r.justification().isBlank())) { // miglioria senza motivazione
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La motivazione è obbligatoria per le migliorie"); // 400
        }
    }

    private void assertCanView(WorkOrder order, User me) { // controllo di proprietà
        if (me.getRole() != Role.TECNICO) { // ADMIN e MANAGER vedono tutto
            return; // ok
        }
        boolean created = order.getCreatedBy().getId().equals(me.getId()); // l'ho creato io?
        boolean assigned = order.getAssignedTo() != null && order.getAssignedTo().getId().equals(me.getId()); // è assegnato a me?
        if (!created && !assigned) { // né l'uno né l'altro
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Non hai accesso a questo ordine"); // 403
        }
    }

    private WorkOrder getEntity(UUID id) { // cerca un ordine o lancia 404
        return workOrderRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato")); // 404
    }

    private Asset getAsset(UUID id) { // cerca una macchina o lancia 404
        return assetRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Macchina non trovata")); // 404
    }

    private User getUser(String email) { // cerca l'utente autenticato
        return userRepository.findByEmail(email) // cerca per email
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utente non valido")); // 401
    }

    private Class<? extends WorkOrder> classOf(WorkOrderType type) { // collega il tipo enum alla classe Java
        return switch (type) { // sceglie in base al tipo
            case CORRECTIVE -> CorrectiveOrder.class; // correttivo
            case PREVENTIVE -> PreventiveOrder.class; // preventivo
            case IMPROVEMENT -> ImprovementOrder.class; // miglioria
        };
    }

    private void apply(WorkOrder order, WorkOrderRequest r, Asset asset) { // copia i dati dal DTO all'entity
        order.setTitle(r.title().trim()); // titolo
        order.setDescription(r.description()); // descrizione
        order.setPriority(r.priority()); // priorità
        order.setAsset(asset); // macchina
        if (order instanceof CorrectiveOrder c) { // campi del correttivo
            c.setFailureCause(r.failureCause()); // causa
            c.setDowntimeMinutes(r.downtimeMinutes()); // fermo
        } else if (order instanceof PreventiveOrder p) { // campi del preventivo
            p.setFrequencyDays(r.frequencyDays()); // frequenza
            p.setNextDueDate(r.nextDueDate()); // scadenza
        } else if (order instanceof ImprovementOrder i) { // campi della miglioria
            i.setEstimatedCost(r.estimatedCost()); // costo
            i.setJustification(r.justification()); // motivazione
        }
    }
}