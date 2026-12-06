/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.ui;

import it.uniroom.model.Aula;
import it.uniroom.service.AulaService;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * @file AulaForm.java
 * @class AulaForm
 * @brief Finestra di dialogo modale per l'inserimento o la modifica di un'Aula.
 * 
 * Raccogli i dati inseriti dall'utente, li inoltra ad {@link AulaService} e visualizza
 * eventuali errori di valutazione o duplicazione direttamente accanto al campo interessato.
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaForm {
    
    /** Riferimento al service per la validazione e il salvataggio dei dati. */
    private final AulaService service;
    
    /** Campi di input per gli attributi dell'Aula. */
    private TextField campoCodice;
    private TextField campoNome;
    private TextField campoEdificio;
    private TextField campoPiano;
    private TextField campoCapienza;
    
    /** Etichette per la visualizzazione degli errori specifici per ciascun campo. */
    private Label erroreCodice;
    private Label erroreNome;
    private Label erroreEdificio;
    private Label errorePiano;
    private Label erroreCapienza;
    
    /** Pulsanti di conferma e annullamento dell'operazione. */
    private Button bottoneSalva;
    private Button bottoneAnnulla;
      
    /** Finestra modale corrente e risultato dell'operazione. */
    private Stage finestra;
    private Aula risultato;
    private boolean modalitaModifica;
    
    
    /**
     * @brief Costruisce il forno della gestione di un'Aula 
     * 
     * @param service  Il service delle aule a cui delegare inserimento e modifica.
     */
    public AulaForm(AulaService service){
        this.service = service;
        // DA FARE: Inizializzare i controlli grafici, etichetta errore e scorciatoie da tastiera. 
    }
    
    
    /**
     * @breif Apre la finestra modale con i campi vuoti per inserire una nuova Aula.
     * 
     * @param propretario  Lo {@link Stage} genitore rispetto a cui centrare e bloccare la finestra.
     * @return La nuova {@link Aula} inserita, oppure {@code null} se l'utente annulla. 
     */
    public Aula mostraInserimento(Stage proprietario){
        // DA FARE: Configurare modalità inserimento (codice abilitato, cambi vuoti), mostrare e attendere chiusura.
        return null;
    }
    
    
    /**
     * @breif Apre la finestra modale precompilata per modificare un'Aula esistente.
     * 
     * Il campo codice viene mostrato ma disabilitato per impedirne la modifica.
     * 
     * @param proprietario  Lo {@link Stage} genitore.
     * @param aula          L'Aula esistente da modificare.
     * @return L'{@link Aula} aggiornata, oppure {@code null} se l'utente annulla. 
     */
    public Aula mostraModifica(Stage proprietario, Aula aula){
        // DA FARE: Precompilare i campi con i dati di Aula, disabilitare campoCodice, mostrare e attendere.
        return null;
    }
    
    
    /**
     * @breif Gestisce il salvataggio inviando i dati al service e gestendo eventuali eccezioni sui campi.
     */
    private void gestisciSalva(){
       // DA FARE: Pulire errori precedenti, chiamare inserisciAula o modificaAula, gestire ValidazioneException / ElementoDuplicatoException / PersistenzaException.
    }
    
    
    /**
     * @breif Chiude la finestra modale, scartando le modifiche e impostando il risultato a {@code null}.
     */
    private void gestisciAnnulla(){
       // DA FARE: Impostare risultato = null e chiudere finestra.
    }
}
