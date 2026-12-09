package it.unisa.uniroom.exception;

/**
 * @brief Classe base che viene estesa da tutte le eccezioni controllate dell'applicazione UniRoom.
 * Estende Exception e quindi è una checked exception, necessaria per valutare tutti gli eventuali errori
 * direttamente durante la compilazione. 
 * Ogni sottoclasse di eccezione contiene i dati dell'errore che riguarda quel tipo di eccezione.
 * I messaggi di errore sono costruiti tramite la classe {@code Messaggi} del package {@code it.unisa.uniroom.it}
 * 
 */
public class UniRoomException extends Exception {

   
    

    /**
     * @brief Costruisce una nuova eccezione con il messaggio tecnico specificato.
     *
     * @param msg messaggio tecnico descrittivo dell'errore.
     * @pre Nessuna precondizione.
     * @post creata un'istanza di {@code UniRoomException} con il messaggio indicato.
     */
    public UniRoomException(String msg) {
        super(msg);
    }

    
    /**
     * @brief Costruisce una nuova eccezione con il messaggio tecnico e la causa originale.
     *
     * @param msg messaggio tecnico descrittivo dell'errore.
     * @param causa eccezione originale che ha causato l'errore (potrebbe anche essere {@code null}).
     * @pre Nessuna precondizione.
     * @post  creata un'istanza di {@code UniRoomException} con messaggio e causa indicati.
     */
    public UniRoomException(String msg, Throwable causa) {
        super(msg, causa);
    }

}
