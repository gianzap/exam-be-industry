package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.dtos.PlantRequest; // dati in ingresso
import it.msl.maintenance.dtos.PlantResponse; // dati in uscita
import it.msl.maintenance.entities.Plant; // entity
import it.msl.maintenance.repositories.AreaRepository; // per controllare le aree collegate
import it.msl.maintenance.repositories.PlantRepository; // accesso ai dati
import org.springframework.data.domain.Page; // pagina di risultati
import org.springframework.data.domain.Pageable; // richiesta di pagina
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // gestione delle transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default i metodi sono transazioni di sola lettura (più efficienti)
public class PlantService { // logica sugli stabilimenti

    private final PlantRepository plantRepository; // accesso agli stabilimenti
    private final AreaRepository areaRepository; // accesso alle aree

    public PlantService(PlantRepository plantRepository, AreaRepository areaRepository) { // Spring inietta i repository
        this.plantRepository = plantRepository; // salva il repository degli stabilimenti
        this.areaRepository = areaRepository; // salva il repository delle aree
    }

    public PageResponse<PlantResponse> findAll(String name, Pageable pageable) { // elenco paginato con filtro opzionale
        Page<Plant> page = (name == null || name.isBlank()) // se non c'è filtro
                ? plantRepository.findAll(pageable) // tutti gli stabilimenti
                : plantRepository.findByNameContainingIgnoreCase(name.trim(), pageable); // altrimenti filtra per nome
        return PageResponse.from(page.map(PlantResponse::from)); // converte ogni entity in DTO e impacchetta
    }

    public PlantResponse findById(UUID id) { // un solo stabilimento
        return PlantResponse.from(getEntity(id)); // cerca e converte
    }

    @Transactional // transazione di scrittura
    public PlantResponse create(PlantRequest request) { // crea uno stabilimento
        String name = request.name().trim(); // toglie spazi ai bordi
        if (plantRepository.existsByName(name)) { // nome già usato?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già uno stabilimento con questo nome"); // 409
        }
        Plant plant = new Plant(); // nuova entity
        apply(plant, request, name); // copia i dati dal DTO
        return PlantResponse.from(plantRepository.save(plant)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public PlantResponse update(UUID id, PlantRequest request) { // modifica uno stabilimento
        Plant plant = getEntity(id); // lo cerca (404 se non esiste)
        String name = request.name().trim(); // toglie spazi ai bordi
        if (plantRepository.existsByNameAndIdNot(name, id)) { // il nome è di un altro stabilimento?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già uno stabilimento con questo nome"); // 409
        }
        apply(plant, request, name); // copia i nuovi dati
        return PlantResponse.from(plantRepository.save(plant)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id) { // elimina uno stabilimento
        Plant plant = getEntity(id); // lo cerca (404 se non esiste)
        if (areaRepository.existsByPlantId(id)) { // ha aree collegate?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lo stabilimento ha aree associate: eliminale prima"); // 409
        }
        plantRepository.delete(plant); // elimina
    }

    private Plant getEntity(UUID id) { // metodo di supporto: cerca o lancia 404
        return plantRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Stabilimento non trovato")); // 404
    }

    private void apply(Plant plant, PlantRequest request, String name) { // copia i dati dal DTO all'entity
        plant.setName(name); // nome già pulito
        plant.setCity(request.city()); // città
        plant.setAddress(request.address()); // indirizzo
    }
}