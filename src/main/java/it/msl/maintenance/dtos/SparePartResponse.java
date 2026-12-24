package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.SparePart; // entity di partenza

import java.math.BigDecimal; // decimale esatto
import java.util.UUID; // id

public record SparePartResponse( // dati del ricambio restituiti al client
                                 UUID id, String code, String name, // identità
                                 Integer stockQuantity, Integer minStock, BigDecimal unitCost, // magazzino e costo
                                 boolean belowMinStock // true se la giacenza è sotto la scorta minima
) {
    public static SparePartResponse from(SparePart p) { // converte entity in DTO
        return new SparePartResponse(p.getId(), p.getCode(), p.getName(), // identità
                p.getStockQuantity(), p.getMinStock(), p.getUnitCost(), // magazzino e costo
                p.getStockQuantity() < p.getMinStock()); // campo calcolato: sotto scorta
    }
}