/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.ui;

import it.uniroom.model.Aula;
import it.uniroom.service.AulaService;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @file VistaAula.java
 * @class VistaAula
 * @brief Pannello grafico dell'area "Aule" nella schermata principale.
 * 
 * Permette di visualizzare l'elenco delle aule in tabella, filtrare per nome codice
 * e capienza minima, e avviare le operazioni di inserimento, modifiche e cancellazione.
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class VistaAule {
    
    /** Riferimento al service per le operazioni sulle aule. */
    private final AulaService service;
    
    /** Tabella principale per la visualizzazione delle aule. */
    private TableView<Aula> tabella;
    private TableColumn <Aula, String> colonnaCodice;
    private TableColumn <Aula, String> colonnaNome;
    private TableColumn <Aula, String> colonnaEdificio;
    private TableColumn <Aula, String> colonnaPiano;
    private TableColumn <Aula, String> colonnaCapienza;
    
    /** Campi di testo per i criteri di ricerca. */
    private TextField campoNome;
    private TextField campoCodice;
    private TextField campoCapienza;
    
    /** Etichetta per il conteggio delle aule visualizzate e segnaposto per elenco vuoto. */
    private Label etichettaConteggio;
    private Label messaggioVuoto;
    
    /** Pulsanti per le azioni utente. */
    private Button bottoneNuova;
    private Button bottoneModifica;
    private Button bottoneCancella;
    private Button bottoneCerca;
    
    /** Nodo radice del layout grafico di questa vista. */
    private Parent nodoRadice;


    /**
     * @breif Costruisce la vista Aule, inizializzando i componenti grafici e i listener.
     * 
     * @param service  Il service delle aule utilizzato per recuperare e manipolare i dati.
     */
    public VistaAule(AulaService service) {
        this.service = service;
        // DA FARE: Inizializzare il layout, tabella, colonne, campi di ricerca, bottoni ed eventi.
    }
    
    
    /**
     * @breif Restituisce il nodo grafico radice dell'area Aule da inserire nella TabPane principale.
     * 
     * @return Il contenitore {@link Parent} della vista.
     */
    public Parent getNodo(){
        return nodoRadice;
    }
    
    
    /**
     * @breif Ricerca i dati delle aule dal service e aggiorna la tabella e il conteggio.
     */
    public void aggiorna(){
        // DA FARE: Chiamare service.elencaAule() aggiornare tabella, etichettaConteggio e messaggioVuoto.
    }
    
    
    /**
     * @breif Gestisce il clic sul pulsante "Nuova Aula" aprendo {@link AulaForm} in modalità inserimento.
     */
    public void gestisciInserimento(){
        // DA FARE: Aprire AulaForm.mostraInserimento(), se esisto != null chiamare aggiorna () e mostrare successo.
    }
    
    
    /**
     * @breif Gestisce il clic sul pulsante "Modifica" aprendo {@link AulaForm} con l'aula selezionata.
     */
    public void gestisciModifica(){
        // DA FARE: Recuperare aula selezionata, aprire AulaForm.mostraModifica(), aggiornare vista.
    }
    
    
    /**
     * @breif Gestisce il clic sul pulsante "Cancella" verificando prima le prenotazioni collegate.
     */
    public void gestisciCancellazione(){
        // DA FARE: Chiamare service.contaPrenotazioniCOllegate(); se > 0 mostra errore, altrimenti ConfermaDialog e cancellaAula().
    }
    
    
    /**
     * @breif Gestisce il clic sul pulsante "Cerca" filtrando la tabella in base ai criteri inseriti.
     */
    public void gestisciRicerca(){
        // DA FARE: CHiamare service.cercaAula(), gestire eventuale ValidazioneException e aggiornare tabella.
    }
}
