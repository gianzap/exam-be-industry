package it.msl.maintenance.entities; // package delle entity

import it.msl.maintenance.enums.AssetStatus; // stato della macchina
import jakarta.persistence.*; // annotazioni JPA
import java.time.LocalDate; // data senza ora
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "assets") // tabella con i dati comuni a tutte le macchine
@Inheritance(strategy = InheritanceType.JOINED) // una tabella per classe, collegate dalla chiave primaria
public abstract class Asset { // abstract: non esistono asset "generici", solo PLC, robot o inverter

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @Column(nullable = false, unique = true) // obbligatorio e univoco
    private String code; // codice di inventario (es. "PLC-001")

    @Column(nullable = false) // obbligatorio
    private String name; // nome descrittivo della macchina

    private String manufacturer; // costruttore (facoltativo)

    private String model; // modello (facoltativo)

    private String serialNumber; // numero di serie (facoltativo)

    private LocalDate installDate; // data di installazione (facoltativa)

    @Enumerated(EnumType.STRING) // salva il nome dell'enum come testo
    @Column(nullable = false) // obbligatorio
    private AssetStatus status; // stato attuale

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molte macchine in una sola area, caricata solo quando serve
    @JoinColumn(name = "area_id", nullable = false) // chiave esterna verso areas
    private Area area; // area in cui si trova la macchina

    public UUID getId() { return id; } // legge l'id

    public String getCode() { return code; } // legge il codice
    public void setCode(String code) { this.code = code; } // scrive il codice

    public String getName() { return name; } // legge il nome
    public void setName(String name) { this.name = name; } // scrive il nome

    public String getManufacturer() { return manufacturer; } // legge il costruttore
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; } // scrive il costruttore

    public String getModel() { return model; } // legge il modello
    public void setModel(String model) { this.model = model; } // scrive il modello

    public String getSerialNumber() { return serialNumber; } // legge il numero di serie
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; } // scrive il numero di serie

    public LocalDate getInstallDate() { return installDate; } // legge la data di installazione
    public void setInstallDate(LocalDate installDate) { this.installDate = installDate; } // scrive la data di installazione

    public AssetStatus getStatus() { return status; } // legge lo stato
    public void setStatus(AssetStatus status) { this.status = status; } // scrive lo stato

    public Area getArea() { return area; } // legge l'area
    public void setArea(Area area) { this.area = area; } // scrive l'area
}