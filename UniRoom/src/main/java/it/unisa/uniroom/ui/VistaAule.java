/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.service.AulaService;
import java.util.List;
import java.util.Objects;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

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
        this.service = Objects.requireNonNull(service, "Il service non può essere null");
        
        campoNome = new TextField();
        campoNome.setPromptText("Nome aula...");
        campoNome.setOnAction(e -> gestisciRicerca());
        
        campoCodice = new TextField();
        campoCodice.setPromptText("Codice aula...");
        campoCodice.setOnAction(e -> gestisciRicerca());
        
        campoCapienza = new TextField();
        campoCapienza.setPromptText("Capienza minima...");
        campoCapienza.setOnAction(e -> gestisciRicerca());
        
        bottoneCerca = new Button("Cerca");
        bottoneCerca.setOnAction(e -> gestisciRicerca());
        
        HBox barraRicerca = new HBox(10, new Label("Nome: "), campoNome,  new Label("Codice: "), campoCodice,  new Label("Capienza minima: "), campoCapienza, bottoneCerca);
        barraRicerca.setAlignment(Pos.CENTER_LEFT);
        
        tabella = new TableView<>();
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        colonnaCodice = new TableColumn<>("Codice");
        colonnaCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        
        colonnaNome = new TableColumn<>("Nome");
        colonnaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        
        colonnaEdificio = new TableColumn<>("Edificio");
        colonnaEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        
        colonnaPiano = new TableColumn<>("Piano");
        colonnaPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        
        colonnaCapienza = new TableColumn<>("Capienza");
        colonnaCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
        
        tabella.getColumns().addAll(colonnaCodice, colonnaNome, colonnaEdificio, colonnaPiano, colonnaCapienza);
        
        messaggioVuoto = new Label("Nessuna aula presente.");
        tabella.setPlaceholder(messaggioVuoto);
        
        bottoneNuova = new Button("Nuova Aula");
        bottoneNuova.setOnAction(e -> gestisciInserimento());
            
        bottoneModifica = new Button("Modifica");
        bottoneModifica.setDisable(true);
        bottoneModifica.setOnAction(e -> gestisciModifica());
        
        bottoneCancella = new Button("Cancella");
        bottoneCancella.setDisable(true);
        bottoneCancella.setOnAction(e -> gestisciCancellazione());
        
        tabella.getSelectionModel().selectedItemProperty().addListener((obs, vecchiaSel, nuovaSel) ->{
            boolean nessunaSelezione = (nuovaSel == null);
            bottoneModifica.setDisable(nessunaSelezione);
            bottoneCancella.setDisable(nessunaSelezione);
        });
        
        etichettaConteggio = new Label("Aula visualizzate: 0");
        
        HBox barraAzioni = new HBox(10, bottoneNuova, bottoneModifica, bottoneCancella);
        barraAzioni.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(barraAzioni, Priority.ALWAYS);
        
        HBox barraInferiore = new HBox(10, barraAzioni, etichettaConteggio);
        barraInferiore.setAlignment(Pos.CENTER_RIGHT);
        
        VBox contenitore = new VBox(12, barraRicerca, tabella, barraInferiore);
        contenitore.setPadding(new Insets(14));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        
        this.nodoRadice = contenitore;
        aggiorna();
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
        List<Aula> elenco = service.elencaAule();
        messaggioVuoto.setText("Nessuna aula presente.");
        tabella.setItems(FXCollections.observableArrayList(elenco));
        etichettaConteggio.setText("Aule visualizzate: " + elenco.size());
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Nuova Aula" aprendo {@link AulaForm} in modalità inserimento.
     */
    private void gestisciInserimento(){
        Stage finestraPrincipale = (Stage) nodoRadice.getScene().getWindow();
        AulaForm form = new AulaForm(service);
        Aula esito = form.mostraInserimento(finestraPrincipale);
            
        if(esito != null){
            aggiorna();
            Messaggi.mostraSuccesso("Operazione completata", "Aula \"" + esito.getCodice() + "\" inserita correttamente.");
        }
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Modifica" aprendo {@link AulaForm} con l'aula selezionata.
     */
    private void gestisciModifica(){
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if(selezionata == null) return;
        
        Stage finestraPrincipale = (Stage) nodoRadice.getScene().getWindow();
        AulaForm form = new AulaForm(service);
        Aula esito = form.mostraModifica(finestraPrincipale, selezionata);
        
        if(esito != null){
            aggiorna();
            Messaggi.mostraSuccesso("Operazione completata", "Aula \"" + esito.getCodice() + "\" modificata correttamente.");
        }
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Cancella" verificando prima le prenotazioni collegate.
     */
    private void gestisciCancellazione(){
        Aula selezionata = tabella.getSelectionModel().getSelectedItem();
        if(selezionata == null) return;
        
        try{
            int collegata = service.contaPrenotazioniCollegate(selezionata.getCodice());
            if(collegata > 0){
                Messaggi.mostraErrore("Cancellazione non consentita", "Impossibile eliminare l'aula \"" + selezionata.getCodice() + "\": risultano " + collegata + " prenotazioni collegate.");
                return;
            }
            
            ConfermaDialog dialog = new ConfermaDialog();
            boolean confermato = dialog.mostra("Cancella aula", "Sei sicuro di voler eliminare definitivamente l'aula \"" + selezionata.getCodice() + " - " + selezionata.getNome() + "\"?");
        
            if(confermato){
                service.cancellaAula(selezionata.getCodice());
                aggiorna();
                Messaggi.mostraSuccesso("Operazione completata", "Aula \"" + selezionata.getCodice() + "\" eliminata.");
            }
        } catch(VincoloIntegritaException | ElementoNonTrovatoException | PersistenzaException e){
            Messaggi.mostraErrore("Errore", Messaggi.testoErrore(e));
            aggiorna();
        }
    }
    
    
    /**
     * @brief Gestisce il clic sul pulsante "Cerca" filtrando la tabella in base ai criteri inseriti.
     */
    private void gestisciRicerca(){
        try{
            List<Aula> risultati = service.cercaAule(campoNome.getText(), campoCodice.getText(), campoCapienza.getText());
            messaggioVuoto.setText("Nessuna aula corrispondente ai criteri selezionati.");
            tabella.setItems(FXCollections.observableArrayList(risultati));
            etichettaConteggio.setText("Aule visualizzate: " + risultati.size());
        } catch(ValidazioneException e){
            Messaggi.mostraErrore("Filtro non valido", Messaggi.testoErrore(e));
            campoCapienza.requestFocus();
        }
    }
}
