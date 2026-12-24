package it.msl.maintenance.dtos; // package dei DTO

public interface LowStockRow { // riga di risultato: ricambio sotto la scorta minima
    String getSparePartId(); // id del ricambio
    String getCode(); // codice articolo
    String getName(); // descrizione
    Integer getStockQuantity(); // giacenza attuale
    Integer getMinStock(); // scorta minima
    Integer getShortage(); // quanti pezzi mancano per tornare alla soglia
    Long getUsedQuantity(); // pezzi consumati negli interventi (totale)
}
