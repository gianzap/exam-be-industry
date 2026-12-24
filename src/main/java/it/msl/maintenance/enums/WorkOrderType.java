package it.msl.maintenance.enums; // package degli enum

import it.msl.maintenance.entities.CorrectiveOrder; // sottotipo correttivo
import it.msl.maintenance.entities.ImprovementOrder; // sottotipo miglioria
import it.msl.maintenance.entities.PreventiveOrder; // sottotipo preventivo
import it.msl.maintenance.entities.WorkOrder; // classe base

public enum WorkOrderType { // tipo di ordine di lavoro
    CORRECTIVE, // ripara un guasto
    PREVENTIVE, // manutenzione programmata
    IMPROVEMENT; // miglioria

    public static WorkOrderType of(WorkOrder order) { // ricava il tipo da un'entity caricata
        if (order instanceof CorrectiveOrder) { // correttivo?
            return CORRECTIVE; // sì
        }
        if (order instanceof PreventiveOrder) { // preventivo?
            return PREVENTIVE; // sì
        }
        if (order instanceof ImprovementOrder) { // miglioria?
            return IMPROVEMENT; // sì
        }
        throw new IllegalStateException("Tipo di ordine sconosciuto: " + order.getClass()); // non dovrebbe succedere
    }
}