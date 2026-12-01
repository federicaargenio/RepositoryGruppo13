package it.unisa.uniroom.exception;

import java.nio.file.Path;

/**
 * @brief Questa eccezione serve a segnalare tutti gli errori di salvataggio e caricamento dati quando 
 * lavoriamo con il file system
 * 
 */
public class PersistenzaException extends UniRoomException{
    private final Path percorsoFile;
    
    public PersistenzaException(Path percorsoFile, String messaggio,String azione, Throwable causa) {
        super(causa, messaggio, azione);   
        this.percorsoFile = percorsoFile;
        
    }

    public Path getPercorsoFile(){
        return this.percorsoFile;
    }
}
