/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.service.ControlloSovrapposizioni;
import it.unisa.uniroom.service.Validatore;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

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
     * @throws it.unisa.uniroom.exception.PersistenzaException
     * @brief Carica l'archivio dallo storage persistente.
     * 
     * @return l'istanza di {@link Archivio} caricata dal file.
     * 
     * @pre nessuna.
     * @post Restituisce un oggetto Archivio valido letto dal supporto persistente.
     */
    @Override
    public Archivio carica() throws PersistenzaException{
        //Se il file non esiste già, viene creato e salvato un archivio vuoto (ad esempio al primo avvio);
        if(!file.exists()){
            Archivio archivioVuoto = new Archivio();
            salva(archivioVuoto);
            return archivioVuoto;
        }
        
        //Lettura del file binario con il pattern Decorator
        try(ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))){
            Archivio archivio = (Archivio) ois.readObject();
            
            Validatore.validaArchivio(archivio);
            ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
            if(controllo.esistonoSovrapposizioni()){
                throw new PersistenzaException(file, new Exception ("Il file contiene sovrapposizioni non valide."));
            }
            
            return archivio;
        }catch(Exception e) {
            throw new PersistenzaException(file, e);
        }
    }

    /**
     * @throws it.unisa.uniroom.exception.PersistenzaException
     * @brief Salva lo stato corrente dell'archivio nello storage persistente.
     * 
     * @param archivio l'oggetto {@link Archivio} da memorizzare.
     * 
     * @pre archivio != null.
     * @post Lo stato dell'archivio viene scritto e persistito sul file system.
     */
    @Override
    public void salva(Archivio archivio) throws PersistenzaException{
        if(archivio == null){
            throw new IllegalArgumentException("L'archivio da salvare non può essere null.");
        }
        
        //Creiamo un file temporaneno nella stessa cartella del file principale 
        File parentDir = file.getParentFile();
        if(parentDir != null && !parentDir.exists()){
            parentDir.mkdirs();
        }
        
        File fileTemp = new File (parentDir, file.getName() + NOME_FILE_TEMP);
        
        //Scrittura su fileTemp
        try(ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(fileTemp)))){
            oos.writeObject(archivio);
            oos.flush();
        } catch (IOException e) {
            throw new PersistenzaException(fileTemp, e);
        }
        
        //Sostituzione atomica del file temporaneo (fileTemp) al file definitivo (file)
        try{
            Files.move(fileTemp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);      
        } catch (IOException e){
            try{
                Files.move(fileTemp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex){
                throw new PersistenzaException(file, ex);
            }
        }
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
        return file;
    }
    
}