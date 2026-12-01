/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import java.nio.file.Path;

/**
 *
 * @author feder
 */
public class ArchivioJsonCodec {
    private final Validatore validatore;
    
    private ArchivioJsonCodec(Validatore validatore){
        this.validatore = validatore;
    }
    
    String serializza (Archivio a){
        
    }
    
    private Archivio deserializza (String json, Path percorsoOrigine){
        
    }
}
