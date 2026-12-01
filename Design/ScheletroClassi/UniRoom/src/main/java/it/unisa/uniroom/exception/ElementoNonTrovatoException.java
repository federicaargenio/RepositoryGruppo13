package it.unisa.uniroom.exception;




/**
 * @brief Si utilizza quando la ricerca di un dato in memoria fallisce
 * 
 */
public class ElementoNonTrovatoException extends UniRoomException{
    
    private final String identificativo;
    public ElementoNonTrovatoException( String messaggio, String azione, String identificativo) {
        super(null, messaggio, azione);
        this.identificativo = identificativo;
    }

    public String getIdentificativo(){
        return this.identificativo;
    }
}
