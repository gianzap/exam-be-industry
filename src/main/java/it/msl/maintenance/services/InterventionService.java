package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.InterventionRequest; // dati in ingresso
import it.msl.maintenance.dtos.InterventionResponse; // dati in uscita
import it.msl.maintenance.dtos.PartUsageRequest; // ricambio in ingresso
import it.msl.maintenance.entities.*; // entity
import it.msl.maintenance.enums.Role; // ruoli
import it.msl.maintenance.enums.WorkOrderStatus; // stati
import it.msl.maintenance.repositories.*; // repository
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.*; // List, Map, TreeMap, ArrayList
import java.util.stream.Collectors; // raggruppamento

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class InterventionService { // logica sugli interventi

    private final InterventionRepository interventionRepository; // accesso agli interventi
    private final PartUsageRepository partUsageRepository; // accesso ai ricambi usati
    private final SparePartRepository sparePartRepository; // accesso ai ricambi
    private final WorkOrderRepository workOrderRepository; // accesso agli ordini
    private final UserRepository userRepository; // accesso agli utenti

    public InterventionService(InterventionRepository interventionRepository, PartUsageRepository partUsageRepository,
                               SparePartRepository sparePartRepository, WorkOrderRepository workOrderRepository,
                               UserRepository userRepository) { // Spring inietta i repository
        this.interventionRepository = interventionRepository; // salva il repository degli interventi
        this.partUsageRepository = partUsageRepository; // salva il repository dei ricambi usati
        this.sparePartRepository = sparePartRepository; // salva il repository dei ricambi
        this.workOrderRepository = workOrderRepository; // salva il repository degli ordini
        this.userRepository = userRepository; // salva il repository degli utenti
    }

    public List<InterventionResponse> findByOrder(UUID orderId, String email) { // interventi di un ordine
        User me = getUser(email); // chi chiede
        WorkOrder order = getOrder(orderId); // l'ordine (404 se non esiste)
        if (me.getRole() == Role.TECNICO && !isCreator(order, me) && !isAssignee(order, me)) { // il tecnico vede solo i suoi ordini
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Non hai accesso a questo ordine"); // 403
        }
        List<Intervention> interventions = interventionRepository.findByWorkOrderIdOrderByStartTimeAsc(orderId); // interventi dell'ordine
        if (interventions.isEmpty()) { // nessun intervento
            return List.of(); // lista vuota
        }
        List<UUID> ids = interventions.stream().map(Intervention::getId).toList(); // id degli interventi
        Map<UUID, List<PartUsage>> usagesByIntervention = partUsageRepository.findByInterventionIdIn(ids).stream() // tutti i ricambi con una query
                .collect(Collectors.groupingBy(u -> u.getIntervention().getId())); // raggruppati per intervento
        return interventions.stream() // per ogni intervento
                .map(i -> InterventionResponse.from(i, usagesByIntervention.getOrDefault(i.getId(), List.of()))) // costruisce il DTO
                .toList(); // raccoglie in una lista
    }

    @Transactional // transazione di scrittura: se qualcosa fallisce, annulla tutto
    public InterventionResponse create(UUID orderId, InterventionRequest request, String email) { // registra un intervento
        User me = getUser(email); // chi lo registra
        WorkOrder order = getOrder(orderId); // l'ordine (404 se non esiste)
        boolean staff = me.getRole() != Role.TECNICO; // ADMIN o MANAGER
        if (!staff && !isAssignee(order, me)) { // il tecnico deve essere quello assegnato
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo il tecnico assegnato può registrare interventi"); // 403
        }
        if (order.getStatus() != WorkOrderStatus.IN_LAVORAZIONE) { // si lavora solo su ordini in lavorazione
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Gli interventi si registrano solo su ordini in lavorazione"); // 409
        }
        if (!request.endTime().isAfter(request.startTime())) { // la fine deve seguire l'inizio
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La fine deve essere successiva all'inizio"); // 400
        }
        Map<UUID, Integer> requested = new TreeMap<>(); // ricambi richiesti, ordinati per id (stesso ordine di lock per tutti: evita i deadlock)
        if (request.parts() != null) { // se ci sono ricambi
            for (PartUsageRequest part : request.parts()) { // per ogni riga
                requested.merge(part.sparePartId(), part.quantity(), Integer::sum); // somma le righe dello stesso ricambio
            }
        }
        Intervention intervention = new Intervention(); // nuovo intervento
        intervention.setWorkOrder(order); // ordine
        intervention.setTechnician(me); // chi ha lavorato (l'utente autenticato)
        intervention.setStartTime(request.startTime()); // inizio
        intervention.setEndTime(request.endTime()); // fine
        intervention.setNotes(request.notes()); // note
        Intervention saved = interventionRepository.save(intervention); // salva l'intervento
        List<PartUsage> usages = new ArrayList<>(); // ricambi usati salvati
        for (Map.Entry<UUID, Integer> entry : requested.entrySet()) { // per ogni ricambio richiesto
            SparePart part = sparePartRepository.findByIdForUpdate(entry.getKey()) // lo cerca bloccando la riga
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ricambio non trovato")); // 404
            if (part.getStockQuantity() < entry.getValue()) { // giacenza insufficiente?
                throw new ResponseStatusException(HttpStatus.CONFLICT, // 409: la transazione viene annullata
                        "Giacenza insufficiente per " + part.getCode() + ": disponibili " + part.getStockQuantity()); // dice quanti ce ne sono
            }
            part.setStockQuantity(part.getStockQuantity() - entry.getValue()); // scarica il magazzino
            PartUsage usage = new PartUsage(); // riga di utilizzo
            usage.setIntervention(saved); // intervento
            usage.setSparePart(part); // ricambio
            usage.setQuantity(entry.getValue()); // quantità
            usages.add(partUsageRepository.save(usage)); // salva
        }
        return InterventionResponse.from(saved, usages); // restituisce il DTO
    }

    private boolean isAssignee(WorkOrder order, User user) { // l'utente è il tecnico assegnato?
        return order.getAssignedTo() != null && order.getAssignedTo().getId().equals(user.getId()); // confronta gli id
    }

    private boolean isCreator(WorkOrder order, User user) { // l'utente ha creato l'ordine?
        return order.getCreatedBy().getId().equals(user.getId()); // confronta gli id
    }

    private WorkOrder getOrder(UUID id) { // cerca un ordine o lancia 404
        return workOrderRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ordine non trovato")); // 404
    }

    private User getUser(String email) { // cerca l'utente autenticato
        return userRepository.findByEmail(email) // cerca per email
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utente non valido")); // 401
    }
}