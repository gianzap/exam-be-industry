package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.Intervention; // entity di partenza
import it.msl.maintenance.entities.PartUsage; // ricambi usati

import java.time.Duration; // durata tra due istanti
import java.time.LocalDateTime; // data e ora
import java.util.List; // lista
import java.util.UUID; // tipo dell'id

public record InterventionResponse( // intervento restituito al client
                                    UUID id, UUID workOrderId, // identità e ordine
                                    UUID technicianId, String technicianName, // chi ha lavorato
                                    LocalDateTime startTime, LocalDateTime endTime, long durationMinutes, // tempi (la durata è calcolata)
                                    String notes, List<PartUsageResponse> parts // note e ricambi usati
) {
    public static InterventionResponse from(Intervention i, List<PartUsage> usages) { // converte entity e relativi ricambi in DTO
        long minutes = Duration.between(i.getStartTime(), i.getEndTime()).toMinutes(); // durata in minuti
        return new InterventionResponse(i.getId(), i.getWorkOrder().getId(), // identità e ordine
                i.getTechnician().getId(), i.getTechnician().getName() + " " + i.getTechnician().getSurname(), // tecnico
                i.getStartTime(), i.getEndTime(), minutes, // tempi
                i.getNotes(), usages.stream().map(PartUsageResponse::from).toList()); // note e ricambi
    }
}