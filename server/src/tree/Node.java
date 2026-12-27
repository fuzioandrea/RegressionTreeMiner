package tree;
import data.Data;

/**
 * Classe astratta che rappresenta un nodo dell'albero di decisione.
 */
public abstract class Node implements java.io.Serializable {
	
    /** Contatore statico globale dei nodi. */
    private static int idNodeCount = 0;
    
    /** ID numerico univoco del nodo. */
    private int idNode;
    
    /** Indice di inizio del sottoinsieme nel dataset. */
    private int beginExampleIndex;
    
    /** Indice di fine del sottoinsieme nel dataset. */
    private int endExampleIndex;
    
    /** Varianza (SSE) calcolata sul sottoinsieme di training. */
    private double variance;

    /**
     * Costruttore. Inizializza gli indici, incrementa l'ID univoco 
     * e calcola la varianza (Sum of Squared Errors - SSE) del blocco di dati.
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param beginExampleIndex L'indice iniziale del blocco.
     * @param endExampleIndex L'indice finale del blocco.
     */
    public Node(Data trainingSet, int beginExampleIndex, int endExampleIndex) {
        this.idNode = idNodeCount++;
        this.beginExampleIndex = beginExampleIndex;
        this.endExampleIndex = endExampleIndex;

        double sumY = 0;
        double sumYSquared = 0;
        int n = (endExampleIndex - beginExampleIndex) + 1;
        
        for (int i = beginExampleIndex; i <= endExampleIndex; i++) {
            double val = trainingSet.getClassValue(i);
            sumY += val;
            sumYSquared += (val * val);
        }
        this.variance = sumYSquared - (Math.pow(sumY, 2) / n);
    }
    
    /** @return L'ID univoco del nodo. */
    public int getIdNode() { return idNode; }
    
    /** @return L'indice iniziale del blocco di esempi nel dataset. */
    public int getBeginExampleIndex() { return beginExampleIndex; }
    
    /** @return L'indice finale del blocco di esempi nel dataset. */
    public int getEndExampleIndex() { return endExampleIndex; }
    
    /** @return La varianza calcolata per questo nodo. */
    public double getVariance() { return variance; }
    
    /** 
     * Restituisce il numero di nodi figli derivanti da questo nodo.
     * 
     * @return Il numero di nodi figli.
     */
    public abstract int getNumberOfChildren();

    @Override
    public String toString() {
        return "[Examples:" + beginExampleIndex + "-" + endExampleIndex + "] variance: " + variance;
    }
}