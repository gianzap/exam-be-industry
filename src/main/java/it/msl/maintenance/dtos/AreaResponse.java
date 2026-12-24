package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Area; // entity di partenza
import java.util.UUID; // tipo dell'id

public record AreaResponse( // dati dell'area restituiti al client
                            UUID id, // identificatore
                            String name, // nome
                            String description, // descrizione
                            UUID plantId, // id dello stabilimento
                            String plantName // nome dello stabilimento (comodo per il client)
) {
    public static AreaResponse from(Area area) { // converte entity in DTO
        return new AreaResponse(area.getId(), area.getName(), area.getDescription(), // copia i campi semplici
                area.getPlant().getId(), area.getPlant().getName()); // e quelli dello stabilimento collegato
    }
}