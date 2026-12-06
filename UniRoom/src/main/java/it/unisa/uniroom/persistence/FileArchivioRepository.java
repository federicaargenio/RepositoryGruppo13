/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import it.unisa.uniroom.model.Archivio;
import java.io.File;

/**
 * @brief Implementazione concreta dell'interfaccia {@link ArchivioRepository} basata su file system.
 * 
 * Gestisce la persistenza dell'oggetto {@link Archivio} su file binario, 
 * supportando sia la configurazione di default che percorsi di file personalizzati.
 * 
 * @see Archivio
 * @see ArchivioRepository
 * 
 * @author Federica Argenio
 */
public class FileArchivioRepository implements ArchivioRepository {

    /** @brief File di destinazione per la persistenza dell'archivio. */
    private File file;

    /** @brief Nome della cartella di default utilizzata dal sistema. */
    private static final String NOME_CARTELLA = "UniRoom";

    /** @brief Nome del file di default per il salvataggio dell'archivio. */
    private static final String NOME_FILE = "archivio.dat";

    /** @brief Nome o suffisso del file temporaneo per la gestione sicura della scrittura. */
    private static final String NOME_FILE_TEMP = ".tmp";

    /**
     * @brief Costruttore di default.
     * 
     * Inizializza il repository utilizzando i parametri predefiniti di cartella e file.
     * Se la cartella di default non esiste sul file system, provvede a crearla.
     * 
     * @pre nessuna.
     * @post Viene istanziato un repository configurato sul file di default.
     */
    public FileArchivioRepository(){
        File dir = new File(NOME_CARTELLA);
        if(!dir.exists()){
            dir.mkdir();
        }
        this.file = new File(dir, NOME_FILE);
    }
    
    /**
     * @brief Costruttore con file personalizzato.
     * 
     * @param file l'oggetto {@link File} da utilizzare per la persistenza (es. in ambiente di test).
     * 
     * @pre file != null.
     * @post Viene istanziato un repository puntante al file specificato.
     */
    public FileArchivioRepository(File file){
        this.file = file;
    }
    
    /**
     * @brief Carica l'archivio dallo storage persistente.
     * 
     * @return l'istanza di {@link Archivio} caricata dal file.
     * 
     * @pre nessuna.
     * @post Restituisce un oggetto Archivio valido letto dal supporto persistente.
     */
    @Override
    public Archivio carica() {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }

    /**
     * @brief Salva lo stato corrente dell'archivio nello storage persistente.
     * 
     * @param archivio l'oggetto {@link Archivio} da memorizzare.
     * 
     * @pre archivio != null.
     * @post Lo stato dell'archivio viene scritto e persistito sul file system.
     */
    @Override
    public void salva(Archivio archivio) {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief Restituisce il file associato al repository.
     * 
     * @return l'oggetto {@link File} corrispondente al percorso di salvataggio attuale.
     * 
     * @pre nessuna.
     * @post Lo stato del repository non cambia.
     */
    public File getPercorsoFile(){
        return null;
    }
    
}