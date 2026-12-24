package it.msl.maintenance.services; // package dei service

import it.msl.maintenance.dtos.AssetRequest; // dati in ingresso
import it.msl.maintenance.dtos.AssetResponse; // dati in uscita
import it.msl.maintenance.dtos.PageResponse; // risposta paginata
import it.msl.maintenance.entities.*; // entity (Asset, Area, sottotipi)
import it.msl.maintenance.enums.AssetStatus; // stato
import it.msl.maintenance.enums.AssetType; // tipo
import it.msl.maintenance.repositories.AreaRepository; // accesso alle aree
import it.msl.maintenance.repositories.AssetRepository; // accesso alle macchine
import it.msl.maintenance.repositories.WorkOrderRepository; // per controllare gli ordini collegati
import org.springframework.data.domain.Pageable; // richiesta di pagina
import org.springframework.data.jpa.domain.Specification; // filtro dinamico
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.stereotype.Service; // bean service
import org.springframework.transaction.annotation.Transactional; // transazioni
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.util.UUID; // tipo dell'id

@Service // bean gestito da Spring
@Transactional(readOnly = true) // di default sola lettura
public class AssetService { // logica sulle macchine

    private final AssetRepository assetRepository; // accesso alle macchine
    private final AreaRepository areaRepository; // accesso alle aree
    private final WorkOrderRepository workOrderRepository; // accesso agli ordini

    public AssetService(AssetRepository assetRepository, AreaRepository areaRepository, WorkOrderRepository workOrderRepository) { // inietta i repository
        this.assetRepository = assetRepository; // salva il repository delle macchine
        this.areaRepository = areaRepository; // salva il repository delle aree
        this.workOrderRepository = workOrderRepository; // salva il repository degli ordini
    }

    public PageResponse<AssetResponse> findAll(UUID areaId, UUID plantId, AssetType type, AssetStatus status, String q, Pageable pageable) { // elenco con filtri opzionali
        Specification<Asset> spec = (root, query, cb) -> cb.conjunction(); // nessun filtro di partenza
        if (areaId != null) { // filtro per area
            spec = spec.and((root, query, cb) -> cb.equal(root.get("area").get("id"), areaId)); // area.id = :areaId
        }
        if (plantId != null) { // filtro per stabilimento (attraversa area -> plant)
            spec = spec.and((root, query, cb) -> cb.equal(root.get("area").get("plant").get("id"), plantId)); // area.plant.id = :plantId
        }
        if (type != null) { // filtro per tipo di macchina
            Class<? extends Asset> typeClass = classOf(type); // classe Java corrispondente al tipo
            spec = spec.and((root, query, cb) -> cb.equal(root.type(), typeClass)); // filtra sul sottotipo (colonna discriminante implicita)
        }
        if (status != null) { // filtro per stato
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status)); // status = :status
        }
        if (q != null && !q.isBlank()) { // ricerca libera su nome o codice
            String like = "%" + q.trim().toLowerCase() + "%"; // schema di ricerca parziale
            spec = spec.and((root, query, cb) -> cb.or( // o il nome o il codice
                    cb.like(cb.lower(root.get("name")), like), // nome contiene il testo
                    cb.like(cb.lower(root.get("code")), like))); // codice contiene il testo
        }
        return PageResponse.from(assetRepository.findAll(spec, pageable).map(AssetResponse::from)); // query paginata e conversione in DTO
    }

    public AssetResponse findById(UUID id) { // una sola macchina
        return AssetResponse.from(getEntity(id)); // cerca e converte
    }

    @Transactional // transazione di scrittura
    public AssetResponse create(AssetRequest request) { // crea una macchina
        String code = normalizeCode(request.code()); // codice in maiuscolo e senza spazi ai bordi
        if (assetRepository.existsByCode(code)) { // codice già usato?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già una macchina con questo codice"); // 409
        }
        Asset asset = switch (request.type()) { // sceglie la sottoclasse in base al tipo
            case PLC -> new PlcAsset(); // crea un PLC
            case ROBOT -> new RobotAsset(); // crea un robot
            case DRIVE -> new DriveAsset(); // crea un inverter
        };
        apply(asset, request, code, getArea(request.areaId())); // copia i dati
        return AssetResponse.from(assetRepository.save(asset)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public AssetResponse update(UUID id, AssetRequest request) { // modifica una macchina
        Asset asset = getEntity(id); // la cerca (404 se non esiste)
        if (AssetType.of(asset) != request.type()) { // si tenta di cambiare tipo?
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Il tipo di macchina non può essere modificato"); // 400
        }
        String code = normalizeCode(request.code()); // normalizza il codice
        if (assetRepository.existsByCodeAndIdNot(code, id)) { // codice di un'altra macchina?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esiste già una macchina con questo codice"); // 409
        }
        apply(asset, request, code, getArea(request.areaId())); // copia i nuovi dati
        return AssetResponse.from(assetRepository.save(asset)); // salva e restituisce il DTO
    }

    @Transactional // transazione di scrittura
    public void delete(UUID id) { // elimina una macchina
        Asset asset = getEntity(id); // la cerca (404 se non esiste)
        if (workOrderRepository.existsByAssetId(id)) { // ha ordini di lavoro?
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La macchina ha ordini di lavoro: non può essere eliminata"); // 409
        }
        assetRepository.delete(asset); // elimina
    }

    private Asset getEntity(UUID id) { // cerca una macchina o lancia 404
        return assetRepository.findById(id) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Macchina non trovata")); // 404
    }

    private Area getArea(UUID areaId) { // cerca un'area o lancia 404
        return areaRepository.findById(areaId) // cerca per id
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Area non trovata")); // 404
    }

    private String normalizeCode(String code) { // uniforma i codici ("plc-001 " diventa "PLC-001")
        return code.trim().toUpperCase(); // toglie spazi e mette in maiuscolo
    }

    private Class<? extends Asset> classOf(AssetType type) { // collega il tipo enum alla classe Java
        return switch (type) { // sceglie in base al tipo
            case PLC -> PlcAsset.class; // classe dei PLC
            case ROBOT -> RobotAsset.class; // classe dei robot
            case DRIVE -> DriveAsset.class; // classe degli inverter
        };
    }

    private void apply(Asset asset, AssetRequest request, String code, Area area) { // copia i dati dal DTO all'entity
        asset.setCode(code); // codice normalizzato
        asset.setName(request.name().trim()); // nome
        asset.setManufacturer(request.manufacturer()); // costruttore
        asset.setModel(request.model()); // modello
        asset.setSerialNumber(request.serialNumber()); // numero di serie
        asset.setInstallDate(request.installDate()); // data di installazione
        asset.setStatus(request.status()); // stato
        asset.setArea(area); // area
        if (asset instanceof PlcAsset plc) { // campi specifici dei PLC
            plc.setFirmwareVersion(request.firmwareVersion()); // firmware
            plc.setProgramName(request.programName()); // programma
        } else if (asset instanceof RobotAsset robot) { // campi specifici dei robot
            robot.setAxes(request.axes()); // assi
            robot.setPayloadKg(request.payloadKg()); // portata
        } else if (asset instanceof DriveAsset drive) { // campi specifici degli inverter
            drive.setPowerKw(request.powerKw()); // potenza
            drive.setRatedCurrentA(request.ratedCurrentA()); // corrente
        }
    }
}