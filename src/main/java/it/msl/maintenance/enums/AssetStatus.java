package it.msl.maintenance.enums;

public enum AssetStatus { // stato operativo di una macchina
    OPERATIVO, // funziona regolarmente
    IN_MANUTENZIONE, // fermo per intervento
    FUORI_SERVIZIO, // guasto, non utilizzabile
    DISMESSO // rimosso dal servizio
}