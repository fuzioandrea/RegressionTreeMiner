package database;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Modella l'insieme di transazioni lette da una tabella di un database relazionale.
 */
public class TableData {

	/** Oggetto per la gestione dell'accesso al database. */
	private DbAccess db;
	
	/**
	 * Inizializza la gestione dei dati della tabella con la connessione fornita.
	 * 
	 * @param db l'oggetto DbAccess che gestisce la connessione al database
	 */
	public TableData(DbAccess db) {
		this.db = db;
	}

	/**
	 * Recupera tutte le transazioni (tuple) presenti nella tabella specificata.
	 * 
	 * @param table il nome della tabella nel database
	 * @return una lista di oggetti Example, ciascuno rappresentante una riga della tabella
	 * @throws SQLException se si verifica un errore durante l'esecuzione della query SQL
	 * @throws EmptySetException se la tabella è vuota e non restituisce record
	 */
	public List<Example> getTransazioni(String table) throws SQLException, EmptySetException {
		LinkedList<Example> transSet = new LinkedList<Example>();
		Statement statement;
		TableSchema tSchema = new TableSchema(db, table);
		
		String query = "select ";
		
		for(int i = 0; i < tSchema.getNumberOfAttributes(); i++) {
			Column c = tSchema.getColumn(i);
			if(i > 0)
				query += ",";
			query += c.getColumnName();
		}
		if(tSchema.getNumberOfAttributes() == 0)
			throw new SQLException();
		query += (" FROM " + table);
		
		statement = db.getConnection().createStatement();
		ResultSet rs = statement.executeQuery(query);
		boolean empty = true;
		
		while (rs.next()) {
			empty = false;
			Example currentTuple = new Example();
			for(int i = 0; i < tSchema.getNumberOfAttributes(); i++) {
				if(tSchema.getColumn(i).isNumber())
					currentTuple.add(rs.getDouble(i + 1));
				else
					currentTuple.add(rs.getString(i + 1));
			}
			transSet.add(currentTuple);
		}
		rs.close();
		statement.close();
		
		if(empty) 
			throw new EmptySetException();
		
		return transSet;
	}

	/**
	 * Recupera i valori distinti di una specifica colonna della tabella in ordine ascendente.
	 * 
	 * @param table il nome della tabella 
	 * @param column la colonna di cui recuperare i valori distinti
	 * @return un Set contenente i valori unici letti dalla colonna e ordinati
	 * @throws SQLException se si verifica un errore nell'esecuzione della query
	 */
	public Set<Object> getDistinctColumnValues(String table, Column column) throws SQLException {
		Set<Object> distinctValues = new TreeSet<Object>();
		Statement statement = db.getConnection().createStatement();
		String query = "SELECT DISTINCT " + column.getColumnName() + " FROM " + table + " ORDER BY " + column.getColumnName() + " ASC";
		
		ResultSet rs = statement.executeQuery(query);
		while (rs.next()) {
			if (column.isNumber()) {
				distinctValues.add(rs.getDouble(1));
			} else {
				distinctValues.add(rs.getString(1));
			}
		}
		rs.close();
		statement.close();
		return distinctValues;
	}
}