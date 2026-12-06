/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import javafx.application.Application;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * @file FinestraPrincipale.java
 * @class FinestraPrincipale
 * @brief Finestra principale dell'applicazione grafica JavaFX per il sistema UniRoom.
 * Gestisce il contenitore principale a schede (TabPane) che raggruppa le diverse
 * viste del sistema (aule, docenti, prenotazioni, disponibilità) e il modulo di inserimento.
 * Estende la classe {@link Application} di JavaFX per l'avvio della GUI.
 * 
 * @see VistaAule
 * @see VistaDocenti
 * @see VistaPrenotazioni
 * @see VistaDisponibilita
 * @see PrenotazioneForm
 * 
 * @author Federica Argenio
 */
public class FinestraPrincipale extends Application {

    /** @brief Contenitore a schede principale per la navigazione tra le viste. */
    private TabPane schede;

    /** @brief Vista dedicata alla gestione e visualizzazione delle aule. */
    private VistaAule vistaAule;

    /** @brief Vista dedicata alla gestione e visualizzazione dei docenti. */
    private VistaDocenti vistaDocenti;

    /** @brief Vista dedicata alla gestione e visualizzazione delle prenotazioni. */
    private VistaPrenotazioni vistaPrenotazioni;

    /** @brief Vista dedicata alla verifica della disponibilità delle aule. */
    private VistaDisponibilita vistaDisponibilita;

    /** @brief Modulo/form per la creazione o modifica delle prenotazioni. */
    private PrenotazioneForm form;
    
    /**
     * @brief Inizializza e mostra l'interfaccia grafica principale dell'applicazione.
     * 
     * @param primaryStage lo stage principale fornito dal framework JavaFX.
     * @throws Exception se si verificano errori durante il caricamento della GUI.
     * 
     * @pre primaryStage != null.
     * @post Viene configurata e visualizzata la finestra principale con tutte le relative viste.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    /**
     * @brief Metodo principale di avvio dell'applicazione (entry point).
     * 
     * @param args argomenti passati da riga di comando.
     * 
     * @pre nessuna.
     * @post L'applicazione viene lanciata tramite JavaFX.
     */
    public static void main (String[] args){
        
    }
    
}