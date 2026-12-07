/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.service.AulaService;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/**
 * @file VistaAule.java
 * @class VistaAule
 * @brief Pannello grafico dell'area "Aule" nella schermata principale.
 * 
 * Permette di visualizzare l'elenco delle aule in tabella, filtrare per nome, codice
 * e capienza minima, e avviare le operazioni di inserimento, modifica e cancellazione.
 * 
 * @invariant Il riferimento al service delle aule non è mai nullo.
 * 
 * @see it.unisa.uniroom.ui.AulaForm
 * @see it.unisa.uniroom.ui.ConfermaDialog
 * @see it.unisa.uniroom.service.AulaService
 * @see it.unisa.uniroom.ui.Messaggi
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class VistaAule {
    
    /** Riferimento al service per le operazioni sulle aule. */
    private final AulaService service;
    
    /** Tabella principale per la visualizzazione delle aule. */
    private TableView<Aula> tabella;
    /** Colonna della tabella per il codice dell'aula. */
    private TableColumn <Aula, String> colonnaCodice;
    /** Colonna della tabella per il nome dell'aula. */
    private TableColumn <Aula, String> colonnaNome;
    /** Colonna della tabella per l'edificio dell'aula. */
    private TableColumn <Aula, String> colonnaEdificio;
    /** Colonna della tabella per il piano dell'aula. */
    private TableColumn <Aula, Integer> colonnaPiano;
    /** Colonna della tabella per la capienza dell'aula. */
    private TableColumn <Aula, Integer> colonnaCapienza;
    
    /** Campo di testo per il criterio di ricerca per nome. */
    private TextField campoNome;
    /** Campo di testo per il criterio di ricerca per codice. */
    private TextField campoCodice;
    /** Campo di testo per il criterio di ricerca per capienza. */
    private TextField campoCapienza;
    
    /** Etichetta che mostra il numero di aule attualmente visualizzate. */
    private Label etichettaConteggio;
    /** Etichetta mostrata come segnaposto quando non ci sono aule da visualizzare. */
    private Label messaggioVuoto;
    
    /** Pulsante per aprire il modulo di inserimento di una nuova aula. */
    private Button bottoneNuova;
    /** Pulsante per aprire il modulo di modifica dell'aula selezionata. */
    private Button bottoneModifica;
    /** Pulsante per avviare la cancellazione dell'aula selezionata. */
    private Button bottoneCancella;
    /** Pulsante per eseguire la ricerca con i filtri inseriti. */
    private Button bottoneCerca;
    
    /** Nodo radice del layout grafico di questa vista. */
    private Parent nodoRadice;


    /**
     * @brief Costruisce la vista Aule, inizializzando i componenti grafici e i listener.
     * 
     * @param service  Il service delle aule utilizzato per recuperare e manipolare i dati.
     *
     * @pre Il parametro service non è nullo. 
     * @post L'istanza di VistaAule viene creata e i suoi componenti grafici vengono inizializzati.
     */
    public VistaAule(AulaService service) {
        this.service = service;
        // DA FARE: Inizializzare il layout, tabella, colonne, campi di ricerca, bottoni ed eventi.
    }
    
    
    /**
     * @brief Restituisce il nodo grafico radice dell'area Aule da inserire nella TabPane principale.
     * 
     * @return Il contenitore {@link Parent} della vista.
     * 
     * @pre nessuna.
     * @post Restituisce il nodo radice della VistaAule.
     */
    public Parent getNodo(){
        return nodoRadice;
    }
    
    
    /**
     * @brief Recupera i dati delle aule dal service e aggiorna la tabella e il conteggio.
     * 
     * @pre nessuna.
     * @post La tabella e l'etichetta di conteggio vengono aggiornate con l'elenco corrente delle aule.
     */
    public void aggiorna(){
        // DA FARE: Chiamare service.elencaAule() aggiornare tabella, etichettaConteggio e messaggioVuoto.
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Nuova Aula" aprendo {@link AulaForm} in modalità  inserimento.
     */
    private void gestisciInserimento(){
        // DA FARE: Aprire AulaForm.mostraInserimento(), se esito != null chiamare aggiorna () e mostrare successo.
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Modifica" aprendo {@link AulaForm} con l'aula selezionata.
     */
    private void gestisciModifica(){
        // DA FARE: Recuperare aula selezionata, aprire AulaForm.mostraModifica(), aggiornare vista.
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Cancella" verificando prima le prenotazioni collegate.
     */
    private void gestisciCancellazione(){
        // DA FARE: Chiamare service.contaPrenotazioniCollegate(); se > 0 mostra errore, altrimenti ConfermaDialog e cancellaAula().
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Cerca" filtrando la tabella in base ai criteri inseriti.
     */
    private void gestisciRicerca(){
        // DA FARE: Chiamare service.cercaAule(), gestire eventuale ValidazioneException e aggiornare tabella.
    }
}
