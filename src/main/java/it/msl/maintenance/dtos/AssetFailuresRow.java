package it.msl.maintenance.dtos; // package dei DTO

public interface AssetFailuresRow { // riga di risultato: guasti di una macchina
    String getAssetId(); // id della macchina
    String getCode(); // codice macchina
    String getName(); // nome macchina
    Long getFailures(); // numero di guasti (ordini correttivi) nel periodo
    Long getDowntimeMinutes(); // minuti di fermo macchina totali
}
