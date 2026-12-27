package tree;

import java.util.ArrayList;
import java.util.List;
import data.Attribute;
import data.Data;

/**
 * Nodo di split dell'albero di decisione. Modella l'operazione di suddivisione (split)
 * dei dati basata sui valori di un attributo. 
 * Implementa Comparable (per l'ordinamento nel TreeSet) e Serializable.
 */
public abstract class SplitNode extends Node implements Comparable<SplitNode>, java.io.Serializable {
    
    /** 
     * Classe interna che modella le informazioni di un singolo ramo 
     * originato dallo split del nodo.
     */
    public class SplitInfo implements java.io.Serializable {
        Object splitValue;
        int beginIndex;
        int endIndex;
        int numberChild;
        String comparator = "=";
        
        /**
         * Costruttore per split discreti (utilizza l'operatore di uguaglianza "=" di default).
         * 
         * @param splitValue Il valore su cui avviene il taglio.
         * @param beginIndex Indice di inizio nel dataset.
         * @param endIndex Indice di fine nel dataset.
         * @param numberChild L'ID numerico che identifica questo ramo/figlio.
         */
        SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild) {
            this.splitValue = splitValue;
            this.beginIndex = beginIndex;
            this.endIndex = endIndex;
            this.numberChild = numberChild;
        }

        /**
         * Costruttore per split continui. Permette di specificare il comparatore relazionale.
         * 
         * @param splitValue Il valore numerico della soglia di taglio.
         * @param beginIndex Indice di inizio nel dataset.
         * @param endIndex Indice di fine nel dataset.
         * @param numberChild L'ID numerico del figlio.
         * @param comparator L'operatore matematico usato (es. "&lt;=", "&gt;").
         */
        SplitInfo(Object splitValue, int beginIndex, int endIndex, int numberChild, String comparator) {
            this.splitValue = splitValue;
            this.beginIndex = beginIndex;
            this.endIndex = endIndex;
            this.numberChild = numberChild;
            this.comparator = comparator;
        }
        
        /** @return L'indice di inizio del blocco di dati gestito dal ramo. */
        public int getBeginindex() { return beginIndex; }
        
        /** @return L'indice di fine del blocco di dati gestito dal ramo. */
        public int getEndIndex() { return endIndex; }
        
        /** @return Il valore di split o la soglia associata al ramo. */
        public Object getSplitValue() { return splitValue; }
        
        /** @return L'operatore di confronto matematico o logico. */
        public String getComparator() { return comparator; }
        
        @Override
        public String toString() {
            return "child " + numberChild + " split value" + comparator + splitValue + "[Examples:" + beginIndex + "-" + endIndex + "]";
        }
    }

    /** L'attributo che causa la separazione in rami all'interno di questo nodo. */
    private Attribute attribute;    
    
    /** Lista dinamica contenente le informazioni (SplitInfo) di ciascun ramo generato. */
    protected List<SplitInfo> mapSplit = new ArrayList<SplitInfo>();
    
    /** Somma della varianza calcolata per i blocchi figli derivati. */
    private double splitVariance;
        
    /**
     * Genera le istanze SplitInfo definendo i rami del nodo in base all'attributo di test.
     * Deve essere implementato diversamente per attributi continui e discreti.
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param beginExampleIndex L'indice iniziale del blocco.
     * @param endExampleIndex L'indice finale del blocco.
     * @param attribute L'attributo testato.
     */
    abstract void setSplitInfo(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute);
    
    /**
     * Dato un valore di test, calcola l'indice del ramo a cui il valore dovrebbe essere destinato.
     * 
     * @param value Il valore assunto dall'attributo in un nuovo esempio.
     * @return L'ID (indice numerico) del ramo figlio.
     */
    abstract int testCondition(Object value);
    
    /**
     * Costruttore: ordina i dati rispetto all'attributo, invoca il calcolo dello split
     * e valuta la varianza dello split (la somma delle varianze dei futuri nodi foglia).
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param beginExampleIndex L'indice iniziale del sottoinsieme.
     * @param endExampleIndex L'indice finale del sottoinsieme.
     * @param attribute L'attributo da cui originare lo split.
     */
    public SplitNode(Data trainingSet, int beginExampleIndex, int endExampleIndex, Attribute attribute) {
        super(trainingSet, beginExampleIndex, endExampleIndex);
        this.attribute = attribute;
        trainingSet.sort(attribute, beginExampleIndex, endExampleIndex);
        setSplitInfo(trainingSet, beginExampleIndex, endExampleIndex, attribute);
        
        splitVariance = 0;
        for(int i = 0; i < mapSplit.size(); i++) {
            double localVariance = new LeafNode(trainingSet, mapSplit.get(i).getBeginindex(), mapSplit.get(i).getEndIndex()).getVariance();
            splitVariance += localVariance;
        }
    }
    
    /** @return L'attributo testato in questo nodo. */
    public Attribute getAttribute() { return attribute; }
    
    @Override
    public double getVariance() { return splitVariance; }
    
    @Override
    public int getNumberOfChildren() { return mapSplit.size(); }
    
    /**
     * Restituisce le informazioni (SplitInfo) di un ramo generato dallo split.
     * 
     * @param child L'indice progressivo del ramo.
     * @return L'oggetto SplitInfo contenente i dettagli del ramo.
     */
    public SplitInfo getSplitInfo(int child) { return mapSplit.get(child); }

    /**
     * Costruisce una stringa interrogativa (Query) che mostra all'utente 
     * le scelte disponibili (rami di split) durante la fase di predizione.
     * 
     * @return La stringa formattata inviata al Client.
     */
    public String formulateQuery() {
        String query = "";
        for (int i = 0; i < mapSplit.size(); i++) {
            query += i + ":" + attribute.getName() + mapSplit.get(i).getComparator() + mapSplit.get(i).getSplitValue() + "\n";
        }
        return query;
    }

    @Override
    public String toString() {
        String v = "SPLIT\nattribute=" + attribute.getName() + " Nodo: " + super.toString() + " Split Variance: " + getVariance() + "\n";
        for(int i = 0; i < mapSplit.size(); i++) {
            v += "\t" + mapSplit.get(i) + "\n";
        }
        return v;
    }

    /**
     * Confronta due SplitNode in base alla loro varianza (SSE) per stabilire l'ordinamento nel TreeSet.
     * In caso di varianza identica, usa l'ordine alfabetico del nome dell'attributo come spareggio 
     * per evitare la rimozione involontaria di nodi dal set.
     * 
     * @param o Il nodo SplitNode con cui eseguire il confronto.
     * @return 1 se questo nodo ha varianza maggiore, -1 se minore, oppure il risultato del confronto fra nomi.
     */
    @Override
    public int compareTo(SplitNode o) {
        int result = Double.compare(this.splitVariance, o.splitVariance);
        if (result == 0) {
            return this.attribute.getName().compareTo(o.attribute.getName());
        }
        return result;
    }
}