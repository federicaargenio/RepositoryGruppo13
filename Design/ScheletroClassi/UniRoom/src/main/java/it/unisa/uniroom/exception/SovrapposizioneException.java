package it.unisa.uniroom.exception;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief
 * Impedisce che vengano effettuate due prenotazioni sulla stessa aula con periodi di tempo sovrapposti
 * 
 */
public class SovrapposizioneException extends UniRoomException{
    
    private final List<Conflitto> conflitti;
    
    public SovrapposizioneException( String messaggio, String azione) {
        super(null, messaggio, azione);
        conflitti = new ArrayList<>();
    }
    
    public List<Conflitto> getConflitti(){
        return this.conflitti;
    }

}
