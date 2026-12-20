package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Plant; // entity di partenza
import java.util.UUID; // tipo dell'id

public record PlantResponse( // dati dello stabilimento restituiti al client
                             UUID id, // identificatore
                             String name, // nome
                             String city, // città
                             String address // indirizzo
) {
    public static PlantResponse from(Plant plant) { // converte entity in DTO
        return new PlantResponse(plant.getId(), plant.getName(), plant.getCity(), plant.getAddress()); // copia i campi
    }
}