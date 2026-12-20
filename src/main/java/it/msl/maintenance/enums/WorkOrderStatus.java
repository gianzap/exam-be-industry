package it.msl.maintenance.enums; // package degli enum

public enum WorkOrderStatus { // ciclo di vita di un ordine
    APERTO, // creato, non ancora assegnato
    ASSEGNATO, // assegnato a un tecnico
    IN_LAVORAZIONE, // il tecnico ci sta lavorando
    COMPLETATO, // lavoro finito, in attesa di verifica
    CHIUSO // verificato e chiuso dal manager
}