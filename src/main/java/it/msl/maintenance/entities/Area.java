package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "areas") // nome della tabella: areas
public class Area { // reparto / linea all'interno di uno stabilimento

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @Column(nullable = false) // obbligatorio
    private String name; // nome dell'area (es. "Linea celle")

    private String description; // descrizione (facoltativa)

    // molte aree appartengono a un solo stabilimento; LAZY = lo stabilimento si carica solo quando serve
    @ManyToOne(fetch = FetchType.LAZY, optional = false) // relazione molti-a-uno, obbligatoria
    @JoinColumn(name = "plant_id", nullable = false) // colonna chiave esterna verso plants
    private Plant plant; // lo stabilimento a cui appartiene

    public UUID getId() { return id; } // legge l'id

    public String getName() { return name; } // legge il nome
    public void setName(String name) { this.name = name; } // scrive il nome

    public String getDescription() { return description; } // legge la descrizione
    public void setDescription(String description) { this.description = description; } // scrive la descrizione

    public Plant getPlant() { return plant; } // legge lo stabilimento
    public void setPlant(Plant plant) { this.plant = plant; } // scrive lo stabilimento
}