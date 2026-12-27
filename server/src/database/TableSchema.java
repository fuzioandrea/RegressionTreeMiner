package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/**
 * Modella lo schema di una tabella all'interno di un database relazionale.
 * Contiene l'elenco delle colonne che formano la struttura della tabella,
 * mappando i tipi SQL nei tipi standard utilizzati in Java per il programma.
 */
public class TableSchema implements Iterable<Column> {
	
	/** Lista delle colonne che compongono lo schema della tabella. */
	private List<Column> tableSchema = new ArrayList<Column>();
	
	/**
	 * Inizializza lo schema leggendo i metadati della tabella dal database.
	 * Crea le corrispondenze tra i tipi SQL del database e i tipi interni (es. "number", "string").
	 * 
	 * @param db l'oggetto DbAccess per l'accesso al database
	 * @param tableName il nome della tabella di cui estrarre lo schema
	 * @throws SQLException se si verifica un errore durante la lettura dei metadati dal database
	 */
	public TableSchema(DbAccess db, String tableName) throws SQLException {
		
		HashMap<String,String> mapSQL_JAVATypes = new HashMap<String, String>();
	
		mapSQL_JAVATypes.put("CHAR", "string");
		mapSQL_JAVATypes.put("VARCHAR", "string");
		mapSQL_JAVATypes.put("LONGVARCHAR", "string");
		mapSQL_JAVATypes.put("BIT", "string");
		mapSQL_JAVATypes.put("SHORT", "number");
		mapSQL_JAVATypes.put("INT", "number");
		mapSQL_JAVATypes.put("LONG", "number");
		mapSQL_JAVATypes.put("FLOAT", "number");
		mapSQL_JAVATypes.put("DOUBLE", "number");
		
		Connection con = db.getConnection();
		DatabaseMetaData meta = con.getMetaData();
	    ResultSet res = meta.getColumns(null, null, tableName, null);
		   
	    while (res.next()) {
	    	if(mapSQL_JAVATypes.containsKey(res.getString("TYPE_NAME"))) {
	    		tableSchema.add(new Column(
	    				res.getString("COLUMN_NAME"),
	    				mapSQL_JAVATypes.get(res.getString("TYPE_NAME"))
	    		));
	    	}
	    }
	    res.close();
	}
	  
	/**
	 * Restituisce il numero totale di attributi (colonne) presenti nella tabella.
	 * 
	 * @return la dimensione dello schema (numero di colonne)
	 */
	public int getNumberOfAttributes() {
		return tableSchema.size();
	}
		
	/**
	 * Recupera la colonna specificata dal suo indice numerico.
	 * 
	 * @param index l'indice della colonna da restituire
	 * @return l'oggetto Column all'indice specificato
	 */
	public Column getColumn(int index) {
		return tableSchema.get(index);
	}

	/**
	 * Restituisce un iteratore sulle colonne dello schema della tabella.
	 * 
	 * @return un Iterator sugli oggetti Column che compongono lo schema
	 */
	@Override
	public Iterator<Column> iterator() {
		return tableSchema.iterator();
	}
}