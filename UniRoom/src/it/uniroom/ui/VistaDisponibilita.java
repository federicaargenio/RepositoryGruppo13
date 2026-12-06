/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.ui;

import it.uniroom.model.Aula;
import it.uniroom.service.PrenotazioneService;
import java.time.LocalTime;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @file VistaDisponibilita.java
 * @class VistaDisponibilita
 * @brief Pannello grafico dell'area "Disponibilità" nella schermata principale.
 * 
 * Consenti all'utente di cercare le aule libere in una specifica data, fascia oraria
 * (a passi di 15 minuti) e capienza minima facoltativa, permettendo poi di avviare 
 * direttamente una prenotazione per l'aula selezionata.
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class VistaDisponibilita {
    
    /** Riferimento al service delle prenotazioni per la ricerca delle aule libere. */
    private final PrenotazioneService service;

    /** Riferimento al form condiviso per l'inserimento di una nuova prenotazione. */
    private final PrenotazioneForm form;
    
    /** Selettore della data di interesse. */
    private DatePicker sceltaData;
    
    /** Elenchi a passi di 15 minuti per la selezione dell'ora di inizio e di fine. */ 
    private ListView<LocalTime> listaInizio;
    private ListView<LocalTime> listaFine;
    
    /** Campo di testo per la capienza minima facoltativa (1-1000). */
    private TextField campoCapienza;
    
    /** Pulsanti per avviare la ricerca e per prenotare l'aula selezionata. */
    private Button bottoneCerca;
    private Button bottonePrenota;
    
    /** Tabella delle aule risultate disponibili. */
    private TableView<Aula> tabella;
    
    /** Etichetta per il conteggio dei risultati e messaggio per elenco avuto. */
    private Label etichettaConteggio;
    private Label messaggioVuoto;
    
    /** Nodo radice del layout grafico di questa vista. */
    private Parent nodoRadice;
    
    
    /**
     * @breif Costruisce la vista Disponibilità e inizializza i selettori orari e la tabella.
     * 
     * @param service  Il service delle prenotazioni.
     * @param form     Il form di protezione da aprire al click su "Prenota".
     */
    public VistaDisponibilita(PrenotazioneService service, PrenotazioneForm form) {
        this.service = service;
        this.form = form;
        // DA FARE: Inizializzare il layout, DatePicker, istView orari (passi 15 min), tabella e listener.
    }
    
    
    /**
     * @breif Restituisce il nodo grafico radice dell'area Disponibilità.
     * 
     * @return Il contenitore {@link Parent} della vista.
     */
    public Parent getNodo(){
        return nodoRadice;
    }
    
    
    /**
     * @breif Esegui la ricerca delle aule disponibili integrando {@link PrenotazioneService}.
     */
    public void gestisciRicerca(){
        // DA FARE: Leggere data, inizio, fine e capienza; Chiamare service.cercaAuleDisponibili(); Gestire ValidazioneException e aggiornare tabella.
    }
    
    
    /**
     * @breif Apre {@link PrenotazioneForm} Precompilato con l'aula selezionata, la data e gli orari cercati.
     */
    public void gestisciPrenota(){
        // DA FARE: Recuperare aula selezionata e parametri di ricerca, chiamare form.mostraInserimento(stage, aula, data, inizio, fine).
    }
    
    
    
      
}
