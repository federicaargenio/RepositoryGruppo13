/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.persistence;

import it.uniroom.model.Archivio;
import java.io.File;
import it.uniroom.exception.PersistenzaException;

/**
 *
 * @author Federica Argenio
 */
public class FileArchivioRepository implements ArchivioRepository {
    private File file;
    private static final String NOME_CARTELLA = "UniRoom";
    private static final String NOME_FILE = "archivio.dat";
    private static final String NOME_FILE_TEMP = ".tmp";

    public FileArchivioRepository(){
        File dir = new File(NOME_CARTELLA);
        if(!dir.exists()){
            dir.mkdir();
        }
        this.file = new File(dir, NOME_FILE);
    }
    
    public FileArchivioRepository(File file){
        this.file = file;
    }
    
    @Override
    public Archivio carica() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    @Override
    public void salva(Archivio archivio) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    public File getPercorsoFile(){
        return null;
    }
    
}   
