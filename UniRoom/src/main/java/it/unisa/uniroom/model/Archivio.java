/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

/**
 * @brief Archivio centrale del sistema UniRoom.
 * 
 * Contiene e gestisce le strutture dati in memoria per aule, docenti e prenotazioni,
 * fornendo i metodi di ricerca, inserimento, rimozione e generazione degli identificativi univoci.
 * Implementa {@link Serializable} per consentire la persistenza dell'intero stato su file.
 * 
 * @see Aula
 * @see Docente
 * @see Prenotazione
 * 
 * @author Federica Argenio
 */
public class Archivio implements Serializable{
    /** @brief Mappa ordinata delle aule, indicizzate per codice univoco. */
    private TreeMap<String, Aula> aule;

    /** @brief Mappa dei docenti, indicizzati per e-mail istituzionale. */
    private HashMap<String, Docente> docenti;

    /** @brief Mappa delle prenotazioni, indicizzate per ID univoco. */
    private HashMap<String, Prenotazione> prenotazioni;

    /** @brief Contatore progressivo per la generazione degli identificativi. */
    private long ultimoId;
    
    /** @brief Versione della classe per la serializzazione dell'archivio. */
    private static final long serialVersionUID = 1L;
    
    /**
     * @brief Inizializza un nuovo archivio vuoto.
     * 
     * @pre nessuna.
     * @post Vengono create istanze vuote per aule, docenti e prenotazioni; 
     *       l'ultimoId viene impostato a 0.
     */
    public Archivio(){
        this.aule = new TreeMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new HashMap<>();
        this.ultimoId = 0;
    }
    
    /**
     * @brief Ricerca un'aula tramite il suo codice identificativo.
     * 
     * @param codice codice identificativo dell'aula da cercare.
     * @return l'oggetto {@link Aula} corrispondente, oppure null se non presente.
     * 
     * @pre codice != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public Aula trovaAula(String codice){
        if(codice == null){
            return null;
        }
        return aule.get(codice.toLowerCase());
    }
    
    /**
     * @brief Restituisce la lista di tutte le aule registrate.
     * 
     * @return una lista contenente tutte le aule.
     * 
     * @pre nessuna.
     * @post Lo stato dell'archivio non cambia.
     */
    public List<Aula> getAule() {
        List<Aula> auleRegistrate = new ArrayList<>(aule.values());
        return auleRegistrate;
    }

    /**
     * @brief Aggiunge una nuova aula all'archivio.
     * 
     * @param a l'oggetto {@link Aula} da aggiungere.
     * 
     * @pre a != null && l'aula non � gia presente nell'archivio.
     * @post L'aula viene inserita nella mappa delle aule.
     */
    public void aggiungiAula(Aula a) {
        if(a != null && a.getCodice() != null){
            if(!aule.containsKey(a.getCodice().toLowerCase())){
                aule.put(a.getCodice().toLowerCase(), a);
            }
        }
    }

    /**
     * @brief Rimuove un'aula dall'archivio in base al codice.
     * 
     * @param codice codice identificativo dell'aula da rimuovere.
     * 
     * @pre codice != null.
     * @post L'aula viene rimossa dall'archivio se presente.
     */
    public void rimuoviAula(String codice) {
        if(codice != null){
            aule.remove(codice.toLowerCase());
        }
    }

    /**
     * @brief Conta il numero di prenotazioni associate a una specifica aula.
     * 
     * @param codice codice identificativo dell'aula.
     * @return il numero di prenotazioni collegate.
     * 
     * @pre codice != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public int contaPrenotazioniAula(String codice) {
        int cont = 0;
        if(codice == null){
            return 0;
        }
        
        for (Prenotazione p : prenotazioni.values()){
            if(p.getCodiceAula() != null && p.getCodiceAula().toLowerCase().equals(codice.toLowerCase())){
                cont++;
            }
        }
        return cont;
    }

    /**
     * @brief Ricerca un docente tramite la sua e-mail.
     * 
     * @param email e-mail istituzionale del docente.
     * @return l'oggetto {@link Docente} corrispondente, oppure null se non trovato.
     * 
     * @pre email != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public Docente trovaDocente(String email) {
        if(email == null){
            return null;
        }
        return docenti.get(email.toLowerCase());
    }

    /**
     * @brief Restituisce la lista di tutti i docenti registrati.
     * 
     * @return una lista contenente tutti i docenti.
     * 
     * @pre nessuna.
     * @post Lo stato dell'archivio non cambia.
     */
    public List<Docente> getDocenti() {
        List<Docente> docentiRegistrati = new ArrayList<>(docenti.values());
        return docentiRegistrati;
    }

    /**
     * @brief Aggiunge un nuovo docente all'archivio.
     * 
     * @param d l'oggetto {@link Docente} da aggiungere.
     * 
     * @pre d != null && il docente non � gi� presente.
     * @post Il docente viene inserito nella mappa dei docenti.
     */
    public void aggiungiDocente(Docente d) {
        if(d != null && d.getEmail() != null){
            if(!docenti.containsKey(d.getEmail().toLowerCase())){
                docenti.put(d.getEmail().toLowerCase(), d);
            }
        }
    }

    /**
     * @brief Rimuove un docente dall'archivio tramite la sua e-mail.
     * 
     * @param email e-mail del docente da rimuovere.
     * 
     * @pre email != null.
     * @post Il docente viene rimosso dall'archivio se presente.
     */
    public void rimuoviDocente(String email) {
        if (email != null){
            docenti.remove(email.toLowerCase());
        }
    }

    /**
     * @brief Conta il numero di prenotazioni effettuate da uno specifico docente.
     * 
     * @param email e-mail del docente.
     * @return il numero di prenotazioni collegate al docente.
     * 
     * @pre email != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public int contaPrenotazioniDocente(String email) {
        int cont = 0;
        if(email == null){
            return 0;
        }
        
        for (Prenotazione p : prenotazioni.values()){
            if(p.getEmailDocente() != null && p.getEmailDocente().toLowerCase().equals(email.toLowerCase())){
                cont++;
            }
        }
        return cont;    
    }

    /**
     * @brief Ricerca una prenotazione tramite il suo identificativo univoco.
     * 
     * @param id identificativo della prenotazione.
     * @return l'oggetto {@link Prenotazione} corrispondente, oppure null se non trovato.
     * 
     * @pre id != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public Prenotazione trovaPrenotazione(String id) {
        if(id == null){
            return null;
        }
        return prenotazioni.get(id);
    }

    /**
     * @brief Restituisce la lista di tutte le prenotazioni registrate.
     * 
     * @return una lista contenente tutte le prenotazioni.
     * 
     * @pre nessuna.
     * @post Lo stato dell'archivio non cambia.
     */
    public List<Prenotazione> getPrenotazioni() {
        List<Prenotazione> prenotazioniRegistrate = new ArrayList<>(prenotazioni.values());
        return prenotazioniRegistrate;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni pianificate per una specifica data.
     * 
     * @param data la data di interesse.
     * @return una lista di prenotazioni attive nella data indicata.
     * 
     * @pre data != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public List<Prenotazione> getPrenotazioniInData(LocalDate data) {
        List<Prenotazione> prenotazioniFiltrate = new ArrayList<>();

        if(data == null){
            return null;
        }
        
        for(Prenotazione p : prenotazioni.values()){
            if(data.equals(p.getData())){
                prenotazioniFiltrate.add(p);
            }
        }
        
        return prenotazioniFiltrate;
    }

    /**
     * @brief Restituisce la lista delle prenotazioni appartenenti a una determinata serie.
     * 
     * @param idSerie identificativo della serie.
     * @return una lista di prenotazioni associate alla serie.
     * 
     * @pre idSerie != null.
     * @post Lo stato dell'archivio non cambia.
     */
    public List<Prenotazione> getPrenotazioniSerie(String idSerie) {
        List<Prenotazione> prenotazioniSerieFiltrate = new ArrayList<>();
        
        if(idSerie == null){
            return null;
        }
        
        for(Prenotazione p : prenotazioni.values()){
            if(idSerie.equals(p.getIdSerie())){
                prenotazioniSerieFiltrate.add(p);
            }
        }
        
        return prenotazioniSerieFiltrate;
    }

    /**
     * @brief Aggiunge una lista di nuove prenotazioni all'archivio.
     * 
     * @param nuove lista di oggetti {@link Prenotazione} da aggiungere.
     * 
     * @pre nuove != null.
     * @post Le prenotazioni vengono inserite nell'archivio.
     */
    public void aggiungiPrenotazioni(List<Prenotazione> nuove) {
        if(nuove != null){
            for(Prenotazione p : nuove){
                if(p != null && p.getId() != null){
                    prenotazioni.put(p.getId(), p);
                }
            }
        }
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio tramite il suo ID.
     * 
     * @param id identificativo della prenotazione da rimuovere.
     * 
     * @pre id != null.
     * @post La prenotazione viene rimossa dall'archivio se presente.
     */
    public void rimuoviPrenotazione(String id) {
        if(id != null){
            prenotazioni.remove(id);
        }
    }

    /**
     * @brief Genera un nuovo identificativo univoco per una prenotazione.
     * 
     * @return una stringa rappresentante il nuovo ID univoco.
     * 
     * @pre nessuna.
     * @post Il contatore interno viene incrementato.
     */
    public String generaIdPrenotazione() {
        ultimoId++;
        return "P" + ultimoId;
    }

    /**
     * @brief Genera un nuovo identificativo univoco per una serie di prenotazioni.
     * 
     * @return una stringa rappresentante il nuovo ID univoco della serie.
     * 
     * @pre nessuna.
     * @post Il contatore interno viene incrementato.
     */
    public String generaIdSerie() {
        ultimoId++;
        return "S" + ultimoId; 
    } 
    
}