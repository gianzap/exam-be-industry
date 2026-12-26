# MSL Maintenance

Backend REST per la gestione della manutenzione industriale: stabilimenti, macchine, ordini di lavoro (ticket), interventi dei tecnici e magazzino ricambi. Progetto d'esame finale del corso Backend Programming.

## Panoramica

Un'azienda con uno o più stabilimenti deve tenere traccia di guasti, manutenzioni programmate e migliorie sulle proprie macchine.

- I **manager** aprono e assegnano gli ordini di lavoro e li chiudono dopo la verifica.
- I **tecnici** vedono i propri ordini, registrano gli interventi (con i ricambi usati), commentano e allegano foto.
- Il sistema produce **statistiche**: ore lavorate per tecnico, tempo medio di riparazione (MTTR) per macchina, macchine con più guasti, ricambi sotto scorta.

## Stack

- Java 21, Spring Boot 4.1.2 (Web MVC, Data JPA, Security, Validation)
- PostgreSQL, Hibernate con `ddl-auto=update`
- Autenticazione JWT stateless (JJWT)
- Cloudinary (upload di file), Mailgun (email), Open-Meteo (meteo)

## Avvio rapido

Requisiti: Java 21 e PostgreSQL.

1. Creare un database vuoto, ad esempio `maintenance`.
2. Copiare `env.properties.example` in `env.properties` e compilarlo (vedi sotto). Il file `env.properties` è in `.gitignore` e non va mai committato.
3. Avviare l'applicazione:
   - Linux/macOS: `./mvnw spring-boot:run`
   - Windows: `mvnw.cmd spring-boot:run`
4. L'API risponde su `http://localhost:8080`. Provare `GET /hello`.

Al primo avvio su **database vuoto** viene eseguito un seed con dati dimostrativi (vedi "Dati demo").

### Variabili d'ambiente

Si possono impostare come variabili d'ambiente o nel file `env.properties` (formato `CHIAVE=valore`).

| Variabile | Obbligatoria | Descrizione |
|---|---|---|
| `DB_URL` | no | URL JDBC (default `jdbc:postgresql://localhost:5432/maintenance`) |
| `DB_USER` | no | utente PostgreSQL (default `postgres`) |
| `DB_PASS` | sì in pratica | password PostgreSQL (il default `postgres` serve solo in locale) |
| `JWT_SECRET` | sì in produzione | chiave di firma dei token, almeno 32 caratteri casuali. Il default è solo per sviluppo |
| `CLOUDINARY_NAME`, `CLOUDINARY_KEY`, `CLOUDINARY_SECRET` | per gli upload | credenziali Cloudinary; la chiave API deve avere il permesso di upload. Senza, gli upload falliscono |
| `MAILGUN_KEY`, `MAILGUN_DOMAIN`, `MAILGUN_FROM` | per le email | credenziali Mailgun. Se mancano l'email viene saltata e l'assegnazione funziona lo stesso |
| `SEED_ENABLED` | no | `false` per disattivare il seed (default `true`) |
| `SEED_PASSWORD` | no | password degli utenti demo (default `Demo-Password-1`) |

Nota Mailgun: con un dominio *sandbox* le email partono solo verso i destinatari autorizzati nel pannello Mailgun.

## Dati demo (seed)

Se la tabella `users` è vuota, all'avvio vengono creati:

| Utente | Ruolo |
|---|---|
| `admin@msl.demo` | ADMIN |
| `manager@msl.demo` | MANAGER |
| `tecnico1@msl.demo` | TECNICO |
| `tecnico2@msl.demo` | TECNICO |

La password è quella di `SEED_PASSWORD` (default `Demo-Password-1`). Sono creati anche 1 stabilimento, 2 aree, 3 macchine (PLC, robot, inverter), 3 ricambi (uno sotto scorta) e 3 ordini di lavoro (correttivo, preventivo, miglioria). Su un database già popolato il seed non fa nulla. **Cambiare o disattivare gli utenti demo in qualsiasi ambiente reale.**

## Modello dati

16 tabelle. Il modello usa due gerarchie di ereditarietà `JOINED` (una tabella comune più una tabella per sottotipo).

- `Asset` (macchina) → `PlcAsset`, `RobotAsset`, `DriveAsset`. Ogni sottotipo ha campi propri (firmware, assi e portata, potenza e corrente). Una macchina è sempre di un tipo preciso.
- `WorkOrder` (ordine) → `CorrectiveOrder` (causa e minuti di fermo), `PreventiveOrder` (frequenza e prossima scadenza), `ImprovementOrder` (costo stimato e motivazione). I campi specifici sono validati per tipo.

Altre entità: `User`, `Plant`, `Area`, `Intervention`, `SparePart`, `PartUsage` (ricambi usati in un intervento), `Comment`, `Attachment`.

Gli id sono UUID. Ciclo di vita di un ordine: `APERTO → ASSEGNATO → IN_LAVORAZIONE → COMPLETATO → CHIUSO` (da `COMPLETATO` si può tornare in lavorazione; `CHIUSO` è definitivo).

### Diagramma ER

```mermaid
erDiagram
    PLANT ||--o{ AREA : contiene
    AREA ||--o{ ASSET : ospita
    ASSET ||--o| PLC_ASSET : "è un"
    ASSET ||--o| ROBOT_ASSET : "è un"
    ASSET ||--o| DRIVE_ASSET : "è un"
    ASSET ||--o{ WORK_ORDER : "ha ordini"
    WORK_ORDER ||--o| CORRECTIVE_ORDER : "è un"
    WORK_ORDER ||--o| PREVENTIVE_ORDER : "è un"
    WORK_ORDER ||--o| IMPROVEMENT_ORDER : "è un"
    USER ||--o{ WORK_ORDER : "crea (createdBy)"
    USER |o--o{ WORK_ORDER : "è assegnato (assignedTo)"
    WORK_ORDER ||--o{ INTERVENTION : richiede
    USER ||--o{ INTERVENTION : "esegue (technician)"
    INTERVENTION ||--o{ PART_USAGE : usa
    SPARE_PART ||--o{ PART_USAGE : "è usato in"
    WORK_ORDER ||--o{ COMMENT : "ha commenti"
    USER ||--o{ COMMENT : scrive
    WORK_ORDER ||--o{ ATTACHMENT : "ha allegati"
    USER ||--o{ ATTACHMENT : carica
```

Le righe "è un" indicano l'ereditarietà `JOINED`: la tabella del sottotipo ha come chiave primaria quella della tabella comune.

### Stati di un ordine

```mermaid
stateDiagram-v2
    [*] --> APERTO
    APERTO --> ASSEGNATO: assegna tecnico
    ASSEGNATO --> IN_LAVORAZIONE: inizio lavoro
    IN_LAVORAZIONE --> COMPLETATO: fine lavoro
    COMPLETATO --> IN_LAVORAZIONE: rimandato indietro
    COMPLETATO --> CHIUSO: verifica del manager
    CHIUSO --> [*]
```

### Autenticazione JWT

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant F as JwtAuthFilter
    participant S as Controller + @PreAuthorize
    C->>A: POST /api/auth/login (email, password)
    A-->>C: token JWT firmato (email e ruolo)
    C->>F: richiesta con Authorization: Bearer token
    F->>F: verifica firma e scadenza
    F->>S: utente autenticato con il suo ruolo
    S-->>C: 200 se il ruolo basta, 403 altrimenti
    Note over F,C: senza token valido risponde 401
```

## Ruoli e permessi

| Ruolo | Cosa può fare |
|---|---|
| `TECNICO` | vede solo gli ordini suoi (assegnati o creati da lui), apre ordini correttivi, porta il suo ordine in lavorazione e a completato, registra interventi sul proprio ordine, commenta |
| `MANAGER` | gestisce stabilimenti, aree, macchine e ricambi, crea e assegna ordini, chiude gli ordini, vede utenti e statistiche |
| `ADMIN` | tutto, più eliminazioni, cambio ruolo degli utenti |

In registrazione ogni utente è `TECNICO`: il ruolo non si sceglie via API.

## Panoramica delle API

Tutte le risposte sono JSON. Le liste sono paginate (`page`, `size`, `sort=campo,asc|desc`) e restituiscono `content`, `page`, `size`, `totalElements`, `totalPages`.

| Area | Endpoint principali |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Utenti | `GET /api/users/me`, `GET /api/users`, `PATCH /api/users/{id}/role`, `POST` e `DELETE /api/users/me/profile-image` |
| Stabilimenti | `/api/plants` (CRUD, filtro `name`) |
| Aree | `/api/areas` (CRUD, filtri `plantId`, `name`) |
| Macchine | `/api/assets` (CRUD, filtri `type`, `status`, `areaId`, `plantId`, `q`) |
| Ricambi | `/api/spare-parts` (CRUD, filtri `q`, `belowMinStock`) |
| Ordini | `/api/work-orders` (CRUD, filtri `status`, `priority`, `type`, `assetId`, `assignedToId`, `from`, `to`, `q`), `PATCH /{id}/assign`, `PATCH /{id}/status` |
| Interventi | `GET`, `POST /api/work-orders/{id}/interventions` |
| Commenti | `GET`, `POST /api/work-orders/{id}/comments` |
| Allegati | `GET`, `POST /api/work-orders/{id}/attachments` (multipart, campo `file`), `DELETE /api/attachments/{id}` |
| Statistiche | `GET /api/stats/hours-by-technician`, `mttr-by-asset`, `top-failing-assets`, `failures-by-temperature`, `low-stock` (solo ADMIN e MANAGER) |

### Query con aggregazioni

Le statistiche usano query SQL native con JOIN, `GROUP BY`, `SUM`, `AVG` e `COUNT`:

- ore lavorate per tecnico in un periodo (`from`, `to`);
- MTTR per macchina sugli ordini correttivi chiusi;
- macchine con più guasti e minuti di fermo (`limit` da 1 a 100);
- guasti per fascia di temperatura ambiente (<15, 15-25, 25-35, >=35 °C) con fermo medio, usando la temperatura salvata alla creazione del correttivo;
- ricambi sotto scorta minima, con la quantità mancante.

### Gestione errori

Ogni errore ha la stessa forma:

```json
{
  "timestamp": "2026-12-26T06:24:33",
  "status": 400,
  "error": "Bad Request",
  "message": "Validazione fallita",
  "path": "/api/plants",
  "fieldErrors": { "name": "Il nome è obbligatorio" }
}
```

Codici usati: 400 (validazione, parametri o ordinamento non validi), 401 (token assente o non valido), 403 (ruolo insufficiente o ordine non accessibile), 404, 409 (conflitto: duplicati, passaggio di stato non valido, giacenza insufficiente, ordine chiuso), 413 (file troppo grande), 415 (tipo di file o Content-Type non supportato), 500 (errore generico senza dettagli interni).

Limite noto: la risposta 401 prodotta dal filtro di sicurezza ha solo lo status, senza corpo JSON.

## Integrazioni di terze parti

- **Cloudinary**: foto profilo dell'utente (aggiornabile dopo la registrazione) e allegati degli ordini. Sono ammessi `image/png`, `image/jpeg`, `image/webp` e `application/pdf`, fino a 5 MB. Il tipo viene controllato dal server.
- **Mailgun**: email al tecnico quando gli viene assegnato un ordine. L'invio avviene dopo il commit della transazione e un errore del provider non blocca l'assegnazione (viene solo registrato nel log).

- **Open-Meteo** (nessuna chiave richiesta): alla creazione di un ordine correttivo il server ricava le coordinate della città dello stabilimento (Geocoding API) e legge la temperatura attuale (Forecast API), salvandola in `ambientTemperature`. Le coordinate sono in cache, i timeout sono di 3 secondi e un errore del servizio non blocca la creazione (la temperatura resta vuota). Il dato alimenta la statistica `failures-by-temperature`.

## GraphQL (sola lettura)

`POST /graphql` (stesso token JWT, solo ADMIN e MANAGER) espone le query `assets(status, search)` e `workOrders(status, priority)`: il client sceglie i campi da ricevere. Esempio: `{ workOrders(status: "APERTO") { title priority assetCode } }`. Gli errori di autorizzazione GraphQL arrivano con HTTP 200 e il dettaglio nel campo `errors`. Lo schema è in `src/main/resources/graphql/schema.graphqls`.

## Test automatici

Test unitari su macchina a stati degli ordini e JWT: `./mvnw test` (il test `contextLoads` richiede il database raggiungibile).

## Sicurezza

- Password salvate con hash BCrypt, mai in chiaro e mai restituite dalle API.
- JWT firmato (HMAC) con scadenza di 1 ora (`jwt.expiration-ms`). Header richiesto: `Authorization: Bearer <token>`.
- Sessioni disattivate (stateless), CSRF disattivato perché non si usano cookie.
- A ogni richiesta il ruolo viene riletto dal database: un cambio di ruolo o la cancellazione dell'utente ha effetto immediato anche con un token non scaduto.
- Autorizzazione a due livelli: `@PreAuthorize` per ruolo sugli endpoint, controlli di proprietà nel service (un tecnico non accede agli ordini altrui, né a commenti, interventi e allegati).
- Validazione di ogni input con Jakarta Validation e gestione centralizzata degli errori (`@RestControllerAdvice`): nessuno stack trace verso il client.
- La giacenza di magazzino è protetta da lock pessimistico e transazione: se un ricambio non basta, l'intervento viene annullato per intero.
- Nessun segreto nel repository: credenziali in `env.properties` o variabili d'ambiente (`.gitignore` esclude `env.properties` e `.env`).
- Il ruolo non è modificabile in registrazione né dal proprio utente.

### Logout

L'autenticazione è stateless, quindi non c'è un endpoint di logout: si elimina il token lato client. Un token resta valido fino alla scadenza (1 ora). Una revoca immediata richiederebbe una blacklist o un refresh token revocabile, non implementati.

## Collection Postman

File: `postman/MSL-Maintenance.postman_collection.json` (108 richieste con test automatici, in 13 cartelle).

1. Importare il file in Postman.
2. Avviare l'applicazione su un database vuoto, così il seed crea gli utenti demo.
3. Eseguire la collection con il Collection Runner, nell'ordine delle cartelle. I token si ottengono da soli e gli id vengono salvati nelle variabili della collection (`baseUrl` è `http://localhost:8080`).
4. Per le richieste di upload (immagine profilo, allegato) selezionare a mano il file da `postman/test-files/` (`sample.png`, oppure `sample.txt` per il test del tipo non ammesso). Richiedono le credenziali Cloudinary.

Le richieste che dipendono da Mailgun (assegnazione) funzionano anche senza credenziali: l'email viene solo saltata.

## Sviluppi futuri

- Test automatici di integrazione.
- Blacklist dei token per il logout.
