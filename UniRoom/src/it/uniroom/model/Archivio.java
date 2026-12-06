/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.TreeMap;

/**
 *
 * @author Federica Argenio
 */
public class Archivio implements Serializable{
    private TreeMap<String, Aula> aule;
    private HashMap<String, Docente> docenti;
    private HashMap<String, Prenotazione> prenotazioni;
    private long ultimoId;
    
    public Archivio(){
        this.aule = new TreeMap<>();
        this.docenti = new HashMap<>();
        this.prenotazioni = new HashMap<>();
        this.ultimoId = 0;
    }
    
    public Aula trovaAula(String codice){
        return null;
    }
    
    public List<Aula> getAule() {
        return null;
    }

    public void aggiungiAula(Aula a) {
        
    }

    public void rimuoviAula(String codice) {
        
    }

    public int contaPrenotazioniAula(String codice) {
        return 0;
    }

    public Docente trovaDocente(String email) {
        return null;
    }

    public List<Docente> getDocenti() {
        return null;
    }

    public void aggiungiDocente(Docente d) {
        
    }

    public void rimuoviDocente(String email) {
        
    }

    public int contaPrenotazioniDocente(String email) {
        return 0;
    }

    public Prenotazione trovaPrenotazione(String id) {
        return null;
    }

    public List<Prenotazione> getPrenotazioni() {
        return null;
    }

    public List<Prenotazione> getPrenotazioniInData(LocalDate data) {
        return null;
    }

    public List<Prenotazione> getPrenotazioniSerie(String idSerie) {
        return null;
    }

    public void aggiungiPrenotazioni(List<Prenotazione> nuove) {
        
    }

    public void rimuoviPrenotazione(String id) {
        
    }

    public String generaIdPrenotazione() {
        return null;
    }

    public String generaIdSerie() {
        return null;
    } 
    
}
