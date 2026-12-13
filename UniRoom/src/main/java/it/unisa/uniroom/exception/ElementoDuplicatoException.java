package it.unisa.uniroom.exception;

/**
 * @brief Segnala il tentativo di inserimento di un elemento con chiave già presente nell'archivio.
 *
 * Viene sollevata quando il codice identificativo di un'aula ({@code RF-AUL-02}) oppure
 * l'e-mail istituzionale di un docente ({@code RF-DOC-02}) esistono già nell'archivio,
 * violando l'invariante di unicità delle chiavi ({@code RF-DAT-02}).
 *
 * @invariant L'attributo {@code chiave} è immutabile dopo la costruzione dell'eccezione.
 *
 * @see UniRoomException
 * @author Giovanni Carillo
 */
public class ElementoDuplicatoException extends UniRoomException {

    /** @brief Identificativo di versione per la serializzazione. */
    private static final long serialVersionUID = 1L;

    /** @brief Chiave duplicata (codice aula o e-mail docente) già presente nell'archivio. */
    private final String chiave;

    /**
     * @brief Costruisce l'eccezione memorizzando la chiave duplicata.
     *
     * @param chiave codice dell'aula o e-mail del docente già presente nell'archivio.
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
     * @return codice dell'aula o e-mail del docente già presente.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'eccezione non cambia ({@code query}).
     */
    public String getChiave() {
        return this.chiave;
    }

}
