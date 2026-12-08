package it.unisa.uniroom.exception;

/**
 * @brief Segnala che l'aula, il docente o la prenotazione richiesti non esistono nell'archivio.
 */
public class ElementoNonTrovatoException extends UniRoomException {

    

    private final String chiave;

    /**
     * @brief Costruisce l'eccezione memorizzando la chiave(codice dell'aula, email del docente o id della  
     * prenotazione) dell'elemento non trovato.
     *
     * @param chiave codice dell'aula, e-mail del docente o identificativo della prenotazione mancante.
     * @pre Nessuna precondizione.
     * @post Viene creata un'istanza di {@code ElementoNonTrovatoException} con la chiave indicata.
     */
    public ElementoNonTrovatoException(String chiave) {
        super(chiave);
        this.chiave = chiave;
    }

    /**
     * @brief Restituisce la chiave(codice dell'aula, email del docente o id della prenotazione) dell'elemento 
     * non trovato nell'archivio.
     *
     * @return chiave dell'elemento cercato.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getChiave() {
        return this.chiave;
    }

}
