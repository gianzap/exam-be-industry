package it.msl.maintenance.enums; // package degli enum

public enum WorkOrderStatus { // ciclo di vita di un ordine
    APERTO, // creato, non ancora assegnato
    ASSEGNATO, // assegnato a un tecnico
    IN_LAVORAZIONE, // il tecnico ci sta lavorando
    COMPLETATO, // lavoro finito, in attesa di verifica
    CHIUSO; // verificato e chiuso dal manager

    public boolean canGoTo(WorkOrderStatus next) { // dice se il passaggio da questo stato a "next" è ammesso
        return switch (this) { // guarda lo stato attuale
            case APERTO -> next == ASSEGNATO; // da aperto si può solo assegnare
            case ASSEGNATO -> next == IN_LAVORAZIONE; // da assegnato si inizia a lavorare
            case IN_LAVORAZIONE -> next == COMPLETATO; // da in lavorazione si completa
            case COMPLETATO -> next == CHIUSO || next == IN_LAVORAZIONE; // si chiude oppure si rimanda in lavorazione
            case CHIUSO -> false; // chiuso è definitivo
        };
    }
}
