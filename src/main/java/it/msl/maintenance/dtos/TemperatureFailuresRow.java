package it.msl.maintenance.dtos; // package dei DTO

public interface TemperatureFailuresRow { // riga di risultato: guasti per fascia di temperatura ambiente
    String getTemperatureRange(); // fascia di temperatura (es. "25-35 °C")
    Long getFailures(); // numero di guasti in quella fascia
    Double getAvgDowntimeMinutes(); // minuti medi di fermo per guasto
}
