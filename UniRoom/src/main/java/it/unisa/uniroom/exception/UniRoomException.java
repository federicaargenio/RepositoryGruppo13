package it.unisa.uniroom.exception;

/**
 * @brief Classe base di tutte le eccezioni controllate dell'applicazione UniRoom.
 *
 * Le eccezioni del sistema contengono esclusivamente i dati tecnici dell'errore verificatosi;
 * la costruzione dei messaggi destinati all'utente è centralizzata nella classe {@code Messaggi}
 * del package {@code it.unisa.uniroom.ui}.
 */
public class UniRoomException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Costruisce una nuova eccezione con il messaggio tecnico specificato.
     *
     * @param msg messaggio tecnico descrittivo dell'errore.
     * @pre Nessuna precondizione.
     * @post È creata un'istanza di {@code UniRoomException} con il messaggio indicato.
     */
    public UniRoomException(String msg) {
        super(msg);
    }

    /**
     * @brief Costruisce una nuova eccezione con il messaggio tecnico e la causa originale.
     *
     * @param msg messaggio tecnico descrittivo dell'errore.
     * @param causa eccezione originale che ha causato l'errore (può essere {@code null}).
     * @pre Nessuna precondizione.
     * @post È creata un'istanza di {@code UniRoomException} con messaggio e causa indicati.
     */
    public UniRoomException(String msg, Throwable causa) {
        super(msg, causa);
    }

}
