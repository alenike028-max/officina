# Officina - gestione veicoli

Applicazione web per gestire i veicoli presenti in un'officina: registrazione degli ingressi, avanzamento dello stato di lavorazione, storico per targa, ricerca dei veicoli presenti in una data ed esportazione in Excel dei veicoli presenti oggi.

Progetto didattico del corso Full Stack Developer.

## Funzionalità

- Elenco dei veicoli **attualmente presenti** in officina con targa, dati del proprietario, data di ingresso, stato e date di lavorazione
- **Registrazione** di un nuovo ingresso (stato iniziale *Arrivato*)
- **Cambio di stato** con aggiornamento automatico delle date collegate
- **Storico** di un veicolo cercando per targa
- Veicoli **presenti in una data** specifica
- **Note** sui lavori eseguiti per ogni ingresso, modificabili in qualsiasi momento
- **Export Excel** (.xlsx) dei veicoli presenti oggi
- Tutti i dati sono salvati su **PostgreSQL**

## Tecnologie

| Parte | Tecnologia |
|---|---|
| Backend | Java 21, Quarkus 3.33 (Quarkus REST, Hibernate ORM con Panache, Hibernate Validator) |
| Frontend | Template Qute generati lato server |
| Database | PostgreSQL, gestito con DataGrip |
| Excel | Apache POI |
| Build | Maven (wrapper `mvnw` incluso) |

## Struttura del progetto

```
officina/
├── database/
│   ├── schema.sql            creazione delle tabelle
│   ├── aggiorna-note.sql     aggiunge la colonna note a un database già creato
│   └── dati-esempio.sql      dati di prova (facoltativo)
└── src/main/
    ├── java/it/fina/officina/
    │   ├── persistence/
    │   │   ├── entity/       entity JPA ed enum degli stati
    │   │   └── repository/   repository Panache con le query
    │   ├── service/          logica dell'applicazione ed export Excel
    │   └── web/              resource REST, pagine Qute e gestione errori
    │       └── model/        DTO di richiesta e risposta
    └── resources/
        ├── application.properties
        ├── templates/        template Qute
        └── META-INF/resources/stile.css
```

La logica sta solo nel package `service`: le resource ricevono la richiesta, chiamano il service e trasformano il risultato in DTO; i repository fanno solo le query. Le API REST e le pagine Qute usano lo stesso `OfficinaService`, quindi le regole sono scritte una volta sola.

## Modello dei dati

```
proprietario 1 ──── N veicolo 1 ──── N ingresso
```

- **proprietario**: nome, cognome, telefono, email (facoltativa)
- **veicolo**: targa (unica) e proprietario attuale
- **ingresso**: ogni volta che un veicolo entra in officina, con stato, date e note sui lavori eseguiti

Il veicolo è separato dai suoi ingressi: così un nuovo ingresso non cancella quelli precedenti e lo storico è semplicemente l'elenco degli ingressi di una targa. Anche le note stanno sull'ingresso e non sul veicolo, perché ogni volta il lavoro è diverso: nello storico si vede cosa è stato fatto a ogni visita.

### Stati e date

Gli stati vanno sempre avanti di un passo alla volta:

| Stato | Data impostata automaticamente |
|---|---|
| Arrivato | data di ingresso |
| Accettato | - |
| In lavorazione | data di inizio lavorazione |
| Pronto | data di fine lavorazione |
| Ritirato | data di ritiro |

### Vincoli nel database

Oltre ai controlli nel service, lo schema impedisce dati incoerenti anche se si scrive direttamente sul database:

- `ck_ingresso_stato`: sono ammessi solo i cinque stati previsti
- `ck_ingresso_date_coerenti_con_stato`: una data è presente se e solo se lo stato l'ha raggiunta (per esempio *Pronto* richiede la data di fine lavorazione)
- `ck_ingresso_ordine_date`: le date sono in ordine cronologico
- `ux_ingresso_aperto_per_veicolo`: un veicolo non può avere due ingressi non ancora ritirati

## Installazione

### Prerequisiti

- JDK 21 o superiore (con la variabile `JAVA_HOME` impostata)
- PostgreSQL in esecuzione su `localhost:5432`
- DataGrip (o un altro client SQL)
- Git

Maven non va installato: si usa il wrapper `mvnw` incluso nel progetto.

### 1. Database

In DataGrip, collegati a PostgreSQL con l'utente `postgres` ed esegui (scegli tu la password):

```sql
CREATE USER officina_app WITH PASSWORD 'la-tua-password';
CREATE DATABASE officina OWNER officina_app;
```

Poi crea una nuova connessione con l'utente `officina_app` sul database `officina` e da lì esegui:

1. `database/schema.sql` per creare le tabelle (se il database era stato creato prima dell'aggiunta delle note, basta eseguire `database/aggiorna-note.sql`)
2. `database/dati-esempio.sql` se vuoi qualche dato di prova

Le tabelle vanno create con `officina_app`, così l'applicazione ne è proprietaria e ha i permessi per scriverci.

### 2. Password del database

Crea nella cartella principale del progetto un file `.env` con:

```
DB_PASSWORD=la-tua-password
```

Se PostgreSQL non è sulla porta predefinita 5432, aggiungi anche la porta:

```
DB_PORT=5433
```

Il file `.env` è escluso da Git: la password non finisce nel repository. Il resto della configurazione è in `src/main/resources/application.properties`.

### 3. Avvio

Windows:
```powershell
.\mvnw.cmd quarkus:dev
```

Linux / macOS:
```bash
./mvnw quarkus:dev
```

L'applicazione si apre su <http://localhost:8080>.

All'avvio Hibernate controlla che le tabelle corrispondano alle entity (`validate`) ma non le modifica: se manca una tabella l'avvio si ferma con un errore che dice quale.

## Uso delle pagine

| Pagina | Cosa fa |
|---|---|
| `/` | veicoli presenti adesso, con le note modificabili, il pulsante per passare allo stato successivo e l'export Excel |
| `/nuovo` | registrazione di un nuovo ingresso, con note facoltative |
| `/storico` | storico di un veicolo per targa |
| `/data` | veicoli presenti in un giorno scelto |

## API REST

Tutte le API rispondono in JSON (tranne l'export Excel).

| Metodo | Percorso | Descrizione | Risposte |
|---|---|---|---|
| GET | `/api/ingressi/presenti` | veicoli presenti adesso | 200 |
| GET | `/api/ingressi?data=2026-12-16` | veicoli presenti in un giorno | 200, 400 |
| GET | `/api/ingressi/{id}` | dettaglio di un ingresso | 200, 404 |
| POST | `/api/ingressi` | registra un ingresso | 201, 400, 409 |
| PATCH | `/api/ingressi/{id}/stato` | passa allo stato successivo | 200, 400, 404, 409 |
| PUT | `/api/ingressi/{id}/note` | sostituisce le note sui lavori eseguiti | 200, 400, 404 |
| GET | `/api/veicoli/{targa}/storico` | storico di un veicolo | 200, 404 |
| GET | `/api/ingressi/presenti-oggi/excel` | file Excel dei presenti oggi | 200 |

### Codici di risposta

| Codice | Quando |
|---|---|
| 200 OK | richiesta riuscita |
| 201 Created | ingresso registrato (l'header `Location` contiene l'indirizzo del nuovo ingresso) |
| 400 Bad Request | dati mancanti o non validi (targa in formato sbagliato, data non valida...) |
| 404 Not Found | ingresso o targa inesistente |
| 409 Conflict | operazione non consentita: veicolo già presente, salto di stato, veicolo già ritirato |

Gli errori 404 e 409, e i 400 sul parametro `data`, restituiscono un corpo come questo:

```json
{ "stato": 409, "messaggio": "Il veicolo AB123CD è già presente in officina" }
```

Per i 400 di validazione del corpo (per esempio una targa nel formato sbagliato) la risposta contiene l'elenco dei campi non validi con il relativo messaggio.

### Esempi

Registrare un ingresso:

```http
POST /api/ingressi
Content-Type: application/json

{
  "targa": "ZZ999ZZ",
  "nome": "Anna",
  "cognome": "Neri",
  "telefono": "3201112233",
  "email": "anna.neri@email.it",
  "note": "Controllo freni, rumore in frenata"
}
```

Risposta `201 Created`:

```json
{
  "id": 5,
  "targa": "ZZ999ZZ",
  "proprietario": { "nome": "Anna", "cognome": "Neri", "telefono": "3201112233", "email": "anna.neri@email.it" },
  "stato": "ARRIVATO",
  "prossimoStato": "ACCETTATO",
  "dataIngresso": "2026-12-16T11:30:00",
  "dataInizioLavorazione": null,
  "dataFineLavorazione": null,
  "dataRitiro": null,
  "note": "Controllo freni, rumore in frenata"
}
```

Cambiare stato:

```http
PATCH /api/ingressi/5/stato
Content-Type: application/json

{ "stato": "ACCETTATO" }
```

Valori possibili di `stato`: `ARRIVATO`, `ACCETTATO`, `IN_LAVORAZIONE`, `PRONTO`, `RITIRATO`.

Aggiornare le note sui lavori:

```http
PUT /api/ingressi/5/note
Content-Type: application/json

{ "note": "Sostituite pastiglie freni anteriori" }
```

Le note sono facoltative (massimo 1000 caratteri). Inviando note vuote quelle presenti vengono cancellate.

Da PowerShell si possono provare con `curl.exe`, per esempio:

```powershell
curl.exe http://localhost:8080/api/ingressi/presenti
curl.exe http://localhost:8080/api/veicoli/AB123CD/storico
```

## Regole e scelte

- **Targa**: formato italiano `AB123CD`. Viene salvata in maiuscolo e senza spazi o trattini, quindi `ab 123 cd` e `AB-123-CD` sono la stessa targa.
- **Proprietario**: se esiste già un proprietario con stesso nome, cognome e telefono viene riusato, altrimenti ne viene creato uno nuovo. Se un veicolo rientra con un proprietario diverso, il veicolo viene associato al nuovo proprietario.
- **Presente in una data**: un veicolo era presente nel giorno X se è entrato prima della fine di X e non era ancora stato ritirato all'inizio di X. Quindi conta anche un veicolo ritirato durante quel giorno.
- **Export "presenti oggi"**: usa la stessa regola, applicata alla data di oggi.
- **Date**: sono salvate come data e ora locali (`TIMESTAMP` senza fuso orario), perché l'officina lavora in un solo luogo.

## Test manuali

Casi da provare dopo aver caricato `dati-esempio.sql`:

| Prova | Risultato atteso |
|---|---|
| Nuovo ingresso con targa nuova | 201, il veicolo compare tra i presenti con stato *Arrivato* |
| Nuovo ingresso di `AB123CD` (già in officina) | 409 |
| Targa `123` o campi obbligatori vuoti | 400 con i messaggi di errore |
| Passaggio da *Arrivato* a *Accettato* | 200 |
| Salto da *Arrivato* a *Pronto* | 409 |
| Cambio stato di un ingresso ritirato | 409 |
| Cambio stato di un id inesistente | 404 |
| Ritiro di un veicolo | sparisce dai presenti, resta nello storico con la data di ritiro |
| Rientro di un veicolo ritirato | 201, nello storico ci sono due ingressi |
| Storico di una targa inesistente | 404 |
| Presenti in `2026-11-04` | compare `AB123CD` (ingresso del 3 novembre, ritirato il 5) |
| Data `16-12-2026` o mancante | 400 |
| Salvataggio delle note su un ingresso | 200, le note compaiono nella pagina, nello storico e nell'Excel |
| Note più lunghe di 1000 caratteri | 400 |
| Export Excel | si scarica `veicoli-presenti-AAAA-MM-GG.xlsx` con i veicoli di oggi |

## Possibili estensioni

- Storico dei singoli cambi di stato (chi e quando)
- Dati del veicolo (marca, modello)
- Gestione degli utenti e dei ruoli
- Test automatici con `@QuarkusTest`
