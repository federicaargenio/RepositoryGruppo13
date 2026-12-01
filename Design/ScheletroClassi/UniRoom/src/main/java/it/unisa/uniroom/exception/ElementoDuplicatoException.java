package it.unisa.uniroom.exception;

/**
 *@brief Previene la creazione di "cloni", ossia elementi dello stesso tipo con lo stesso nome
 * Ad esempio se si prova a salvare un'aula con un nome già esistente
 * 
 */
public class ElementoDuplicatoException extends UniRoomException{

    private final String chiaveDuplicata;
    
    public ElementoDuplicatoException( String messaggio, String azione, String chiaveDuplicata) {
        super(null , messaggio, azione);
        this.chiaveDuplicata = chiaveDuplicata;
    
    }
    
    public String getChiaveDuplicata(){
        return this.chiaveDuplicata;
    }

    
}
