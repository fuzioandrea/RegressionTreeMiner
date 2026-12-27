package data;
/**
 * La classe astratta Attribute modella il concetto di un generico attributo 
 * all'interno di un dataset. Definisce le proprietà comuni a tutti gli attributi.
 */
public abstract class Attribute implements java.io.Serializable {

    /** Nome simbolico dell'attributo. */
    private String name;
    
    /** Identificativo numerico dell'attributo (posizione della colonna). */
    private int index;
    
    /**
     * Costruttore di classe. Inizializza il nome e l'indice dell'attributo.
     * @param name Nome dell'attributo.
     * @param index Indice dell'attributo.
     */
    public Attribute(String name, int index) {
        this.name = name;
        this.index = index;
    }
    
    /**
     * Restituisce il nome dell'attributo.
     * @return Il nome dell'attributo.
     */
    public String getName() {
        return name;
    }
    
    /**
     * Restituisce l'indice dell'attributo.
     * @return L'indice dell'attributo.
     */
    public int getIndex() {
        return index;
    }
}