package tree;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.TreeSet;

import data.Attribute;
import data.ContinuousAttribute;
import data.Data;
import data.DiscreteAttribute;

/**
 * Classe centrale che gestisce l'induzione e la navigazione dell'albero di regressione.
 * Adattata per l'uso con i Socket (architettura Client-Server).
 */
public class RegressionTree implements java.io.Serializable {
    
    private static final long serialVersionUID = 1L; // Buona pratica per Serializable
    
    /** Il nodo radice dell'albero o del sotto-albero. */
    private Node root; 
    
    /** Array di sotto-alberi (i figli della radice). */
    private RegressionTree childTree[]; 
    
    /** Costruttore di default. */
    public RegressionTree() {}
    
    /** 
     * Costruttore: avvia l'apprendimento dell'albero dal dataset.
     * Calcola dinamicamente il numero minimo di esempi per foglia (10% del totale).
     * 
     * @param trainingSet Il dataset di addestramento su cui costruire l'albero.
     */
    public RegressionTree(Data trainingSet){
        learnTree(trainingSet, 0, trainingSet.getNumberOfExamples()-1, trainingSet.getNumberOfExamples()*10/100);
    }
    
    /**
     * Verifica se il nodo corrente deve diventare una foglia in base alla dimensione.
     * 
     * @param trainingSet Il dataset.
     * @param begin Indice iniziale.
     * @param end Indice finale.
     * @param numberOfExamplesPerLeaf Numero minimo di esempi consentiti per foglia.
     * @return true se il nodo è una foglia, false altrimenti.
     */
    private boolean isLeaf(Data trainingSet, int begin, int end, int numberOfExamplesPerLeaf) {
        return ((end - begin) + 1) <= numberOfExamplesPerLeaf;
    }

    /**
     * Genera ricorsivamente la struttura dell'albero. 
     * Crea un nodo di split o un nodo foglia a seconda della dimensione del sottoinsieme.
     * 
     * @param trainingSet Il dataset di addestramento.
     * @param begin Indice iniziale del blocco attuale.
     * @param end Indice finale del blocco attuale.
     * @param numberOfExamplesPerLeaf Soglia di terminazione per la creazione delle foglie.
     */
    private void learnTree(Data trainingSet, int begin, int end, int numberOfExamplesPerLeaf){
        if(isLeaf(trainingSet, begin, end, numberOfExamplesPerLeaf)){
            root = new LeafNode(trainingSet, begin, end);
        }
        else {
            root = determineBestSplitNode(trainingSet, begin, end);
            if(root.getNumberOfChildren() > 1){
                childTree = new RegressionTree[root.getNumberOfChildren()];
                for(int i = 0; i < root.getNumberOfChildren(); i++){
                    childTree[i] = new RegressionTree();
                    childTree[i].learnTree(trainingSet, ((SplitNode)root).getSplitInfo(i).getBeginindex(), ((SplitNode)root).getSplitInfo(i).getEndIndex(), numberOfExamplesPerLeaf);
                }
            } else {
                root = new LeafNode(trainingSet, begin, end);
            }
        }
    }

    /**
     * Calcola e determina l'attributo e il punto di split migliore 
     * (quello che minimizza la varianza).
     * 
     * @param trainingSet Il dataset in esame.
     * @param begin L'indice iniziale del blocco.
     * @param end L'indice finale del blocco.
     * @return Il miglior SplitNode calcolato.
     */
    private SplitNode determineBestSplitNode(Data trainingSet, int begin, int end) {
        TreeSet<SplitNode> ts = new TreeSet<SplitNode>();
        for (int i = 0; i < trainingSet.getNumberOfExplanatoryAttributes(); i++) {
            Attribute a = trainingSet.getExplanatoryAttribute(i);
            SplitNode currentNode;
            
            if (a instanceof DiscreteAttribute) {
                DiscreteAttribute attribute = (DiscreteAttribute) a;
                currentNode = new DiscreteNode(trainingSet, begin, end, attribute);
            } else {
                ContinuousAttribute attribute = (ContinuousAttribute) a;
                currentNode = new ContinuousNode(trainingSet, begin, end, attribute);
            }
            ts.add(currentNode);
        }
        
        SplitNode bestNode = ts.first();
        
        if (bestNode.getAttribute() instanceof DiscreteAttribute) {
            return new DiscreteNode(trainingSet, begin, end, (DiscreteAttribute) bestNode.getAttribute());
        } else {
            return new ContinuousNode(trainingSet, begin, end, (ContinuousAttribute) bestNode.getAttribute());
        }
    }

    /**
     * Stampa in console (del Server) la struttura completa dei nodi dell'albero.
     */
    public void printTree(){
        System.out.println("********* TREE **********\n" + toString() + "*************************\n");
    }

    /**
     * Restituisce tutte le regole dell'albero sotto forma di stringa (utile per i Socket).
     * 
     * @return Le regole apprese dall'albero di regressione.
     */
    public String printRules() { 
        return printRules(""); 
    }
    
    /**
     * Metodo ricorsivo di supporto per la generazione delle regole formattate in stringa.
     * 
     * @param current La parte di regola (AND...) generata finora dal percorso nell'albero.
     * @return La regola completa.
     */
    private String printRules(String current) {
        String result = "";
        if (root instanceof LeafNode) {
            result += current + "==> Class=" + ((LeafNode) root).getPredictedClassValue() + "\n";
        } else {
            SplitNode splitNode = (SplitNode) root;
            for (int i = 0; i < childTree.length; i++) {
                String newCurrent = current;
                if (!newCurrent.isEmpty()) {
                    newCurrent += " AND ";
                }
                newCurrent += splitNode.getAttribute().getName() + 
                              splitNode.getSplitInfo(i).getComparator() + 
                              splitNode.getSplitInfo(i).getSplitValue() + " ";
                result += childTree[i].printRules(newCurrent);
            }
        }
        return result;
    }
    
    /**
     * Naviga l'albero per effettuare una predizione chiedendo al client i valori degli attributi.
     * 
     * @param in Stream per ricevere la risposta (intero) dell'utente.
     * @param out Stream per inviare la query all'utente o il risultato predetto.
     * @throws IOException Se c'è un problema di comunicazione sui socket.
     * @throws ClassNotFoundException Se la conversione dei dati in input fallisce.
     * @throws UnknownValueException Se la risposta fornita non rientra tra i rami validi.
     */
    public void predictClass(ObjectInputStream in, ObjectOutputStream out) throws IOException, ClassNotFoundException, UnknownValueException {
        if(root instanceof LeafNode) {
            // Se arrivo a una foglia, comunico la parola "OK" e il valore predetto
            out.writeObject("OK");
            out.writeObject(((LeafNode) root).getPredictedClassValue());
        } else {
            // Comunico al Client che sto per fargli una domanda
            out.writeObject("QUERY");
            // Invio la stringa con le varie opzioni formulate
            out.writeObject(((SplitNode) root).formulateQuery());
            
            // Aspetto che il Client legga la tastiera e mi mandi l'intero
            int risp = (Integer) in.readObject();
            
            // Controllo validità risposta
            if(risp < 0 || risp >= root.getNumberOfChildren()) {
                throw new UnknownValueException("Risposta fuori range.");
            }
            
            // Chiamata ricorsiva sul figlio corretto
            childTree[risp].predictClass(in, out);
        }
    }
    
    @Override
    public String toString(){
        String tree = root.toString() + "\n";
        if(!(root instanceof LeafNode)) {
            for(int i = 0; i < childTree.length; i++) {
                tree += childTree[i];
            }
        }
        return tree;
    }

    /**
     * Serializza l'albero in un file specificato, per consentire il riutilizzo 
     * senza dover interrogare nuovamente il database.
     * 
     * @param nomeFile Il nome (ed estensione .dmp) con cui salvare il file.
     * @throws FileNotFoundException Se ci sono problemi nell'accesso/creazione del file.
     * @throws IOException Se si verifica un errore durante il salvataggio degli oggetti.
     */
    public void salva(String nomeFile) throws FileNotFoundException, IOException {
        java.io.FileOutputStream outFile = new java.io.FileOutputStream(nomeFile);
        ObjectOutputStream outStream = new ObjectOutputStream(outFile);
        outStream.writeObject(this);
        outStream.close();
    }

    /**
     * Carica e deserializza un albero di regressione salvato precedentemente su file.
     * 
     * @param nomeFile Il nome del file (.dmp) da cui importare l'albero.
     * @return L'oggetto RegressionTree ripristinato.
     * @throws FileNotFoundException Se il file richiesto non esiste.
     * @throws IOException Se c'è un errore nella lettura dello stream dal file.
     * @throws ClassNotFoundException Se il file non contiene un'istanza compatibile di RegressionTree.
     */
    public static RegressionTree carica(String nomeFile) throws FileNotFoundException, IOException, ClassNotFoundException {
        java.io.FileInputStream inFile = new java.io.FileInputStream(nomeFile);
        ObjectInputStream inStream = new ObjectInputStream(inFile);
        RegressionTree tree = (RegressionTree) inStream.readObject();
        inStream.close();
        return tree;
    }
}