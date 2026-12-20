package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA

@Entity // classe mappata su una tabella
@Table(name = "corrective_orders") // campi specifici dei correttivi
public class CorrectiveOrder extends WorkOrder { // ordine per riparare un guasto

    private String failureCause; // causa del guasto

    private Integer downtimeMinutes; // minuti di fermo macchina

    private Double ambientTemperature; // temperatura ambiente al momento del guasto (da Open-Meteo, più avanti)

    public String getFailureCause() { return failureCause; } // legge la causa
    public void setFailureCause(String failureCause) { this.failureCause = failureCause; } // scrive la causa

    public Integer getDowntimeMinutes() { return downtimeMinutes; } // legge i minuti di fermo
    public void setDowntimeMinutes(Integer downtimeMinutes) { this.downtimeMinutes = downtimeMinutes; } // scrive i minuti di fermo

    public Double getAmbientTemperature() { return ambientTemperature; } // legge la temperatura
    public void setAmbientTemperature(Double ambientTemperature) { this.ambientTemperature = ambientTemperature; } // scrive la temperatura
}