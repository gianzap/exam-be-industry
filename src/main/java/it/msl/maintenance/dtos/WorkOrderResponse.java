package it.msl.maintenance.dtos; // package dei DTO

import it.msl.maintenance.entities.*; // entity dell'ordine e dei sottotipi
import it.msl.maintenance.enums.Priority; // priorità
import it.msl.maintenance.enums.WorkOrderStatus; // stato
import it.msl.maintenance.enums.WorkOrderType; // tipo

import java.math.BigDecimal; // decimale esatto
import java.time.LocalDate; // data
import java.time.LocalDateTime; // data e ora
import java.util.UUID; // id

public record WorkOrderResponse( // dati dell'ordine restituiti al client
                                 UUID id, WorkOrderType type, String title, String description, // identità e descrizione
                                 Priority priority, WorkOrderStatus status, LocalDateTime createdAt, LocalDateTime closedAt, // priorità, stato, date
                                 UUID assetId, String assetCode, String assetName, // macchina
                                 UUID createdById, String createdByName, // chi l'ha aperto
                                 UUID assignedToId, String assignedToName, // tecnico assegnato (null se non assegnato)
                                 String failureCause, Integer downtimeMinutes, Double ambientTemperature, // campi del correttivo
                                 Integer frequencyDays, LocalDate nextDueDate, // campi del preventivo
                                 BigDecimal estimatedCost, String justification // campi della miglioria
) {
    public static WorkOrderResponse from(WorkOrder o) { // converte un'entity in DTO
        String cause = null; // valori specifici, vuoti di partenza
        Integer downtime = null; // minuti di fermo
        Double temperature = null; // temperatura ambiente
        Integer frequency = null; // frequenza preventivo
        LocalDate nextDue = null; // prossima scadenza
        BigDecimal cost = null; // costo stimato
        String justification = null; // motivazione
        if (o instanceof CorrectiveOrder c) { // correttivo
            cause = c.getFailureCause(); // causa
            downtime = c.getDowntimeMinutes(); // fermo
            temperature = c.getAmbientTemperature(); // temperatura
        } else if (o instanceof PreventiveOrder p) { // preventivo
            frequency = p.getFrequencyDays(); // frequenza
            nextDue = p.getNextDueDate(); // scadenza
        } else if (o instanceof ImprovementOrder i) { // miglioria
            cost = i.getEstimatedCost(); // costo
            justification = i.getJustification(); // motivazione
        }
        User assignee = o.getAssignedTo(); // può essere null
        return new WorkOrderResponse(o.getId(), WorkOrderType.of(o), o.getTitle(), o.getDescription(), // identità
                o.getPriority(), o.getStatus(), o.getCreatedAt(), o.getClosedAt(), // stato e date
                o.getAsset().getId(), o.getAsset().getCode(), o.getAsset().getName(), // macchina
                o.getCreatedBy().getId(), o.getCreatedBy().getName() + " " + o.getCreatedBy().getSurname(), // creatore
                assignee == null ? null : assignee.getId(), // id assegnato o null
                assignee == null ? null : assignee.getName() + " " + assignee.getSurname(), // nome assegnato o null
                cause, downtime, temperature, frequency, nextDue, cost, justification); // campi specifici
    }
}