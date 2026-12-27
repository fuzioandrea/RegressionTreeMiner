# Regression Tree Miner

Applicazione client-server in Java che apprende **alberi di regressione** da un insieme di dati e li usa per fare previsioni a distanza.

Progetto del corso di **Metodi Avanzati di Programmazione**, Corso di Laurea in Informatica, Università degli Studi di Bari «Aldo Moro», a.a. 2025/2026.

## Cosa fa

- **Server multithread** (`MultiServer`, `ServerOneClient`) che accetta più client in parallelo tramite socket TCP/IP.
- **Apprendimento dell'albero**: a ogni nodo sceglie il test che riduce di più l'errore quadratico (SSE), con attributi discreti e continui.
- **Training set da database**: i dati vengono letti da MySQL tramite JDBC.
- **Salvataggio e caricamento** degli alberi già calcolati tramite serializzazione su file (`.dmp`).
- **Eccezioni personalizzate** (`TrainingDataException`, `EmptySetException`, `DatabaseConnectionException`) che segnalano gli errori al client senza bloccare il sistema.
- **Previsione**: il client naviga l'albero rispondendo alle domande del server e riceve il valore previsto.

## Estensione: interfaccia grafica

Oltre al client da console del progetto base, il progetto include un client con interfaccia grafica in **Java Swing**:

- schermata di connessione in cui si inseriscono indirizzo IP e porta del server;
- scelta tra «Apprendi da Database» e «Carica da File»;
- area di predizione in stile console dove si rispondono le domande del server;
- comunicazione di rete in background con `SwingWorker`, così l'interfaccia non si blocca durante le attese;
- errori del server mostrati in finestre di dialogo (`JOptionPane`).

## Struttura del repository

| Cartella | Contenuto |
| --- | --- |
| `server/` | Server: albero di regressione, accesso al database, gestione dei client |
| `client-console/` | Client da riga di comando (progetto base) |
| `client-gui/` | Client con interfaccia grafica Swing (estensione) |
| `database/` | Script SQL che crea il database `MapDB`, l'utente e la tabella di esempio |
| `docs/` | Relazioni tecniche, guide utente, casi di test e diagrammi UML |

## Tecnologie

Java (JDK 21), socket TCP/IP, multithreading, JDBC, MySQL, serializzazione, Java Swing, Eclipse.

## Come avviarlo

1. Esegui `database/script_database.sql` in MySQL: crea il database `MapDB`, l'utente locale `MapUser` e la tabella di esempio `provaC`.
2. Importa le cartelle `server` e `client-gui` (oppure `client-console`) in Eclipse come progetti esistenti.
3. Avvia il server: resta in ascolto sulla porta 8080.
4. Avvia il client e collegati a `localhost`, porta `8080`.

I dettagli e gli esempi di esecuzione sono nelle guide utente in `docs/`.
