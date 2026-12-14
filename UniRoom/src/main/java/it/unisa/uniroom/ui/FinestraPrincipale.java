/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.persistence.FileArchivioRepository;
import it.unisa.uniroom.service.AulaService;
import it.unisa.uniroom.service.ControlloSovrapposizioni;
import it.unisa.uniroom.service.DocenteService;
import it.unisa.uniroom.service.PrenotazioneService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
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
        ArchivioRepository repository = new FileArchivioRepository();
        
        try{
            Archivio archivio = repository.carica();
            
            ControlloSovrapposizioni controlloSovrapposizioni = new ControlloSovrapposizioni(archivio);
            AulaService aulaService = new AulaService(archivio, repository);
            DocenteService docenteService = new DocenteService(archivio, repository);
            PrenotazioneService prenotazioneService = new PrenotazioneService(archivio, repository, controlloSovrapposizioni);
            
            form = new PrenotazioneForm(prenotazioneService, aulaService, docenteService);
            vistaAule = new VistaAule(aulaService);
            vistaDocenti = new VistaDocenti(docenteService);
            vistaPrenotazioni = new VistaPrenotazioni(prenotazioneService, aulaService, docenteService, form);
            vistaDisponibilita = new VistaDisponibilita(prenotazioneService, form);
            
            schede = new TabPane();
            Tab tabAule = new Tab ("Aule", vistaAule.getNodo());
            Tab tabDocenti = new Tab ("Docenti", vistaDocenti.getNodo());
            Tab tabPrenotazioni = new Tab ("Prenotazioni", vistaPrenotazioni.getNodo());
            Tab tabDisponibilita = new Tab ("Disponibilità", vistaDisponibilita.getNodo());
            
            tabAule.setClosable(false);
            tabDocenti.setClosable(false);
            tabPrenotazioni.setClosable(false);
            tabDisponibilita.setClosable(false);
            
            schede.getTabs().addAll(tabAule, tabDocenti, tabPrenotazioni, tabDisponibilita);
            
            Scene scene = new Scene(schede, 1000, 700);
            scene.getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());
            primaryStage.setTitle("UniRoom - Sistema di Prenotazione Aule");
            primaryStage.setScene(scene);
            primaryStage.setMinWidth(800);
            primaryStage.setMinHeight(600);
            primaryStage.show();           
        }catch (PersistenzaException e){
            Messaggi.mostraErrore("Errore di persistenza", Messaggi.testoErrore(e));
            Platform.exit();
        }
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
        launch(args);
    }
    
}