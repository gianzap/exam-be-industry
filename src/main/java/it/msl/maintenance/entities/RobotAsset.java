package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA

@Entity // classe mappata su una tabella
@Table(name = "robot_assets") // tabella con i soli campi specifici dei robot
public class RobotAsset extends Asset { // RobotAsset è un Asset

    private Integer axes; // numero di assi (Integer: può essere nullo)

    private Double payloadKg; // portata massima in kg

    public Integer getAxes() { return axes; } // legge gli assi
    public void setAxes(Integer axes) { this.axes = axes; } // scrive gli assi

    public Double getPayloadKg() { return payloadKg; } // legge la portata
    public void setPayloadKg(Double payloadKg) { this.payloadKg = payloadKg; } // scrive la portata
}