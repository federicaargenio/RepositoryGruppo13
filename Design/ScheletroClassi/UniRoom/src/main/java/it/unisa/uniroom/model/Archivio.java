/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.model;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author feder
 */
public class Archivio {
    private Map<String, Aula> aulaPerCodice;
    private Map<String, Docente> docentiPerEmail;
    private Map<String, Prenotazione> prenotazioniPerId;
    private Map<LocalDate, List<Prenotazione>> prenotazionePerData;
    private boolean sincronizzatoSuFile = true;
    
    public Archivio(){
        this.aulaPerCodice = new HashMap<>();
        this.docentiPerEmail = new HashMap<>();
        this.prenotazioniPerId = new HashMap<>();
        this.prenotazionePerData = new HashMap<>();
    }
    
    public void aggingiAula(Aula a){
        
    }
    
    public boolean rimuoviAula(String codice){
        
    }
    
    public Optional<Aula> trovaAulaPerCodice(String codice){
        
    }
    
    public List<Aula> getTutteLeAule(){
        
    }
    
    public void aggiungiDocente(Docente d){
        
    }
    
    public boolean rimuoviDocente(String email){
        
    }
    
    public Optional<Docente> trovaDocentePerEmail (String email){
        
    }
    
    public List<Docente> getTuttiDocenti(){
        
    }
    
    public void aggiungiPrenotazione(Prenotazione p){
        
    }
    
    public void aggiungiSeriePrenotazioni (List<Prenotazione> l){
        
    }
    
    public boolean rimuoviPrenotazione(String id){
        
    }
    
    public int rimuoviPrenotazioni(Collection<String> c){
        
    }
    
    public Optional<Prenotazione> trovaPrenotazionePerId(String id){
        
    }
    
    public List<Prenotazione> getTutteLePrenotazioni(){
        
    }
    
    public List<Prenotazione> getPrenotazioniPerData(LocalDate data){
        
    }
    
    public List<Prenotazione> getPrenotazioniPerSerie(String id){
        
    }
    
    public int contaPrenotazioniPerAula(String codiceAula){
        
    }
    
    public int contaPrenotazioniPerDocente(String emailDocente){
        
    }
    
    public boolean isSincronizzatoSuFile(){
        
    }
    
    public void setSincronizzatoSuFile(boolean stato){
        
    }
      
}
