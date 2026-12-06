package it.unisa.uniroom.exception;

/**
 * @brief Protegge l'integrità referenziale dell'archivio impedendo la cancellazione di un'aula o di un docente con prenotazioni collegate.
 *
 * Il vincolo si applica a tutte le prenotazioni collegate all'elemento, sia passate sia future ({@code AS-07}).
 */
public class VincoloIntegritaException extends UniRoomException {

    private static final long serialVersionUID = 1L;

    private final String chiave;
    private final int numeroPrenotazioni;

    /**
     * @brief Costruisce l'eccezione indicando la chiave dell'elemento e il numero di prenotazioni collegate.
     *
     * @param chiave codice dell'aula o e-mail del docente di cui si è tentata la cancellazione.
     * @param numeroPrenotazioni numero complessivo di prenotazioni (passate e future) collegate.
     * @pre Nessuna precondizione.
     * @post È creata un'istanza di {@code VincoloIntegritaException} con chiave e conteggio memorizzati.
     */
    public VincoloIntegritaException(String chiave, int numeroPrenotazioni) {
        super(chiave + " (" + numeroPrenotazioni + ")");
        this.chiave = chiave;
        this.numeroPrenotazioni = numeroPrenotazioni;
    }

    /**
     * @brief Restituisce la chiave dell'aula o del docente che non può essere eliminato.
     *
     * @return codice dell'aula o e-mail del docente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getChiave() {
        return this.chiave;
    }

    /**
     * @brief Restituisce il numero di prenotazioni che impediscono la cancellazione.
     *
     * @return numero di prenotazioni (passate e future) collegate.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public int getNumeroPrenotazioni() {
        return this.numeroPrenotazioni;
    }

}
