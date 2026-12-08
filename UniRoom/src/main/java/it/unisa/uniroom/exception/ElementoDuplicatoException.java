package it.unisa.uniroom.exception;
/**
 * @brief Segnala il tentativo di inserimento di un elemento duplicato, ossia 
 * con chiave(codice o email) già presente nell'archivio
 * Viene sollevata quando gli attributi immutabili degli oggetti Aula, ossia il suo codice, e Docente,
 * ossia la sua email istituzionale esistono già nell'archivio 
 * 
 */
public class ElementoDuplicatoException extends UniRoomException {

    

    private final String chiave;

    /**
     * @brief Costruisce l'eccezione memorizzando la chiave duplicata.
     *
     * @param chiave codice dell'aula o e-mail del docente già  presente nell'archivio.
     * @pre Nessuna precondizione.
     * @post Viene creata un'istanza di {@code ElementoDuplicatoException} con la chiave indicata.
     */
    public ElementoDuplicatoException(String chiave) {
        super(chiave);
        this.chiave = chiave;
    }

    /**
     * @brief Restituisce la chiave duplicata che ha causato l'errore.
     *
     * @return codice dell'aula o e-mail del docente già  presente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getChiave() {
        return this.chiave;
    }

}
