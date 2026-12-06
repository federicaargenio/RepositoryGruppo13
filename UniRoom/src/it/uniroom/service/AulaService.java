/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.service;

import it.uniroom.model.Archivio;
import it.uniroom.model.Aula;
import it.uniroom.persistence.ArchivioRepository;
import it.uniroom.exception.ElementoDuplicatoException;
import it.uniroom.exception.ElementoNonTrovatoException;
import it.uniroom.exception.PersistenzaException;
import it.uniroom.exception.ValidazioneException;
import it.uniroom.exception.VincoloIntegritaException;
import java.util.List;


/**
 * @file AulaService.java
 * @class AulaService
 * @brief Gestisce la locica relativa alle aule dell'archivio.
 * 
 * Si occupa di inserimento, modifica, cancellazione, ricerca e visualizzazione delle aule,
 * delegando i controlli formali a {@link Validatore} e la persistenza a {@link ArchivioRepository}.
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaService {
    
    /** Riferimenro all'archivio in memoria condivisa. */
    private final Archivio archivio;
    
    /** Interfaccua du persistenza per il salvataggio automatico delle modifiche. */
    private final ArchivioRepository repository;

    
    /**
     * @breif Costruisce il service per la gestione delle aule.
     * 
     * @param archivio      L'archivio contenente i dati dell'applicazioni.
     * @param repository    Il repository per salvare lo stato dell'archivio.
     */
    public AulaService(Archivio archivio, ArchivioRepository repository) {
        this.archivio = archivio;
        this.repository = repository;
    }
    
    
    /**
     * @brief Verifica i dati e inserisce una nuova aula nell'archivio, salvando su file.
     * 
     * @param codice    Codice identificativo univoco dell'aula.
     * @param nome      Nome dell'aula.
     * @param edificio  Edificio di appartenenza.
     * @param piano     Piano in formato testuale (verrà validato e convertito).
     * @param capienza  Capienza massima in formato testuale (verrà validata e convertita).
     * @return L'oggetto {@link Aula} appena creato e inserito.
     * @throws ValidazioneException         Se uno o più campi non rispetta i vincoli di formato o dominio.
     * @throws ElementoDuplicatoException   Se esiste già l'aula con lo stesso codice.
     * @throws PersistenzaException         Se il salvataggio su file fallisce (la modifica resta in memoria).
     */
    public Aula inserisciAula(String codice, String nome, String edificio, String piano, String capienza) throws ValidazioneException, ElementoDuplicatoException, PersistenzaException{
        // DA FARE: Normalizzare, validare con Validatore, verificare duplicati, creare, aggiungere e salvare
        return null;
    }
    
    
    /**
     * @brief Modifica i dati di un'aula esistente (escluso il codice) e salva l'archivio.
     * 
     * @param codice    Codice identificativo univoco dell'aula.
     * @param nome      Nome dell'aula.
     * @param edificio  Edificio di appartenenza.
     * @param piano     Piano in formato testuale.
     * @param capienza  Capienza massima in formato testuale.
     * @return L'oggetto {@link Aula} appena aggiornato.
     * @throws ValidazioneException         Se i nuovi valori non sono validi.
     * @throws ElementoNonTrovatoException  Se non esiste alcun aula con il codice inserito.
     * @throws PersistenzaException         Se il salvataggio su file fallisce.
     */
    public Aula modificaAula(String codice, String nome, String edificio, String piano, String capienza) throws ValidazioneException, ElementoNonTrovatoException, PersistenzaException{
        // DA FARE: Validare, cercare aula, aggiornare con setter e salvare
        return null;
    }
    
    
    /**
     * @brief Elimina un'aula esistente dall'archivio se non ha prenotazioni collegate.
     * 
     * @param codice    Codice dell'aula da eliminare.
     * @throws ElementoNonTrovatoException  Se non esiste alcun aula con il codice inserito.
     * @throws VincoloIntegritaException   Se l'aula ha almeno una prenotazione (passata o futura) collegata.
     * @throws PersistenzaException         Se il salvataggio su file fallisce.
     */
    public void cancellaAula(String codice) throws VincoloIntegritaException, ElementoNonTrovatoException, PersistenzaException{
        // DA FARE: Veridicare esistena, ricontrollare prenotazioni collegate, rimuovere e salvare.
    }
    
    
    /**
     * @brief Conta il numero totale di prenotazioni (passate e future) associate a un'aula.
     * 
     * @param codice  Codice dell'aula da controllare.
     * @return Il numero di prenotrazioni collegate all'aula.
     * @throws ElementoDuplicatoException   Se non esiste alcun aula con il codice inserito.
     */
    public int contaPrenotazionCollegate(String codice) throws ElementoNonTrovatoException{
        // DA FARE: Delegare ad archivio.contaPrenotazioniAula(codice
        return 0;
    }
    
    
    /**
     * @brief Cerca e restituisce un'aula dato il suo codice.
     * 
     * @param codice  Codice dell'aula da cercare.
     * @return L'istanza di {@link Aula} corrispondente, oppure {@code null} se non trovata.
     */
    public Aula trovaAula(String codice){
        // DA FARE: Delegare ad archivio.trovaAula(codice).
        return null;
    }
    
    /**
     * @brief Restituisce l'elenco completo delle aule ordinato per codice crescente.
     * 
     * @return Una copia della lista di tutte le aule presenti in archivio.
     */
    public List<Aula> elencaAule(){
        // DA FARE: Restituire archivio.getAule().
        return null;
    }
    
    /**
     * @breid Cerca le aule che soddisfano contemporaneamente (AND) i criteri facoltativi specificati.
     * 
     * @param nome              Sottostringa del nome da cercare (facoltativo, case-insensitive).
     * @param codice            Codice esatto da cercare (facoltativo, case-insensitive).
     * @param capienzaMinima    Capienza minima in formato testuale (facoltativo, intero tra 1 e 1000).
     * @return Lista delle aule corrispondenti ai criteri, ordinate per codice crescente.
     * @throws ValidazioneException Se {@code capienzaMinima} non è vuota ma è un intero valido nel range.
     */
    public List<Aula> cercaAule(String nome, String codice, String capienzaMinima) throws ValidazioneException{
        // DA FARE: Validare capienzaMinima con Validatore.calidaCapienzaMinima e filtrare archivio.getAule().
        return null;
    }
}
