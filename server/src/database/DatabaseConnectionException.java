package database;

/**
 * Eccezione personalizzata lanciata in caso di fallimento della connessione 
 * o di errori durante l'accesso al database.
 */
public class DatabaseConnectionException extends Exception {
    
	/**
	 * Costruisce un'eccezione con un messaggio di dettaglio.
	 * 
	 * @param msg il messaggio che descrive l'errore di connessione
	 */
    public DatabaseConnectionException(String msg) {
        super(msg);
    }
}