package it.msl.maintenance.exceptions; // package della gestione errori

import jakarta.servlet.http.HttpServletRequest; // la richiesta che ha causato l'errore
import org.slf4j.Logger; // logger per scrivere nei log
import org.slf4j.LoggerFactory; // crea il logger
import org.springframework.dao.DataIntegrityViolationException; // violazione di un vincolo del database
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus; // codici HTTP
import org.springframework.http.ResponseEntity; // risposta HTTP completa (codice + corpo)
import org.springframework.http.converter.HttpMessageNotReadableException; // JSON malformato o mancante
import org.springframework.security.access.AccessDeniedException; // ruolo insufficiente (@PreAuthorize)
import org.springframework.validation.FieldError; // errore su un singolo campo
import org.springframework.web.HttpRequestMethodNotSupportedException; // metodo HTTP non ammesso (es. GET su un POST)
import org.springframework.web.bind.MethodArgumentNotValidException; // validazione @Valid fallita
import org.springframework.web.bind.annotation.ExceptionHandler; // marca un metodo come gestore di un'eccezione
import org.springframework.web.bind.annotation.RestControllerAdvice; // gestore globale per tutti i controller
import org.springframework.web.HttpMediaTypeNotSupportedException; // Content-Type non ammesso
import org.springframework.web.multipart.MultipartException; // richiesta non multipart o file illeggibile
import org.springframework.web.multipart.MaxUploadSizeExceededException; // file oltre il limite di dimensione
import org.springframework.web.multipart.support.MissingServletRequestPartException; // campo "file" mancante
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException; // parametro di tipo sbagliato (es. UUID non valido)
import org.springframework.web.server.ResponseStatusException; // errore con codice HTTP lanciato dai service
import org.springframework.web.servlet.resource.NoResourceFoundException; // URL inesistente

import java.time.LocalDateTime; // data e ora
import java.util.LinkedHashMap; // mappa che mantiene l'ordine di inserimento
import java.util.Map; // mappa

@RestControllerAdvice // intercetta le eccezioni di tutti i controller e risponde con JSON
public class GlobalExceptionHandler { // gestore globale degli errori

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class); // logger della classe

    @ExceptionHandler(MethodArgumentNotValidException.class) // quando @Valid fallisce
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fields = new LinkedHashMap<>(); // mappa campo -> messaggio
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) { // scorre gli errori di validazione
            fields.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage()); // un solo messaggio per campo
        }
        return build(HttpStatus.BAD_REQUEST, "Dati non validi", request, fields); // 400 con elenco dei campi errati
    }

    @ExceptionHandler(ResponseStatusException.class) // errori lanciati dai service (409, 401, 404, ...)
    public ResponseEntity<ApiError> handleStatus(ResponseStatusException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value()); // converte il codice in HttpStatus
        return build(status, ex.getReason(), request, null); // usa il codice e il messaggio scelti nel service
    }

    @ExceptionHandler(HttpMessageNotReadableException.class) // JSON assente o malformato
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Corpo della richiesta mancante o JSON non valido", request, null); // 400
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class) // es. /api/users/abc dove serve un UUID
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Parametro non valido: " + ex.getName(), request, null); // 400 con il nome del parametro
    }

    @ExceptionHandler(DataIntegrityViolationException.class) // valore duplicato o riferimento inesistente nel database
    public ResponseEntity<ApiError> handleIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "Operazione in conflitto con i dati esistenti", request, null); // 409 senza dettagli interni
    }

    @ExceptionHandler(AccessDeniedException.class) // utente autenticato ma senza il ruolo richiesto
    public ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "Accesso negato: permessi insufficienti", request, null); // 403
    }

    @ExceptionHandler(NoResourceFoundException.class) // URL che non esiste
    public ResponseEntity<ApiError> handleNotFound(NoResourceFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Risorsa non trovata", request, null); // 404
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class) // metodo HTTP sbagliato per quell'URL
    public ResponseEntity<ApiError> handleMethod(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Metodo HTTP non supportato", request, null); // 405
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class) // file troppo grande
    public ResponseEntity<ApiError> handleTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE, "File troppo grande: il limite è 5 MB", request, null); // 413
    }

    @ExceptionHandler(MissingServletRequestPartException.class) // manca il campo "file" del form
    public ResponseEntity<ApiError> handleMissingPart(MissingServletRequestPartException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Parte della richiesta mancante: " + ex.getRequestPartName(), request, null); // 400
    }

    @ExceptionHandler(MultipartException.class) // la richiesta non è un multipart valido (es. manca il file)
    public ResponseEntity<ApiError> handleMultipart(MultipartException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Richiesta multipart non valida: invia il campo \"file\"", request, null); // 400
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class) // Content-Type non supportato dall'endpoint
    public ResponseEntity<ApiError> handleMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content-Type non supportato", request, null); // 415
    }

    @ExceptionHandler(Exception.class) // rete di sicurezza: qualunque altra eccezione
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Errore non gestito su {}", request.getRequestURI(), ex); // il dettaglio va nei log, non al client
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Errore interno del server", request, null); // 500 con messaggio generico
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest request, Map<String, String> fieldErrors) {
        ApiError body = new ApiError( // costruisce il corpo dell'errore
                LocalDateTime.now(), // momento attuale
                status.value(), // codice numerico
                status.getReasonPhrase(), // nome del codice
                message, // messaggio
                request.getRequestURI(), // URL richiesto
                fieldErrors // errori per campo (o null)
        );
        return ResponseEntity.status(status).body(body); // risposta con codice e corpo
    }

    @ExceptionHandler({PropertyReferenceException.class, InvalidDataAccessApiUsageException.class}) // sort o ricerca su campi inesistenti
    public ResponseEntity<ApiError> handleBadQuery(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Parametri di ordinamento o ricerca non validi", request, null); // 400
    }
}