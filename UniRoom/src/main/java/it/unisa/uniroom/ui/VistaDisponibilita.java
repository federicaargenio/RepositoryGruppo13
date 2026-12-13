/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @file VistaDisponibilita.java
 * @class VistaDisponibilita
 * @brief Pannello grafico dell'area "Disponibilità" nella schermata principale.
 * 
 * Consente all'utente di cercare le aule libere in una specifica data, fascia oraria
 * (a passi di 15 minuti) e capienza minima facoltativa, permettendo poi di avviare 
 * direttamente una prenotazione per l'aula selezionata.
 * 
 * @invariant I riferimenti al service delle prenotazioni e al form di prenotazione non sono mai nulli.
 * 
 * @see it.unisa.uniroom.ui.PrenotazioneForm
 * @see it.unisa.uniroom.service.PrenotazioneService
 * @see it.unisa.uniroom.ui.Messaggi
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
    
    /** Elenco a passi di 15 minuti per la selezione dell'ora di inizio. */ 
    private ListView<LocalTime> listaInizio;
    /** Elenco a passi di 15 minuti per la selezione dell'ora di fine. */ 
    private ListView<LocalTime> listaFine;
    
    /** Campo di testo per la capienza minima facoltativa (1-1000). */
    private TextField campoCapienza;
    
    /** Pulsante per avviare la ricerca delle aule disponibili. */
    private Button bottoneCerca;
    /** Pulsante per aprire il modulo di prenotazione per l'aula selezionata. */
    private Button bottonePrenota;
    
    /** Tabella delle aule risultate disponibili. */
    private TableView<Aula> tabella;
    
    /** Etichetta che mostra il numero di aule disponibili trovate. */
    private Label etichettaConteggio;
    /** Messaggio segnaposto visualizzato in caso di elenco vuoto. */
    private Label messaggioVuoto;
    
    /** Nodo radice del layout grafico di questa vista. */
    private Parent nodoRadice;
    
    
    /**
     * @brief Costruisce la VistaDisponibilita e inizializza i selettori orari e la tabella.
     * 
     * @param service  Il service delle prenotazioni.
     * @param form     Il form di prenotazione da aprire al click su "Prenota".
     * 
     * @pre I parametri service e form non sono nulli.
     * @post L'istanza di VistaDisponibilita viene creata con i selettori orari a passi di 15 minuti 
     *       e la tabella inizializzati.
     */
    public VistaDisponibilita(PrenotazioneService service, PrenotazioneForm form) {
        this.service = Objects.requireNonNull(service, "Il service non può essere null");
        this.form = Objects.requireNonNull(form, "Il form non può essere null");

        sceltaData = new DatePicker(LocalDate.now());
        sceltaData.setEditable(false);
        
        List<LocalTime> fasceInizio = new ArrayList<>();
        List<LocalTime> fasceFine = new ArrayList<>();
        
        for(int slot = 0; slot <95; slot ++){
            LocalTime inizioSlot = LocalTime.MIDNIGHT.plusMinutes(slot * 15L);
            LocalTime fineSlot = inizioSlot.plusMinutes(15);
            fasceInizio.add(inizioSlot);
            fasceFine.add(fineSlot);
        }
        
        listaInizio = new ListView<>(FXCollections.observableArrayList(fasceInizio));
        listaInizio.setPrefSize(100, 90);
        listaInizio.getSelectionModel().select(LocalTime.of(9, 0));
        
        listaFine = new ListView<>(FXCollections.observableArrayList(fasceFine));
        listaFine.setPrefSize(100, 90);
        listaFine.getSelectionModel().select(LocalTime.of(11, 0));
        
        campoCapienza = new TextField();
        campoCapienza.setPromptText("Opzionale (1-1000)...");
        campoCapienza.setPrefWidth(140);
        campoCapienza.setOnAction(e -> gestisciRicerca());
        
        bottoneCerca = new Button("Cerca Aule Libere");
        bottoneCerca.setOnAction(e -> gestisciRicerca());
        
        VBox boxData = new VBox(4, new Label("Data:"), sceltaData);
        VBox boxInizio = new VBox(4, new Label("Ora inizio:"), listaInizio);
        VBox boxFine = new VBox(4, new Label("Ora fine:"), listaFine);
        VBox boxCapienza = new VBox(4, new Label("Capienza minima :"), campoCapienza);
        
        HBox barraFiltri = new HBox(14, boxData, boxInizio, boxFine, boxCapienza, bottoneCerca);
        barraFiltri.setAlignment(Pos.BOTTOM_LEFT);
        
        tabella = new TableView<>();
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Aula, String> colCodice = new TableColumn<>("Codice");
        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
                
        TableColumn<Aula, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        TableColumn<Aula, String> colEdificio = new TableColumn<>("Edificio");
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));

        TableColumn<Aula, Integer> colPiano = new TableColumn<>("Piano");
        colPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));

        TableColumn<Aula, Integer> colCapienza = new TableColumn<>("Capienza");
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        
        tabella.getColumns().addAll(colCodice, colNome, colEdificio, colPiano, colCapienza);
        
        messaggioVuoto = new Label("Seleziona data e fascia oraria e clicca su \"Cerca Aule Libere\".");
        tabella.setPlaceholder(messaggioVuoto);
        
        bottonePrenota = new Button("Prenota");
        bottonePrenota.setDisable(true);
        bottonePrenota.setOnAction(e -> gestisciPrenota());
        
        tabella.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaSel, nuovaSel) -> {
            bottonePrenota.setDisable(nuovaSel == null);
        });
        
        etichettaConteggio = new Label("Aule disponibili: 0");
        
        HBox barraAzioni = new HBox(10, bottonePrenota);
        barraAzioni.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(barraAzioni, Priority.ALWAYS);
        
        HBox barraInferiore = new HBox(10, barraAzioni, etichettaConteggio);
        barraInferiore.setAlignment(Pos.CENTER_RIGHT);
        
        VBox contenitore = new VBox(12, barraFiltri, tabella, barraInferiore);
        contenitore.setPadding(new Insets(14));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        
        this.nodoRadice = contenitore;
        
    }
    
    
    /**
     * @brief Restituisce il nodo grafico radice dell'area Disponibilità.
     * 
     * @return Il contenitore {@link Parent} della vista.
     * 
     * @pre nessuna.
     * @post Restituisce il nodo radice della VistaDisponibilita.
     * 
     */
    public Parent getNodo(){
        return nodoRadice;
    }
    
    
    /**
     * @brief Esegue la ricerca delle aule disponibili integrando {@link PrenotazioneService}.
     */
    private void gestisciRicerca(){
        LocalDate data = sceltaData.getValue();
        LocalTime inizio = listaInizio.getSelectionModel().getSelectedItem();
        LocalTime fine = listaFine.getSelectionModel().getSelectedItem();
        String capienza = campoCapienza.getText();
        
        try{
            List<Aula> disponibili = service.cercaAuleDisponibili(data, inizio, fine, capienza);
            messaggioVuoto.setText("Nessuna aula disponibile per i criteri selezionati.");
            tabella.setItems(FXCollections.observableArrayList(disponibili));
            etichettaConteggio.setText("Aule disponibili: " + disponibili.size());
        } catch(ValidazioneException e){
            Messaggi.mostraErrore("Parametri non validi", Messaggi.testoErrore(e));
        }
    }
    
    
    /**
     * @brief Apre {@link PrenotazioneForm} precompilato con l'aula selezionata, la data e gli orari cercati.
     */
    private void gestisciPrenota(){
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if(selezionata == null) return;
        
        LocalDate data = sceltaData.getValue();
        LocalTime inizio = listaInizio.getSelectionModel().getSelectedItem();
        LocalTime fine = listaFine.getSelectionModel().getSelectedItem();
        
        Stage finestraPrincipale = (Stage) nodoRadice.getScene().getWindow();
        Object esito = form.mostraInserimento(finestraPrincipale, selezionata, data, inizio, fine);
        
        if(esito != null){
           gestisciRicerca();
        } 
    }
    
      
}
