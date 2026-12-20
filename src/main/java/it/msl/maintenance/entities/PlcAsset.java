package it.msl.maintenance.entities; // package delle entity

import jakarta.persistence.*; // annotazioni JPA

@Entity // classe mappata su una tabella
@Table(name = "plc_assets") // tabella con i soli campi specifici dei PLC
public class PlcAsset extends Asset { // PlcAsset è un Asset: eredita tutti i campi comuni

    private String firmwareVersion; // versione firmware

    private String programName; // nome del programma caricato

    public String getFirmwareVersion() { return firmwareVersion; } // legge il firmware
    public void setFirmwareVersion(String firmwareVersion) { this.firmwareVersion = firmwareVersion; } // scrive il firmware

    public String getProgramName() { return programName; } // legge il nome del programma
    public void setProgramName(String programName) { this.programName = programName; } // scrive il nome del programma
}