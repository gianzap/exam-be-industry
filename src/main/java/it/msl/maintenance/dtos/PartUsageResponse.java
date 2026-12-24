package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.PartUsage; // entity di partenza

import java.util.UUID; // tipo dell'id

public record PartUsageResponse( // ricambio usato, restituito al client
                                 UUID sparePartId, String code, String name, Integer quantity // identità del ricambio e pezzi usati
) {
    public static PartUsageResponse from(PartUsage u) { // converte entity in DTO
        return new PartUsageResponse(u.getSparePart().getId(), u.getSparePart().getCode(), // id e codice
                u.getSparePart().getName(), u.getQuantity()); // nome e quantità
    }
}