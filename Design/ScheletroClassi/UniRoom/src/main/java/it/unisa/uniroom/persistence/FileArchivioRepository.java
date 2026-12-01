/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import it.unisa.uniroom.model.Archivio;
import java.nio.file.Path;

/**
 *
 * @author feder
 */
public class FileArchivioRepository {
    private final Path percorsoFile;
    private final ArchivioJsonCodec codec;

    public FileArchivioRepository(Path percorsoFile, ArchivioJsonCodec codec){
        this.percorsoFile = percorsoFile;
        this.codec = codec;
    }
    
    public Archivio carica(){
        
    }
    
    public void salva(Archivio a){
        
    }
    
    public Path getPercorsoFile(){
        
    }
    
    private void scriviAtomicamente(String contenutoJson){
        
    }
    
    private void validaCoerenzaArchivioCaricato(Archivio a){
        
    }
}
