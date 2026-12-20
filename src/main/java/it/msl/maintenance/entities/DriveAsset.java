package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA

@Entity // classe mappata su una tabella
@Table(name = "drive_assets") // tabella con i soli campi specifici degli inverter
public class DriveAsset extends Asset { // DriveAsset è un Asset (inverter/azionamento)

    private Double powerKw; // potenza nominale in kW

    private Double ratedCurrentA; // corrente nominale in A

    public Double getPowerKw() { return powerKw; } // legge la potenza
    public void setPowerKw(Double powerKw) { this.powerKw = powerKw; } // scrive la potenza

    public Double getRatedCurrentA() { return ratedCurrentA; } // legge la corrente
    public void setRatedCurrentA(Double ratedCurrentA) { this.ratedCurrentA = ratedCurrentA; } // scrive la corrente
}