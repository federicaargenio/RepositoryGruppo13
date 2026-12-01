package it.unisa.uniroom.exception;

/**
 *@brief Protegge l'integrità del sistema e si attiva quando si prova a eliminare
 * un dato necessario altrove (ad esempio se si prova a cancellare un aula o un docente 
 * con delle prenotazioni future in programma
 * 
 * 
 * 
 */
public class VincoloIntegritaException extends UniRoomException{
    
    private final int numeroPrenotazioniCollegate;
    
    public VincoloIntegritaException( String messaggio,String azione, int numeroPrenotazioniCollegate) {
        super(null, messaggio, azione);
        this.numeroPrenotazioniCollegate = numeroPrenotazioniCollegate;
    }
    
    public int getNumeroPrenotazioniCollegate(){
        return this.numeroPrenotazioniCollegate;
    }
    

}
