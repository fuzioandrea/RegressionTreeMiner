package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * La classe DbAccess gestisce la connessione al database MySQL.
 * Si occupa dell'inizializzazione, della fornitura e della chiusura della connessione.
 */
public class DbAccess {
    private final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver"; 
    private final String DBMS = "jdbc:mysql"; 
    private final String SERVER = "localhost"; 
    private final String DATABASE = "MapDB"; 
    
    private final int PORT = 3306;
    
    private final String USER_ID = "MapUser"; 
    private final String PASSWORD = "map"; 
    private Connection conn; 

    /**
     * Inizializza la connessione al database utilizzando i parametri predefiniti.
     * 
     * @throws DatabaseConnectionException se il driver non viene trovato o se c'è un errore di connessione SQL
     */
    public void initConnection() throws DatabaseConnectionException { 
        try {
            Class.forName(DRIVER_CLASS_NAME);
            String connectionString = DBMS + "://" + SERVER + ":" + PORT + "/" + DATABASE + "?serverTimezone=UTC";
            conn = DriverManager.getConnection(connectionString, USER_ID, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            throw new DatabaseConnectionException("Errore di connessione al database: " + e.getMessage()); 
        }
    }

    /**
     * Restituisce l'oggetto Connection che rappresenta la connessione attiva al database.
     * 
     * @return la connessione al database
     */
    public Connection getConnection() { 
        return conn;
    }

    /**
     * Chiude la connessione al database se essa è attiva.
     * Stampa un messaggio di errore sullo standard output in caso di fallimento.
     */
    public void closeConnection() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.out.println("Errore durante la chiusura: " + e.getMessage());
        }
    }
}