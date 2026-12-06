package it.unisa.uniroom.exception;

/**
 * @brief Segnala che i dati in ingresso non rispettano i limiti o le regole di validazione dell'SRS.
 *
 * Contiene il nome del campo interessato e la regola violata, consentendo all'interfaccia
 * utente di mostrare il messaggio d'errore corrispondente tramite la classe {@code Messaggi}.
 */
public class ValidazioneException extends UniRoomException {

    private static final long serialVersionUID = 1L;

    private final String campo;
    private final String regola;

    /**
     * @brief Costruisce un'eccezione di validazione indicando campo e regola violata.
     *
     * @param campo identificativo del campo che non rispetta la regola.
     * @param regola codice o descrizione della regola di validazione violata.
     * @pre Nessuna precondizione.
     * @post È creata un'istanza di {@code ValidazioneException} con campo e regola memorizzati.
     */
    public ValidazioneException(String campo, String regola) {
        super(campo + ": " + regola);
        this.campo = campo;
        this.regola = regola;
    }

    /**
     * @brief Restituisce il campo che ha causato l'errore di validazione.
     *
     * @return nome del campo interessato.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getCampo() {
        return this.campo;
    }

    /**
     * @brief Restituisce la regola di validazione violata.
     *
     * @return identificativo o descrizione della regola violata.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getRegola() {
        return this.regola;
    }

}
