/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import java.util.ArrayList;
import java.util.List;


/**
 * @file AulaService.java
 * @class AulaService
 * @brief Gestisce la logica relativa alle aule dell'archivio.
 * 
 * Si occupa di inserimento, modifica, cancellazione, ricerca e visualizzazione delle aule,
 * delegando i controlli formali a {@link Validatore} e la persistenza a {@link ArchivioRepository}.
 * 
 * @invariant I riferimenti ad archivio e repository non sono mai nulli.
 * 
 * @see it.unisa.uniroom.model.Aula
 * @see it.unisa.uniroom.model.Archivio
 * @see it.unisa.uniroom.persistence.ArchivioRepository
 * @see it.unisa.uniroom.service.Validatore
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaService {
    
    /** Riferimento all'archivio in memoria condivisa. */
    private final Archivio archivio;
    
    /** Interfaccia di persistenza per il salvataggio automatico delle modifiche. */
    private final ArchivioRepository repository;

    
    /**
     * @brief Costruisce il service per la gestione delle aule.
     * 
     * @param archivio      L'archivio contenente i dati dell'applicazione.
     * @param repository    Il repository per salvare lo stato dell'archivio.
     * 
     * @pre I parametri archivio e repository non sono nulli.
     * @post L'istanza di AulaService viene inizializzata con l'archivio e il repository forniti.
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
     * @param capienza  Capienza massima in formato testuale (verrà  validata e convertita).
     * @return L'oggetto {@link Aula} appena creato e inserito.
     * @throws ValidazioneException         Se uno o più campi non rispettano i vincoli di formato o dominio.
     * @throws ElementoDuplicatoException   Se esiste già l'aula con lo stesso codice.
     * @throws PersistenzaException         Se il salvataggio su file fallisce (la modifica resta in memoria).
     * 
     * @pre nessuna.
     * @post Se i dati sono validi e il codice non è duplicato, la nuova aula viene aggiunta all'archivio e 
     *       salvata tramite repository; altrimenti viene sollevata l'eccezione corrispondente.
     */
    public Aula inserisciAula(String codice, String nome, String edificio, String piano, String capienza) throws ValidazioneException, ElementoDuplicatoException, PersistenzaException{
        Validatore.validaAula(codice, nome, edificio, piano, capienza);
        
        String codiceNorm = Validatore.normalizza(codice);
        String nomeNorm = Validatore.normalizza(nome);
        String edificioNorm = Validatore.normalizza(edificio);
        int pianoInt = Integer.parseInt(Validatore.normalizza(piano));
        int capienzaInt = Integer.parseInt(Validatore.normalizza(capienza));
        
        if(archivio.trovaAula(codiceNorm) != null){
            throw new ElementoDuplicatoException(codiceNorm);
        }
        
        Aula nuovaAula = new Aula(codiceNorm, nomeNorm, edificioNorm, pianoInt, capienzaInt);
        archivio.aggiungiAula(nuovaAula);
        repository.salva(archivio);
        
        return nuovaAula;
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
     * @throws ElementoNonTrovatoException  Se non esiste alcuna aula con il codice inserito.
     * @throws PersistenzaException         Se il salvataggio su file fallisce.
     * 
     * @pre nessuna.
     * @post Se i nuovi dati sono validi e l'aula esiste, i suoi attributi vengono aggiornati in archivio 
     *       e salvati su file; altrimenti viene sollevata un'eccezione senza modifiche parziali.
     */
    public Aula modificaAula(String codice, String nome, String edificio, String piano, String capienza) throws ValidazioneException, ElementoNonTrovatoException, PersistenzaException{
        Validatore.validaAula(codice, nome, edificio, piano, capienza);
        
        String codiceNorm = Validatore.normalizza(codice);
        Aula aula = archivio.trovaAula(codiceNorm);
        if(aula == null){
            throw new ElementoNonTrovatoException(codiceNorm);
        }
        
        String nomeNorm = Validatore.normalizza(nome);
        String edificioNorm = Validatore.normalizza(edificio);
        int pianoInt = Integer.parseInt(Validatore.normalizza(piano));
        int capienzaInt = Integer.parseInt(Validatore.normalizza(capienza));
        
        aula.setNome(nomeNorm);
        aula.setEdificio(edificioNorm);
        aula.setPiano(pianoInt);
        aula.setCapienza(capienzaInt);
        
        repository.salva(archivio);
        return aula;        
    }
    
    
    /**
     * @brief Elimina un'aula esistente dall'archivio se non ha prenotazioni collegate.
     * 
     * @param codice    Codice dell'aula da eliminare.
     * @throws ElementoNonTrovatoException  Se non esiste alcuna aula con il codice inserito.
     * @throws VincoloIntegritaException    Se l'aula ha almeno una prenotazione (passata o futura) collegata.
     * @throws PersistenzaException         Se il salvataggio su file fallisce.
     * 
     * @pre nessuna.
     * @post Se l'aula esiste e non ha prenotazioni collegate, viene rimossa dall'archivio e l'archivio aggiornato viene salvato su file.
     */
    public void cancellaAula(String codice) throws VincoloIntegritaException, ElementoNonTrovatoException, PersistenzaException{
        String codiceNorm = Validatore.normalizza(codice);
        if(codiceNorm == null || archivio.trovaAula(codiceNorm) == null){
            throw new ElementoNonTrovatoException(codiceNorm != null ? codiceNorm : "");
        }
        
        int numPrenotazioni = archivio.contaPrenotazioniAula(codiceNorm);
        if(numPrenotazioni > 0){
            throw new VincoloIntegritaException(codiceNorm, numPrenotazioni);
        }
        
        archivio.rimuoviAula(codiceNorm);
        repository.salva(archivio);
    }
    
    
    /**
     * @brief Conta il numero totale di prenotazioni (passate e future) associate a un'aula.
     * 
     * @param codice  Codice dell'aula da controllare.
     * @return Il numero di prenotazioni collegate all'aula.
     * @throws ElementoNonTrovatoException   Se non esiste alcuna aula con il codice inserito.
     * 
     * @pre nessuna.
     * @post Restituisce il conteggio delle prenotazioni collegate all'aula senza modificare l'archivio.
     */
    public int contaPrenotazioniCollegate(String codice) throws ElementoNonTrovatoException{
        String codiceNorm = Validatore.normalizza(codice);
        if(codiceNorm == null || archivio.trovaAula(codiceNorm) == null){
            throw new ElementoNonTrovatoException(codiceNorm != null ? codiceNorm : "");
        }
        
        return archivio.contaPrenotazioniAula(codiceNorm);
    }
    
    
    /**
     * @brief Cerca e restituisce un'aula dato il suo codice.
     * 
     * @param codice  Codice dell'aula da cercare.
     * @return L'istanza di {@link Aula} corrispondente, oppure {@code null} se non trovata.
     * 
     * @pre nessuna.
     * @post Restituisce l'aula associata al codice oppure null se assente, senza modificare l'archivio.
     */
    public Aula trovaAula(String codice){
        if(codice == null)  return null;
        return archivio.trovaAula(Validatore.normalizza(codice));
    }
    
    /**
     * @brief Restituisce l'elenco completo delle aule ordinato per codice crescente.
     * 
     * @return Una copia della lista di tutte le aule presenti in archivio.
     * 
     * @pre nessuna.
     * @post Restituisce una nuova lista contenente tutte le aule ordinate per codice crescente.
     */
    public List<Aula> elencaAule(){
        return archivio.getAule();
    }
    
    /**
     * @brief Cerca le aule che soddisfano contemporaneamente (AND) i criteri facoltativi specificati.
     * 
     * @param nome              Sottostringa del nome da cercare (facoltativo, case-insensitive).
     * @param codice            Codice esatto da cercare (facoltativo, case-insensitive).
     * @param capienzaMinima    Capienza minima in formato testuale (facoltativo, intero tra 1 e 1000).
     * @return Lista delle aule corrispondenti ai criteri, ordinate per codice crescente.
     * @throws ValidazioneException Se {@code capienzaMinima} non è vuota ma non è un intero valido nel range.
     * 
     * @pre nessuna.
     * @post Restituisce la lista ordinata delle aule che soddisfano i criteri compilati in AND;
     *       se nessun criterio è compilato restituisce l'elenco completo.
     */
    public List<Aula> cercaAule(String nome, String codice, String capienzaMinima) throws ValidazioneException{
        Integer minCapienza = Validatore.validaCapienzaMinima(capienzaMinima);
        
        String filtroNome = (nome != null)? Validatore.normalizza(nome).toLowerCase() : "";
        String filtroCodice = (codice != null)? Validatore.normalizza(codice) : "";
        
        List<Aula> tutte = archivio.getAule();
        if(filtroNome.isEmpty() && filtroCodice.isEmpty() && minCapienza == null)
            return tutte;
        
        List<Aula> risultati = new ArrayList<>();
        for(Aula a : tutte){
            boolean matchNome = filtroNome.isEmpty() || a.getNome().toLowerCase().contains(filtroNome);
            boolean matchCodice = filtroCodice.isEmpty() || a.getCodice().equalsIgnoreCase(filtroCodice);
            boolean matchCapienza = (minCapienza == null) || (a.getCapienza() >= minCapienza);
            
            if(matchNome && matchCodice && matchCapienza){
                risultati.add(a);
            }
        }
        
        return risultati;
    }
}
