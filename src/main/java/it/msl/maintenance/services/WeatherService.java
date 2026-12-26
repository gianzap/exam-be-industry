package it.msl.maintenance.services; // package dei service

import org.slf4j.Logger; // logger per scrivere nei log
import org.slf4j.LoggerFactory; // crea il logger
import org.springframework.stereotype.Service; // bean service
import org.springframework.http.client.JdkClientHttpRequestFactory; // client HTTP con timeout configurabili
import org.springframework.web.client.RestClient; // client HTTP di Spring

import java.net.http.HttpClient; // client HTTP di Java
import java.time.Duration; // durata dei timeout
import java.util.List; // elenco
import java.util.Map; // mappa
import java.util.Optional; // valore che può mancare
import java.util.concurrent.ConcurrentHashMap; // mappa sicura per più thread

@Service // bean gestito da Spring
public class WeatherService { // legge la temperatura attuale da Open-Meteo (API esterna n.3, senza chiave)

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class); // logger della classe

    // risposta del geocoding: { "results": [ { "latitude": .., "longitude": .. } ] }
    record GeoResponse(List<GeoResult> results) { } // elenco di luoghi trovati (assente se nessun risultato)
    record GeoResult(double latitude, double longitude) { } // coordinate del luogo

    // risposta del meteo: { "current": { "temperature_2m": 18.4 } }
    record ForecastResponse(Current current) { } // condizioni attuali
    record Current(Double temperature_2m) { } // temperatura a 2 metri in °C

    private final RestClient geocodingClient; // client verso l'API di geocoding
    private final RestClient forecastClient; // client verso l'API meteo
    private final Map<String, double[]> coordinatesCache = new ConcurrentHashMap<>(); // città -> [lat, lon], per non richiamare il geocoding ogni volta

    public WeatherService() { // costruttore
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(); // timeout di connessione 3 secondi
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient); // fabbrica di richieste basata su quel client
        factory.setReadTimeout(Duration.ofSeconds(3)); // timeout di lettura 3 secondi: il meteo non deve mai bloccare l'app
        this.geocodingClient = RestClient.builder().baseUrl("https://geocoding-api.open-meteo.com").requestFactory(factory).build(); // base URL del geocoding
        this.forecastClient = RestClient.builder().baseUrl("https://api.open-meteo.com").requestFactory(factory).build(); // base URL del meteo
    }

    // temperatura attuale (°C) della città indicata; vuoto se non disponibile
    public Optional<Double> currentTemperature(String city) {
        if (city == null || city.isBlank()) { // senza città non si può cercare
            return Optional.empty(); // niente temperatura
        }
        try { // la rete può fallire: il meteo non deve mai bloccare l'operazione
            double[] coordinates = coordinatesCache.get(city.trim().toLowerCase()); // prova prima la cache
            if (coordinates == null) { // non ancora noto
                coordinates = findCoordinates(city.trim()); // chiede le coordinate a Open-Meteo
                if (coordinates == null) { // città sconosciuta
                    log.warn("Open-Meteo: città non trovata: {}", city); // lo scrive nei log
                    return Optional.empty(); // niente temperatura
                }
                coordinatesCache.put(city.trim().toLowerCase(), coordinates); // memorizza per le volte successive
            }
            final double[] coords = coordinates; // copia finale, necessaria per usarla dentro la lambda
            ForecastResponse forecast = forecastClient.get() // richiesta GET
                    .uri(uri -> uri.path("/v1/forecast") // endpoint del meteo
                            .queryParam("latitude", coords[0]) // latitudine
                            .queryParam("longitude", coords[1]) // longitudine
                            .queryParam("current", "temperature_2m") // chiede solo la temperatura attuale
                            .build())
                    .retrieve() // esegue la chiamata
                    .body(ForecastResponse.class); // legge il JSON nel record
            if (forecast == null || forecast.current() == null) { // risposta senza dati
                return Optional.empty(); // niente temperatura
            }
            return Optional.ofNullable(forecast.current().temperature_2m()); // restituisce la temperatura
        } catch (Exception e) { // timeout, rete assente, JSON inatteso...
            log.warn("Open-Meteo non disponibile per {}: {}", city, e.getMessage()); // solo un avviso nei log
            return Optional.empty(); // l'ordine verrà salvato senza temperatura
        }
    }

    // chiede latitudine e longitudine di una città al geocoding di Open-Meteo
    private double[] findCoordinates(String city) {
        GeoResponse response = geocodingClient.get() // richiesta GET
                .uri(uri -> uri.path("/v1/search") // endpoint di ricerca
                        .queryParam("name", city) // nome della città
                        .queryParam("count", 1) // basta il primo risultato
                        .build())
                .retrieve() // esegue la chiamata
                .body(GeoResponse.class); // legge il JSON nel record
        if (response == null || response.results() == null || response.results().isEmpty()) { // nessun risultato
            return null; // città non trovata
        }
        GeoResult first = response.results().get(0); // primo risultato
        return new double[]{first.latitude(), first.longitude()}; // coordinate
    }
}
