package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA
import java.util.UUID; // tipo della chiave primaria

@Entity // classe mappata su una tabella
@Table(name = "part_usages") // tabella dei ricambi usati
public class PartUsage { // un intervento usa N pezzi di un ricambio (relazione molti-a-molti con dato extra)

    @Id // chiave primaria
    @GeneratedValue(strategy = GenerationType.UUID) // UUID generato da Hibernate
    private UUID id; // identificatore univoco

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti utilizzi per un intervento
    @JoinColumn(name = "intervention_id", nullable = false) // chiave esterna verso interventions
    private Intervention intervention; // intervento in cui è stato usato

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // molti utilizzi per un ricambio
    @JoinColumn(name = "spare_part_id", nullable = false) // chiave esterna verso spare_parts
    private SparePart sparePart; // ricambio usato

    @Column(nullable = false) // obbligatorio
    private Integer quantity; // quanti pezzi sono stati usati

    public UUID getId() { return id; } // legge l'id

    public Intervention getIntervention() { return intervention; } // legge l'intervento
    public void setIntervention(Intervention intervention) { this.intervention = intervention; } // scrive l'intervento

    public SparePart getSparePart() { return sparePart; } // legge il ricambio
    public void setSparePart(SparePart sparePart) { this.sparePart = sparePart; } // scrive il ricambio

    public Integer getQuantity() { return quantity; } // legge la quantità
    public void setQuantity(Integer quantity) { this.quantity = quantity; } // scrive la quantità
}