package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.SparePartRequest; // dati in ingresso
import it.msl.maintenance.dtos.SparePartResponse; // dati in uscita
import it.msl.maintenance.entities.SparePart; // entity
import it.msl.maintenance.repositories.PartUsageRepository; // per controllare gli utilizzi
import it.msl.maintenance.repositories.SparePartRepository; // accesso ai ricambi
import org.springframework.data.domain.Pageable; // richiesta di pagina
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class SparePartService { // logica sui ricambi

    private final SparePartRepository sparePartRepository; // accesso ai ricambi
    private final PartUsageRepository partUsageRepository; // accesso agli utilizzi

    public SparePartService(SparePartRepository sparePartRepository, PartUsageRepository partUsageRepository) { // inietta i repository
        this.sparePartRepository = sparePartRepository; // salva il repository dei ricambi
        this.partUsageRepository = partUsageRepository; // salva il repository degli utilizzi
    }

    public PageResponse<SparePartResponse> findAll(String q, Boolean belowMinStock, Pageable pageable) { // elenco con filtri opzionali
        Specification<SparePart> spec = (root, query, cb) -> cb.conjunction(); // nessun filtro di partenza
        if (q != null && !q.isBlank()) { // ricerca libera su codice e nome
            String like = "%" + q.trim().toLowerCase() + "%"; // schema di ricerca parziale
            spec = spec.and((root, query, cb) -> cb.or( // o il codice o il nome
                    cb.like(cb.lower(root.get("code")), like), // codice contiene il testo
                    cb.like(cb.lower(root.get("name")), like))); // nome contiene il testo
        }
        if (Boolean.TRUE.equals(belowMinStock)) { // solo i ricambi sotto scorta
            spec = spec.and((root, query, cb) -> cb.lessThan( // giacenza < scorta minima: confronto tra due colonne
                    root.<Integer>get("stockQuantity"), root.<Integer>get("minStock")));
        }
        return PageResponse.from(sparePartRepository.findAll(spec, pageable).map(SparePartResponse::from)); // query e conversione in DTO
    }

    public SparePartResponse findById(UUID id) { // un solo ricambio
        return SparePartResponse.from(getEntity(id)); // cerca e converte
    }

    @Transactional // transazione di scrittura
    public SparePartResponse create(SparePartRequest request) { // crea un ricambio
        String code = normalizeCode(request.code()); // codice in maiuscolo
        if (sparePartRepository.existsByCode(code)) { // codice già usato?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già un ricambio con questo codice"); // 409
        }
        SparePart part = new SparePart(); // nuova entity
        apply(part, request, code); // copia i dati
        return SparePartResponse.from(sparePartRepository.save(part)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public SparePartResponse update(UUID id, SparePartRequest request) { // modifica un ricambio
        SparePart part = getEntity(id); // lo cerca (404 se non esiste)
        String code = normalizeCode(request.code()); // codice in maiuscolo
        if (sparePartRepository.existsByCodeAndIdNot(code, id)) { // codice di un altro ricambio?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già un ricambio con questo codice"); // 409
        }
        apply(part, request, code); // copia i nuovi dati
        return SparePartResponse.from(sparePartRepository.save(part)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id) { // elimina un ricambio
        SparePart part = getEntity(id); // lo cerca (404 se non esiste)
        if (partUsageRepository.existsBySparePartId(id)) { // è stato usato in qualche intervento?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Il ricambio è stato usato in interventi: non può essere eliminato"); // 409
        }
        sparePartRepository.delete(part); // elimina
    }

    private SparePart getEntity(UUID id) { // cerca un ricambio o lancia 404
        return sparePartRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ricambio non trovato")); // 404
    }

    private String normalizeCode(String code) { // uniforma i codici
        return code.trim().toUpperCase(); // toglie spazi e mette in maiuscolo
    }

    private void apply(SparePart part, SparePartRequest r, String code) { // copia i dati dal DTO all'entity
        part.setCode(code); // codice normalizzato
        part.setName(r.name().trim()); // nome
        part.setStockQuantity(r.stockQuantity()); // giacenza
        part.setMinStock(r.minStock()); // scorta minima
        part.setUnitCost(r.unitCost()); // costo unitario
    }
}