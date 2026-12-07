/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @file ControlloSovrapposizioni.java
 * @class ControlloSovrapposizioni
 * @brief Servizio per la verifica e la gestione delle sovrapposizioni temporali di aule e docenti.
 * Fornisce metodi per individuare eventuali conflitti di orario per aule specifiche o docenti
 * all'interno di un determinato intervallo temporale, attingendo ai dati dell'{@link Archivio}.
 * 
 * @see Archivio
 * @see Prenotazione
 * 
 * @author Federica Argenio
 */
public class ControlloSovrapposizioni {

    /** @brief Archivio di riferimento su cui effettuare i controlli di sovrapposizione. */
    private Archivio archivio;
    
    /**
     * @brief Costruisce un'istanza di ControlloSovrapposizioni associata a un archivio.
     * 
     * @param archivio l'oggetto {@link Archivio} contenente le prenotazioni da analizzare.
     * 
     * @pre archivio != null
     * @post L'archivio interno viene correttamente inizializzato.
     */
    public ControlloSovrapposizioni(Archivio archivio){
        this.archivio = archivio;
    }
    
    /**
     * @brief Restituisce la lista delle prenotazioni in conflitto per una specifica aula in un dato intervallo.
     * 
     * @param codiceAula codice identificativo dell'aula da verificare.
     * @param data       la data di interesse.
     * @param inizio     l'orario di inizio della fascia oraria.
     * @param fine       l'orario di fine della fascia oraria.
     * @return una lista di oggetti {@link Prenotazione} che si sovrappongono nella fascia indicata.
     * 
     * @pre codiceAula != null && data != null && inizio != null && fine != null
     * @post Lo stato del servizio e dell'archivio non cambiano.
     */
    public List<Prenotazione> conflittiAula (String codiceAula, LocalDate data, LocalTime inizio, LocalTime fine){
        if(codiceAula == null || data == null || inizio == null || fine == null){
            return null;
        }
        
        List<Prenotazione> conflitti = new ArrayList<>();
        Collection<Prenotazione> prenotazioniData = archivio.getPrenotazioniInData(data);
        if(prenotazioniData != null){
            for(Prenotazione p : prenotazioniData){
                if(p.getCodiceAula().equalsIgnoreCase(codiceAula)){
                    if(inizio.isBefore(p.getOraFine()) && p.getOraInizio().isBefore(fine)){
                     conflitti.add(p);
                    }
                }   
            }
        }
        
        return conflitti;
    }
    
    /**
     * @brief Restituisce la lista delle prenotazioni in conflitto per uno specifico docente in un dato intervallo.
     * 
     * @param emailDocente e-mail istituzionale del docente da verificare.
     * @param data         la data di interesse.
     * @param inizio       l'orario di inizio della fascia oraria.
     * @param fine         l'orario di fine della fascia oraria.
     * @return una lista di oggetti {@link Prenotazione} in conflitto per il docente nella fascia indicata.
     * 
     * @pre emailDocente != null && data != null && inizio != null && fine != null
     * @post Lo stato del servizio e dell'archivio non cambiano.
     */
    public List<Prenotazione> conflittiDocente (String emailDocente, LocalDate data, LocalTime inizio, LocalTime fine){
        if(emailDocente == null || data == null || inizio == null || fine == null){
            return null;
        }
        
        List<Prenotazione> conflitti = new ArrayList<>();
        Collection<Prenotazione> prenotazioniData = archivio.getPrenotazioniInData(data);
        if(prenotazioniData != null){
            for(Prenotazione p : prenotazioniData){
                if(p.getEmailDocente().equalsIgnoreCase(emailDocente)){
                    if(inizio.isBefore(p.getOraFine()) && p.getOraInizio().isBefore(fine)){
                     conflitti.add(p);
                    }
                }   
            }
        }
        
        return conflitti;    
    }
    
    /**
     * @brief Verifica se all'interno dell'intero archivio esistono sovrapposizioni non valide.
     * 
     * @return true se viene rilevata almeno una sovrapposizione, false altrimenti.
     * 
     * @pre nessuna.
     * @post Lo stato del servizio e dell'archivio non cambiano.
     */
    public boolean esistonoSovrapposizioni(){
        if(archivio == null || archivio.getPrenotazioni() == null){
            return false;
        }
        
        List<Prenotazione> prenotazioni = new ArrayList<>(archivio.getPrenotazioni());
        for(int i = 0; i < prenotazioni.size(); i++){
            for(int j = i+1; j < prenotazioni.size(); j++){
                Prenotazione p1 = prenotazioni.get(i);
                Prenotazione p2 = prenotazioni.get(j);
                
                if(p1.getData().equals(p2.getData())){
                    boolean stessaAula = p1.getCodiceAula().equalsIgnoreCase(p2.getCodiceAula());
                    boolean stessoDocente = p1.getEmailDocente().equalsIgnoreCase(p2.getEmailDocente());
                    
                    if (stessaAula || stessoDocente) {
                        if (p1.getOraInizio().isBefore(p2.getOraFine()) && p2.getOraInizio().isBefore(p1.getOraFine())) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }
    
}