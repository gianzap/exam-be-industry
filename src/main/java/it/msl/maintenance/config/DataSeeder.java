package it.msl.maintenance.config; // package delle configurazioni

import it.msl.maintenance.entities.*; // tutte le entity (User, Plant, Area, Asset, ordini, ricambi...)
import it.msl.maintenance.enums.*; // tutti gli enum (Role, Priority, stati...)
import it.msl.maintenance.repositories.*; // tutti i repository
import org.springframework.beans.factory.annotation.Value; // legge valori da application.properties
import org.springframework.boot.CommandLineRunner; // codice eseguito una volta all'avvio
import org.springframework.context.annotation.Bean; // dichiara un bean
import org.springframework.context.annotation.Configuration; // classe di configurazione
import org.springframework.security.crypto.password.PasswordEncoder; // per hashare le password
import org.springframework.transaction.support.TransactionTemplate; // esegue un blocco in un'unica transazione

import java.math.BigDecimal; // per i costi
import java.time.LocalDate; // per le date

@Configuration // Spring legge questa classe all'avvio
public class DataSeeder { // inserisce dati dimostrativi nel database vuoto

    @Bean // il runner viene eseguito automaticamente dopo l'avvio
    CommandLineRunner seed( // metodo che crea il runner
            @Value("${seed.enabled:true}") boolean enabled, // true = abilita il seed (si spegne con SEED_ENABLED=false)
            @Value("${seed.password:Demo-Password-1}") String demoPassword, // password degli utenti demo
            PasswordEncoder encoder, // per l'hash BCrypt
            TransactionTemplate tx, // per salvare tutto in un'unica transazione
            UserRepository users, // accesso agli utenti
            PlantRepository plants, // accesso agli stabilimenti
            AreaRepository areas, // accesso alle aree
            AssetRepository assets, // accesso alle macchine
            WorkOrderRepository orders, // accesso agli ordini
            SparePartRepository parts // accesso ai ricambi
    ) {
        return args -> { // codice eseguito all'avvio
            if (!enabled || users.count() > 0) { // se disabilitato o se ci sono già utenti
                return; // non tocca niente: il seed gira solo su database vuoto
            }
            tx.executeWithoutResult(status -> { // tutto o niente: se qualcosa fallisce non resta nulla a metà

                // ---------- UTENTI (uno per ruolo + un secondo tecnico) ----------
                User admin = user(encoder, demoPassword, "admin@msl.demo", "Anna", "Admin", Role.ADMIN); // amministratore
                User manager = user(encoder, demoPassword, "manager@msl.demo", "Marco", "Manager", Role.MANAGER); // manager
                User tech1 = user(encoder, demoPassword, "tecnico1@msl.demo", "Mario", "Rossi", Role.TECNICO); // primo tecnico
                User tech2 = user(encoder, demoPassword, "tecnico2@msl.demo", "Luca", "Bianchi", Role.TECNICO); // secondo tecnico
                users.saveAll(java.util.List.of(admin, manager, tech1, tech2)); // salva i quattro utenti

                // ---------- STABILIMENTO E AREE ----------
                Plant plant = new Plant(); // nuovo stabilimento
                plant.setName("Stabilimento Demo Catania"); // nome
                plant.setCity("Catania"); // città
                plant.setAddress("Zona Industriale, Blocco Palma"); // indirizzo
                plants.save(plant); // salva

                Area lineaCelle = area("Linea celle", "Linea di produzione celle", plant); // prima area
                Area lineaPilota = area("Linea pilota R&D", "Linea pilota di ricerca", plant); // seconda area
                areas.saveAll(java.util.List.of(lineaCelle, lineaPilota)); // salva le aree

                // ---------- MACCHINE (una per ogni sottoclasse di Asset) ----------
                PlcAsset plc = new PlcAsset(); // un PLC
                asset(plc, "PLC-001", "PLC linea celle", "Mitsubishi", "iQ-R R08CPU", lineaCelle); // dati comuni
                plc.setFirmwareVersion("1.0.4"); // dato specifico PLC
                plc.setProgramName("linea_celle_v3"); // dato specifico PLC

                RobotAsset robot = new RobotAsset(); // un robot
                asset(robot, "ROB-001", "Robot carico celle", "Mitsubishi", "RV-7FRL", lineaCelle); // dati comuni
                robot.setAxes(6); // dato specifico robot
                robot.setPayloadKg(7.0); // dato specifico robot

                DriveAsset drive = new DriveAsset(); // un inverter
                asset(drive, "DRV-001", "Inverter pompa vuoto", "Mitsubishi", "FR-E840-0230", lineaPilota); // dati comuni
                drive.setPowerKw(11.0); // dato specifico inverter
                drive.setRatedCurrentA(23.0); // dato specifico inverter
                assets.saveAll(java.util.List.of(plc, robot, drive)); // salva le tre macchine

                // ---------- RICAMBI (uno sotto scorta minima, per mostrare la query low-stock) ----------
                parts.saveAll(java.util.List.of( // salva i ricambi
                        part("CIN-001", "Cinghia dentata pompa vuoto", 2, 5, "18.50"), // sotto scorta (2 < 5)
                        part("FUS-010", "Fusibile 10A", 40, 10, "0.90"), // scorta ok
                        part("REL-024", "Relè 24Vdc", 12, 5, "6.30") // scorta ok
                ));

                // ---------- ORDINI DI LAVORO (uno per ogni sottoclasse di WorkOrder) ----------
                CorrectiveOrder corrective = new CorrectiveOrder(); // correttivo
                order(corrective, "Robot si ferma al carico", "Allarme asse 3 intermittente", Priority.ALTA, robot, manager); // dati comuni
                corrective.setFailureCause("Encoder asse 3"); // dato specifico correttivo
                corrective.setDowntimeMinutes(90); // dato specifico correttivo
                corrective.setAssignedTo(tech1); // assegnato a Mario
                corrective.setStatus(WorkOrderStatus.ASSEGNATO); // stato coerente con l'assegnazione

                PreventiveOrder preventive = new PreventiveOrder(); // preventivo
                order(preventive, "Controllo trimestrale pompa vuoto", "Ispezione cinghia e olio", Priority.MEDIA, drive, manager); // dati comuni
                preventive.setFrequencyDays(90); // dato specifico preventivo
                preventive.setNextDueDate(LocalDate.now().plusDays(30)); // prossima scadenza tra 30 giorni

                ImprovementOrder improvement = new ImprovementOrder(); // miglioria
                order(improvement, "Aggiunta diagnostica al PLC", "Log allarmi su SD card", Priority.BASSA, plc, admin); // dati comuni
                improvement.setEstimatedCost(new BigDecimal("1200.00")); // dato specifico miglioria
                improvement.setJustification("Riduce i tempi di ricerca guasti"); // dato specifico miglioria
                orders.saveAll(java.util.List.of(corrective, preventive, improvement)); // salva i tre ordini
            });
        };
    }

    // crea un utente con password hashata
    private static User user(PasswordEncoder encoder, String password, String email, String name, String surname, Role role) {
        User u = new User(); // nuovo utente
        u.setEmail(email); // email di login
        u.setPassword(encoder.encode(password)); // salva solo l'hash BCrypt, mai la password in chiaro
        u.setName(name); // nome
        u.setSurname(surname); // cognome
        u.setRole(role); // ruolo
        return u; // restituisce l'utente
    }

    // crea un'area dentro uno stabilimento
    private static Area area(String name, String description, Plant plant) {
        Area a = new Area(); // nuova area
        a.setName(name); // nome
        a.setDescription(description); // descrizione
        a.setPlant(plant); // stabilimento di appartenenza
        return a; // restituisce l'area
    }

    // compila i campi comuni a tutti gli asset
    private static void asset(Asset a, String code, String name, String manufacturer, String model, Area area) {
        a.setCode(code); // codice inventario
        a.setName(name); // nome
        a.setManufacturer(manufacturer); // costruttore
        a.setModel(model); // modello
        a.setInstallDate(LocalDate.of(2024, 1, 15)); // data di installazione fissa
        a.setStatus(AssetStatus.OPERATIVO); // parte operativo
        a.setArea(area); // area in cui si trova
    }

    // crea un ricambio
    private static SparePart part(String code, String name, int stock, int min, String cost) {
        SparePart p = new SparePart(); // nuovo ricambio
        p.setCode(code); // codice articolo
        p.setName(name); // descrizione
        p.setStockQuantity(stock); // giacenza
        p.setMinStock(min); // scorta minima
        p.setUnitCost(new BigDecimal(cost)); // costo unitario
        return p; // restituisce il ricambio
    }

    // compila i campi comuni a tutti gli ordini
    private static void order(WorkOrder o, String title, String description, Priority priority, Asset asset, User createdBy) {
        o.setTitle(title); // titolo
        o.setDescription(description); // descrizione
        o.setPriority(priority); // priorità
        o.setAsset(asset); // macchina interessata
        o.setCreatedBy(createdBy); // chi l'ha aperto
    }
}
