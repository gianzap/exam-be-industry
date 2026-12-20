package it.msl.maintenance.dtos; // package dei DTO

import org.springframework.data.domain.Page; // pagina di risultati di Spring Data

import java.util.List; // lista

public record PageResponse<T>( // risposta paginata generica: T è il tipo degli elementi
                               List<T> content, // elementi della pagina
                               int page, // numero di pagina (parte da 0)
                               int size, // elementi richiesti per pagina
                               long totalElements, // totale degli elementi in tutte le pagine
                               int totalPages // numero totale di pagine
) {
    public static <T> PageResponse<T> from(Page<T> page) { // converte una Page di Spring Data nel nostro formato
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(), // copia contenuto, pagina, dimensione
                page.getTotalElements(), page.getTotalPages()); // e i totali
    }
}