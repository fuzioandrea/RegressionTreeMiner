package data;

import java.sql.SQLException;
import java.util.LinkedList;
import java.util.List;
import java.util.TreeSet;

import database.Column;
import database.DatabaseConnectionException;
import database.DbAccess;
import database.EmptySetException;
import database.Example;
import database.TableData;
import database.TableSchema;

/**
 * Modella il dataset caricandolo dal database MySQL. Supporta sia attributi discreti
 * che attributi numerici continui.
 */
public class Data {
    
    // SOSTITUZIONE DELLA MATRICE CON LA LISTA RICHIESTA DAL PDF
    private List<Example> data = new LinkedList<Example>();
    
    private int numberOfExamples;
    private List<Attribute> explanatorySet = new LinkedList<Attribute>();
    private ContinuousAttribute classAttribute;
    
    /**
     * Costruttore: carica i dati dalla tabella del database e popola la lista degli attributi.
     * @param tableName Nome della tabella nel database.
     * @throws TrainingDataException Se si verificano errori nella connessione o nel formato della tabella.
     */
    public Data(String tableName) throws TrainingDataException {
        DbAccess db = new DbAccess();
        try {
            // 1. Inizializzazione della connessione
            db.initConnection();
            TableSchema tSchema = new TableSchema(db, tableName);
            TableData tableData = new TableData(db);
            
            // 2. Controllo: la tabella deve esistere e avere almeno 2 colonne (1 esplicativa + 1 target)
            if (tSchema.getNumberOfAttributes() < 2) {
                db.closeConnection();
                throw new TrainingDataException("La tabella ha meno di due colonne.");
            }
            
            // 3. Controllo: l'ultimo attributo (target) deve essere numerico
            int targetIndex = tSchema.getNumberOfAttributes() - 1;
            if (!tSchema.getColumn(targetIndex).isNumber()) {
                db.closeConnection();
                throw new TrainingDataException("L'attributo target (ultima colonna) non è numerico.");
            }
            
            // 4. Popolamento dell'explanatorySet leggendo lo schema del DB
            for (int i = 0; i < targetIndex; i++) {
                Column c = tSchema.getColumn(i);
                if (c.isNumber()) {
                    explanatorySet.add(new ContinuousAttribute(c.getColumnName(), i));
                } else {
                    // Se non è numero, è stringa (discreto). Estraiamo i valori distinti
                    TreeSet<String> distinctValues = new TreeSet<String>();
                    for (Object v : tableData.getDistinctColumnValues(tableName, c)) {
                        distinctValues.add((String) v);
                    }
                    explanatorySet.add(new DiscreteAttribute(c.getColumnName(), i, distinctValues));
                }
            }
            
            // 5. Impostazione del classAttribute
            classAttribute = new ContinuousAttribute(tSchema.getColumn(targetIndex).getColumnName(), targetIndex);
            
            // 6. Estrazione dei dati
            this.data = tableData.getTransazioni(tableName);
            
            // 7. Controllo: la tabella non deve avere zero tuple
            if (this.data.isEmpty()) {
                db.closeConnection();
                throw new TrainingDataException("La tabella è vuota (zero tuple).");
            }
            
            this.numberOfExamples = this.data.size();
            
            // 8. Chiusura connessione
            db.closeConnection();
            
        } catch (DatabaseConnectionException | SQLException | EmptySetException e) {
            throw new TrainingDataException("Errore di accesso al database: " + e.getMessage());
        }
    }
    
    /** @return Il numero di esempi presenti nel dataset. */
    public int getNumberOfExamples() { 
        return numberOfExamples; 
    }
    
    /** @return Il numero di attributi indipendenti (esplicativi). */
    public int getNumberOfExplanatoryAttributes() { 
        return explanatorySet.size(); 
    }
    
    /** * Restituisce il valore target per un dato esempio.
     * Modificato per leggere dalla lista "data" invece che dalla vecchia matrice.
     * @param exampleIndex Indice della riga.
     * @return Il valore della classe target.
     */
    public Double getClassValue(int exampleIndex) { 
        return (Double) data.get(exampleIndex).get(explanatorySet.size()); 
    }
    
    /**
     * Restituisce il valore di un attributo per un dato esempio.
     * Modificato per leggere dalla lista "data".
     * @param exampleIndex Indice della riga.
     * @param attributeIndex Indice della colonna.
     * @return Il valore dell'attributo.
     */
    public Object getExplanatoryValue(int exampleIndex, int attributeIndex) { 
        return data.get(exampleIndex).get(attributeIndex); 
    }
    
    /**
     * Restituisce l'oggetto Attribute corrispondente a un indice.
     * @param index L'indice dell'attributo.
     * @return L'attributo esplicativo.
     */
    public Attribute getExplanatoryAttribute(int index) { 
        return explanatorySet.get(index); 
    }
    
    /** @return L'attributo continuo target (la classe da predire). */
    public ContinuousAttribute getClassAttribute() { 
        return classAttribute; 
    }

    /**
     * Avvia l'ordinamento (Quicksort) in base all'attributo specificato.
     * @param attribute L'attributo su cui basare l'ordinamento.
     * @param beginExampleIndex Indice di inizio.
     * @param endExampleIndex Indice di fine.
     */
    public void sort(Attribute attribute, int beginExampleIndex, int endExampleIndex){
        quicksort(attribute, beginExampleIndex, endExampleIndex);
    }
    
    // SWAP MODIFICATO PER GESTIRE LA LISTA
    private void swap(int i, int j){
        Example temp = data.get(i);
        data.set(i, data.get(j));
        data.set(j, temp);
    }
    
    private int partition(DiscreteAttribute attribute, int inf, int sup){
        int i=inf, j=sup; 
        int med=(inf+sup)/2;
        String x=(String)getExplanatoryValue(med, attribute.getIndex());
        swap(inf,med);
        while (true) {
            while(i<=sup && ((String)getExplanatoryValue(i, attribute.getIndex())).compareTo(x)<=0) i++; 
            while(((String)getExplanatoryValue(j, attribute.getIndex())).compareTo(x)>0) j--;
            if(i<j) swap(i,j);
            else break;
        }
        swap(inf,j);
        return j;
    }

    private int partition(ContinuousAttribute attribute, int inf, int sup){
        int i=inf, j=sup; 
        int med=(inf+sup)/2;
        Double x=(Double)getExplanatoryValue(med, attribute.getIndex());
        swap(inf,med);
        while (true) {
            while(i<=sup && ((Double)getExplanatoryValue(i, attribute.getIndex())).compareTo(x)<=0) i++; 
            while(((Double)getExplanatoryValue(j, attribute.getIndex())).compareTo(x)>0) j--;
            if(i<j) swap(i,j);
            else break;
        }
        swap(inf,j);
        return j;
    }

    private void quicksort(Attribute attribute, int inf, int sup){
        if(sup>=inf){
            int pos;
            if(attribute instanceof DiscreteAttribute)
                pos=partition((DiscreteAttribute)attribute, inf, sup);
            else
                pos=partition((ContinuousAttribute)attribute, inf, sup);
                    
            if ((pos-inf) < (sup-pos+1)) {
                quicksort(attribute, inf, pos-1); 
                quicksort(attribute, pos+1,sup);
            } else {
                quicksort(attribute, pos+1, sup);
                quicksort(attribute, inf, pos-1);
            }
        }
    }
}