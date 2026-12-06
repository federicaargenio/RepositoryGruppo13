/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.persistence;

import it.uniroom.model.Archivio;

/**
 *
 * @author Federica Argenio
 */
public interface ArchivioRepository {
    public Archivio carica();
    public void salva(Archivio archivio);
}
