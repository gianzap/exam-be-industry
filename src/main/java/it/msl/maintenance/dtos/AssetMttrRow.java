package it.msl.maintenance.dtos; // package dei DTO

public interface AssetMttrRow { // riga di risultato: tempo medio di riparazione di una macchina
    String getAssetId(); // id della macchina
    String getCode(); // codice macchina
    String getName(); // nome macchina
    Long getClosedOrders(); // ordini correttivi chiusi nel periodo
    Double getAvgHours(); // ore medie tra apertura e chiusura (MTTR)
}
