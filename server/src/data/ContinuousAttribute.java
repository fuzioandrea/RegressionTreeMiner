package data;
/**
 * La classe ContinuousAttribute rappresenta un attributo numerico continuo.
 * Viene utilizzata principalmente per il target di regressione.
 */
public class ContinuousAttribute extends Attribute {

    /**
     * Costruttore di classe che invoca quello della superclasse.
     * @param name Nome dell'attributo.
     * @param index Indice dell'attributo.
     */
    public ContinuousAttribute(String name, int index) {
        super(name, index);
    }
}