package it.msl.maintenance.dtos; // package dei DTO

public interface TechnicianHoursRow { // riga di risultato: ore lavorate da un tecnico (proiezione di una query nativa)
    String getTechnicianId(); // id del tecnico
    String getName(); // nome
    String getSurname(); // cognome
    Long getInterventions(); // numero di interventi chiusi nel periodo
    Double getHours(); // ore totali lavorate
}
