package it.msl.maintenance.enums; // stesso package dell'enum testato

import org.junit.jupiter.api.Test; // annotazione dei test JUnit 5

import static org.junit.jupiter.api.Assertions.assertFalse; // verifica che sia falso
import static org.junit.jupiter.api.Assertions.assertTrue; // verifica che sia vero

class WorkOrderStatusTest { // test della macchina a stati degli ordini

    @Test // un test
    void percorsoNormaleEAmmesso() { // aperto -> assegnato -> in lavorazione -> completato -> chiuso
        assertTrue(WorkOrderStatus.APERTO.canGoTo(WorkOrderStatus.ASSEGNATO)); // si assegna
        assertTrue(WorkOrderStatus.ASSEGNATO.canGoTo(WorkOrderStatus.IN_LAVORAZIONE)); // si inizia
        assertTrue(WorkOrderStatus.IN_LAVORAZIONE.canGoTo(WorkOrderStatus.COMPLETATO)); // si completa
        assertTrue(WorkOrderStatus.COMPLETATO.canGoTo(WorkOrderStatus.CHIUSO)); // si chiude
    }

    @Test // un test
    void completatoPuoTornareInLavorazione() { // il manager può rimandare indietro
        assertTrue(WorkOrderStatus.COMPLETATO.canGoTo(WorkOrderStatus.IN_LAVORAZIONE)); // ammesso
    }

    @Test // un test
    void saltiDiStatoNonAmmessi() { // non si saltano passaggi
        assertFalse(WorkOrderStatus.APERTO.canGoTo(WorkOrderStatus.CHIUSO)); // aperto -> chiuso vietato
        assertFalse(WorkOrderStatus.APERTO.canGoTo(WorkOrderStatus.IN_LAVORAZIONE)); // aperto -> in lavorazione vietato
        assertFalse(WorkOrderStatus.ASSEGNATO.canGoTo(WorkOrderStatus.COMPLETATO)); // assegnato -> completato vietato
    }

    @Test // un test
    void chiusoEDefinitivo() { // da chiuso non si esce
        for (WorkOrderStatus next : WorkOrderStatus.values()) { // prova ogni stato
            assertFalse(WorkOrderStatus.CHIUSO.canGoTo(next)); // nessun passaggio ammesso
        }
    }
}
