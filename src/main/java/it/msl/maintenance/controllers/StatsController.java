package it.msl.maintenance.controllers; // package dei controller

import it.msl.maintenance.dtos.AssetFailuresRow; // riga guasti
import it.msl.maintenance.dtos.AssetMttrRow; // riga MTTR
import it.msl.maintenance.dtos.LowStockRow; // riga ricambi
import it.msl.maintenance.dtos.TechnicianHoursRow; // riga ore per tecnico
import it.msl.maintenance.dtos.TemperatureFailuresRow; // riga guasti per fascia di temperatura
import it.msl.maintenance.repositories.StatsRepository; // query di report
import org.springframework.format.annotation.DateTimeFormat; // formato delle date nei parametri
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.security.access.prepost.PreAuthorize; // controllo del ruolo
import org.springframework.web.bind.annotation.GetMapping; // GET
import org.springframework.web.bind.annotation.RequestMapping; // prefisso
import org.springframework.web.bind.annotation.RequestParam; // parametri della query string
import org.springframework.web.bind.annotation.RestController; // controller REST
import org.springframework.web.server.ResponseStatusException; // errore HTTP

import java.time.LocalDate; // data
import java.time.LocalDateTime; // data e ora
import java.util.List; // elenco

@RestController // controller REST
@RequestMapping("/api/stats") // prefisso degli endpoint di report
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')") // i report sono solo per ADMIN e MANAGER
public class StatsController { // endpoint di aggregazione

    private final StatsRepository stats; // query di report

    public StatsController(StatsRepository stats) { // inietta il repository
        this.stats = stats; // lo salva
    }

    @GetMapping("/hours-by-technician") // GET /api/stats/hours-by-technician?from=2026-01-01&to=2026-12-31
    public List<TechnicianHoursRow> hoursByTechnician(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, // inizio periodo (facoltativo)
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { // fine periodo inclusa (facoltativa)
        return stats.hoursByTechnician(start(from, to), end(to)); // ore per tecnico nel periodo
    }

    @GetMapping("/mttr-by-asset") // GET /api/stats/mttr-by-asset
    public List<AssetMttrRow> mttrByAsset(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, // inizio periodo
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { // fine periodo
        return stats.mttrByAsset(start(from, to), end(to)); // tempo medio di riparazione per macchina
    }

    @GetMapping("/top-failing-assets") // GET /api/stats/top-failing-assets?limit=5
    public List<AssetFailuresRow> topFailingAssets(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, // inizio periodo
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to, // fine periodo
            @RequestParam(defaultValue = "5") int limit) { // quante macchine mostrare
        if (limit < 1 || limit > 100) { // limite ragionevole
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit deve essere tra 1 e 100"); // 400
        }
        return stats.topFailingAssets(start(from, to), end(to), limit); // macchine con più guasti
    }

    @GetMapping("/failures-by-temperature") // GET /api/stats/failures-by-temperature?from=2026-01-01&to=2026-12-31
    public List<TemperatureFailuresRow> failuresByTemperature(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, // inizio periodo
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) { // fine periodo
        return stats.failuresByTemperature(start(from, to), end(to)); // guasti per fascia di temperatura ambiente (dato Open-Meteo)
    }

    @GetMapping("/low-stock") // GET /api/stats/low-stock
    public List<LowStockRow> lowStock() { // ricambi sotto la scorta minima
        return stats.lowStock(); // elenco con quantità mancante e consumo
    }

    private LocalDateTime start(LocalDate from, LocalDate to) { // inizio del periodo
        if (from != null && to != null && from.isAfter(to)) { // periodo incoerente
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from non può essere dopo to"); // 400
        }
        return (from != null ? from : LocalDate.of(2000, 1, 1)).atStartOfDay(); // senza from parte dal 2000
    }

    private LocalDateTime end(LocalDate to) { // fine del periodo (esclusa)
        return (to != null ? to : LocalDate.of(2100, 1, 1)).plusDays(1).atStartOfDay(); // il giorno "to" è incluso
    }
}
