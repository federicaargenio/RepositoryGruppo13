package it.unisa.uniroom.exception;

/**
 *@brief Gestisce gli errori di input prima ancora che il sistema provi a salvarli. 
 * Si usa quando i dati inseriti sono formalmente scorretti (es. un'email senza la "@",
 * un orario di fine antecedente a quello di inizio). Contiene la regolaViolata 
 * per spiegare il problema e, opzionalmente ([0..1]), il nomeCampo del modulo che l'utente deve correggere.
 * 
 */
public class ValidazioneException extends UniRoomException {

    private final String nomeCampo;
    private final String regolaViolata;
    
    public ValidazioneException(String messaggio, String azione, String nomeCampo, String regolaViolata) {
        super(null, messaggio, azione);
        this.nomeCampo = nomeCampo;
        this.regolaViolata = regolaViolata;
    
    }

    public String getNomeCampo(){
        return this.nomeCampo;
    }
    
    public String getRegolaViolata(){
        return this.regolaViolata;
    }
}
