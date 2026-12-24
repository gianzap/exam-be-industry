package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Asset; // entity base
import it.msl.maintenance.entities.DriveAsset; // sottotipo inverter
import it.msl.maintenance.entities.PlcAsset; // sottotipo PLC
import it.msl.maintenance.entities.RobotAsset; // sottotipo robot
import it.msl.maintenance.enums.AssetStatus; // stato
import it.msl.maintenance.enums.AssetType; // tipo

import java.time.LocalDate; // data
import java.util.UUID; // id

public record AssetResponse( // dati della macchina restituiti al client
                             UUID id, AssetType type, String code, String name, // identità
                             String manufacturer, String model, String serialNumber, LocalDate installDate, // dati comuni
                             AssetStatus status, UUID areaId, String areaName, // stato e posizione
                             String firmwareVersion, String programName, // campi PLC (null se non è un PLC)
                             Integer axes, Double payloadKg, // campi robot (null se non è un robot)
                             Double powerKw, Double ratedCurrentA // campi inverter (null se non è un inverter)
) {
    public static AssetResponse from(Asset a) { // converte un'entity (di qualunque sottotipo) in DTO
        String firmware = null; // valori specifici, vuoti di partenza
        String program = null; // programma PLC
        Integer axes = null; // assi robot
        Double payload = null; // portata robot
        Double power = null; // potenza inverter
        Double current = null; // corrente inverter
        if (a instanceof PlcAsset plc) { // se è un PLC (e lo chiama "plc")
            firmware = plc.getFirmwareVersion(); // legge il firmware
            program = plc.getProgramName(); // legge il programma
        } else if (a instanceof RobotAsset robot) { // se è un robot
            axes = robot.getAxes(); // legge gli assi
            payload = robot.getPayloadKg(); // legge la portata
        } else if (a instanceof DriveAsset drive) { // se è un inverter
            power = drive.getPowerKw(); // legge la potenza
            current = drive.getRatedCurrentA(); // legge la corrente
        }
        return new AssetResponse(a.getId(), AssetType.of(a), a.getCode(), a.getName(), // identità
                a.getManufacturer(), a.getModel(), a.getSerialNumber(), a.getInstallDate(), // dati comuni
                a.getStatus(), a.getArea().getId(), a.getArea().getName(), // stato e area
                firmware, program, axes, payload, power, current); // campi specifici
    }
}