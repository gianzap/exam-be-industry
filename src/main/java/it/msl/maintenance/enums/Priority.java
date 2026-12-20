package it.msl.maintenance.enums; // package degli enum

public enum Priority { // priorità di un ordine di lavoro
    BASSA, // può aspettare
    MEDIA, // da pianificare
    ALTA, // da fare presto
    CRITICA // macchina ferma o rischio sicurezza
}