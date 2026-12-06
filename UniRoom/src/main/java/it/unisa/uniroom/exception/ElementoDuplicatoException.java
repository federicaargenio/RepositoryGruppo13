package it.unisa.uniroom.exception;
/**
 * @brief Segnala un tentativo di inserimento con chiave già presente nell'archivio.
 *
 * Viene sollevata quando il codice dell'aula o l'e-mail istituzionale del docente
 * esistono già nell'archivio.
 */
public class ElementoDuplicatoException extends UniRoomException {

    private static final long serialVersionUID = 1L;

    private final String chiave;

    /**
     * @brief Costruisce l'eccezione memorizzando la chiave duplicata.
     *
     * @param chiave codice dell'aula o e-mail del docente già presente nell'archivio.
     * @pre Nessuna precondizione.
     * @post È creata un'istanza di {@code ElementoDuplicatoException} con la chiave indicata.
     */
    public ElementoDuplicatoException(String chiave) {
        super(chiave);
        this.chiave = chiave;
    }

    /**
     * @brief Restituisce la chiave duplicata che ha causato l'errore.
     *
     * @return codice dell'aula o e-mail del docente già presente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getChiave() {
        return this.chiave;
    }

}
