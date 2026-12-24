package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.AreaRequest; // dati in ingresso
import it.msl.maintenance.dtos.AreaResponse; // dati in uscita
import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.entities.Area; // entity
import it.msl.maintenance.entities.Plant; // entity dello stabilimento
import it.msl.maintenance.repositories.AreaRepository; // accesso alle aree
import it.msl.maintenance.repositories.AssetRepository; // per controllare le macchine collegate
import it.msl.maintenance.repositories.PlantRepository; // accesso agli stabilimenti
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // richiesta di pagina
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class AreaService { // logica sulle aree

    private final AreaRepository areaRepository; // accesso alle aree
    private final PlantRepository plantRepository; // accesso agli stabilimenti
    private final AssetRepository assetRepository; // accesso alle macchine

    public AreaService(AreaRepository areaRepository, PlantRepository plantRepository, AssetRepository assetRepository) { // inietta i repository
        this.areaRepository = areaRepository; // salva il repository delle aree
        this.plantRepository = plantRepository; // salva il repository degli stabilimenti
        this.assetRepository = assetRepository; // salva il repository delle macchine
    }

    public PageResponse<AreaResponse> findAll(UUID plantId, String name, Pageable pageable) { // elenco con filtri opzionali
        Specification<Area> spec = (root, query, cb) -> cb.conjunction(); // punto di partenza: condizione sempre vera (nessun filtro)
        if (plantId != null) { // filtro per stabilimento richiesto?
            spec = spec.and((root, query, cb) -> cb.equal(root.get("plant").get("id"), plantId)); // aggiunge: plant.id = :plantId
        }
        if (name != null && !name.isBlank()) { // filtro per nome richiesto?
            String like = "%" + name.trim().toLowerCase() + "%"; // schema di ricerca parziale
            spec = spec.and((root, query, cb) -> cb.like(cb.lower(root.get("name")), like)); // aggiunge: LOWER(name) LIKE :like
        }
        Page<Area> page = areaRepository.findAll(spec, pageable); // esegue la query filtrata e paginata
        return PageResponse.from(page.map(AreaResponse::from)); // converte ogni entity in DTO
    }

    public AreaResponse findById(UUID id) { // una sola area
        return AreaResponse.from(getEntity(id)); // cerca e converte
    }

    @Transactional // transazione di scrittura
    public AreaResponse create(AreaRequest request) { // crea un'area
        Plant plant = getPlant(request.plantId()); // lo stabilimento deve esistere
        String name = request.name().trim(); // toglie spazi ai bordi
        if (areaRepository.existsByPlantIdAndNameIgnoreCase(plant.getId(), name)) { // nome già usato nello stabilimento?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già un'area con questo nome nello stabilimento"); // 409
        }
        Area area = new Area(); // nuova entity
        apply(area, request, name, plant); // copia i dati
        return AreaResponse.from(areaRepository.save(area)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public AreaResponse update(UUID id, AreaRequest request) { // modifica un'area
        Area area = getEntity(id); // la cerca (404 se non esiste)
        Plant plant = getPlant(request.plantId()); // lo stabilimento deve esistere
        String name = request.name().trim(); // toglie spazi ai bordi
        if (areaRepository.existsByPlantIdAndNameIgnoreCaseAndIdNot(plant.getId(), name, id)) { // nome di un'altra area?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già un'area con questo nome nello stabilimento"); // 409
        }
        apply(area, request, name, plant); // copia i nuovi dati
        return AreaResponse.from(areaRepository.save(area)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id) { // elimina un'area
        Area area = getEntity(id); // la cerca (404 se non esiste)
        if (assetRepository.existsByAreaId(id)) { // contiene macchine?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "L'area contiene macchine: spostale o eliminale prima"); // 409
        }
        areaRepository.delete(area); // elimina
    }

    private Area getEntity(UUID id) { // cerca un'area o lancia 404
        return areaRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Area non trovata")); // 404
    }

    private Plant getPlant(UUID plantId) { // cerca uno stabilimento o lancia 404
        return plantRepository.findById(plantId) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stabilimento non trovato")); // 404
    }

    private void apply(Area area, AreaRequest request, String name, Plant plant) { // copia i dati dal DTO all'entity
        area.setName(name); // nome già pulito
        area.setDescription(request.description()); // descrizione
        area.setPlant(plant); // stabilimento
    }
}