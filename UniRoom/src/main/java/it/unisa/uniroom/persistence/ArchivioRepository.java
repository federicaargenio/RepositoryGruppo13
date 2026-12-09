/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Archivio;

/**
 * @brief Interfaccia per la gestione della persistenza dell'archivio UniRoom.
 * 
 * Definisce il metodo standard per il caricamento e il salvataggio 
 * dello stato dell'archivio su supporto persistente.
 * 
 * @see Archivio
 * 
 * @author Federica Argenio
 */
public interface ArchivioRepository {

    /**
     * @brief Carica l'archivio dallo storage persistente.
     * 
     * @return l'istanza di {@link Archivio} caricata dal file di persistenza.
     * @throws PersistenzaException se si verificano errori di I/O, se il file non è valido o se contiene sovrapposizioni.
     * 
     * @pre nessuna.
     * @post Restituisce un oggetto Archivio valido (eventualmente vuoto se il file non esiste).
     */
    public Archivio carica() throws PersistenzaException;

    /**
     * @brief Salva lo stato corrente dell'archivio nello storage persistente.
     * 
     * @param archivio l'oggetto {@link Archivio} da memorizzare.
     * @throws PersistenzaException se si verificano errori durante la scrittura o la sostituzione atomica del file.
     * 
     * @pre archivio != null.
     * @post Lo stato dell'archivio viene scritto e persistito sul supporto di destinazione.
     */
    public void salva(Archivio archivio) throws PersistenzaException;
}