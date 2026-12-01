/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

/**
 *
 * @author feder
 */
public class AbstractArchivioService {
    protected final Archivio archivio;
    protected final ArchivioRepository repository;
    protected final Validatore validatore;
    
    protected AbstractArchivioService(Archivio archivio, ArchivioRepository repository, Validatore validatore){
        this.archivio = archivio;
        this.repository = repository;
        this.validatore = validatore;
    }
    
    protected void persistArchivio(){
        
    }
}
