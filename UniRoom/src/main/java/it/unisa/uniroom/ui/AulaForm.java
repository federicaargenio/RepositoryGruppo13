/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.service.AulaService;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.geometry.Insets;

/**
 * @file AulaForm.java
 * @class AulaForm
 * @brief Finestra di dialogo modale per l'inserimento o la modifica di un'Aula.
 * 
 * Raccoglie i dati inseriti dall'utente, li inoltra ad {@link AulaService} e visualizza
 * eventuali errori di validazione o duplicazione direttamente accanto al campo interessato.
 * 
 * @invariant Il riferimento al service delle aule non è mai nullo.
 * 
 * @see it.unisa.uniroom.ui.VistaAule
 * @see it.unisa.uniroom.service.AulaService
 * @see it.unisa.uniroom.ui.Messaggi
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaForm {
    
    /** Riferimento al service per la validazione e il salvataggio dei dati. */
    private final AulaService service;
    
    /** Campo di input per l'inserimento del codice dell'aula. */
    private TextField campoCodice;
    /** Campo di input per l'inserimento del nome dell'aula. */
    private TextField campoNome;
    /** Campo di input per l'inserimento dell'edificio dell'aula. */
    private TextField campoEdificio;
    /** Campo di input per l'inserimento del piano dell'aula. */
    private TextField campoPiano;
    /** Campo di input per l'inserimento della capienza dell'aula. */
    private TextField campoCapienza;
    
    /** Etichetta per la visualizzazione dell'errore relativo al codice. */
    private Label erroreCodice;
    /** Etichetta per la visualizzazione dell'errore relativo al nome. */
    private Label erroreNome;
    /** Etichetta per la visualizzazione dell'errore relativo all'edificio. */
    private Label erroreEdificio;
    /** Etichetta per la visualizzazione dell'errore relativo al piano. */
    private Label errorePiano;
    /** Etichetta per la visualizzazione dell'errore relativo alla capienza. */
    private Label erroreCapienza;
    
    /** Pulsante di conferma dell'operazione. */
    private Button bottoneSalva;
    /** Pulsante di annullamento dell'operazione. */
    private Button bottoneAnnulla;
      
    /** Finestra di dialogo modale corrente. */
    private Stage finestra;
    /** Oggetto Aula risultante dall'operazione. */
    private Aula risultato;
    /** Flag che indica se il form è aperto in modalità modifica (true) o inserimento (false). */
    private boolean modalitaModifica;
    
    
    /**
     * @brief Costruisce il form della gestione di un'Aula 
     * 
     * @param service  Il service delle aule a cui delegare inserimento e modifica.
     *
     * @pre Il parametro service non è nullo.
     * @post L'istanza di AulaForm viene inizializzata con il service e i controlli grafici predisposti.
     */
    public AulaForm(AulaService service){
        this.service = Objects.requireNonNull(service, "Il service non può essere null");
        
        campoCodice = new TextField();
        campoNome = new TextField();
        campoEdificio = new TextField();
        campoPiano = new TextField();
        campoCapienza = new TextField();
        
        erroreCodice = new Label();
        erroreNome = new Label();
        erroreEdificio = new Label();
        errorePiano = new Label();
        erroreCapienza = new Label();
        
        Label[] errori = {erroreCodice, erroreNome, erroreEdificio, errorePiano, erroreCapienza};
        for (Label err : errori){
            err.setTextFill(Color.RED);     // Colore
            err.setFont(Font.font(11));     // Grandezza font
            err.setWrapText(true);          // Va a capo se non ha spazio
            err.setVisible(false);          // Non visibile se l'errore non c'è
            err.setManaged(false);          // Non riserva spazio all'errore se non c'è
        }
        
        bottoneSalva = new Button ("Salva");
        bottoneSalva.setDefaultButton(true);
        bottoneSalva.setOnAction(e -> gestisciSalva());
        
        bottoneAnnulla = new Button ("Annulla");
        bottoneAnnulla.setCancelButton(true);
        bottoneAnnulla.setOnAction(e -> gestisciAnnulla());
    }
    
    
    /**
     * @brief Apre la finestra modale con i campi vuoti per inserire una nuova Aula.
     * 
     * @param proprietario  Lo {@link Stage} genitore rispetto a cui centrare e bloccare la finestra.
     * @return La nuova {@link Aula} inserita, oppure {@code null} se l'utente annulla. 
     * 
     * @pre nessuna.
     * @post Mostra il form vuoto in modalità modale; restituisce l'aula creata al salvataggio
     *       oppure null se l'utente annulla.
     */
    public Aula mostraInserimento(Stage proprietario){
        this.modalitaModifica= false;
        this.risultato = null;
        
        campoCodice.clear();
        campoCodice.setDisable(false);
        campoNome.clear();
        campoEdificio.clear();
        campoPiano.clear();
        campoCapienza.clear();
        
        mostraFinestra(proprietario, "Nuova aula");
        return risultato;
    }
    
    
    /**
     * @brief Apre la finestra modale precompilata per modificare un'Aula esistente.
     * 
     * Il campo codice viene mostrato ma disabilitato per impedirne la modifica.
     * 
     * @param proprietario  Lo {@link Stage} genitore.
     * @param aula          L'Aula esistente da modificare.
     * @return L'{@link Aula} aggiornata, oppure {@code null} se l'utente annulla. 
     * 
     * @pre Il parametro aula non è nullo.
     * @post Mostra il form precompilato con il campo codice disabilitato; restituisce l'aula 
     *       aggiornata al salvataggio oppure null se l'utente annulla.
     */
    public Aula mostraModifica(Stage proprietario, Aula aula){
        Objects.requireNonNull(aula, "L'aula da modificare non può essere null");
        this.modalitaModifica= true;
        this.risultato = null;
        
        campoCodice.setText(aula.getCodice());
        campoCodice.setDisable(true);
        campoNome.setText(aula.getNome());
        campoEdificio.setText(aula.getEdificio());
        campoPiano.setText(String.valueOf(aula.getPiano()));
        campoCapienza.setText(String.valueOf(aula.getCapienza()));
        
        mostraFinestra(proprietario, "Modifica aula");
        return risultato;
    }
    
    /**
     * @brief Costruisce la scena della finestra modale, la mostra e attende la chiusura.
     */
    private void mostraFinestra(Stage proprietario, String titolo){
        TextField[] campi = {campoCodice, campoNome, campoEdificio, campoPiano, campoCapienza};
        Label[] errori = {erroreCodice, erroreNome, erroreEdificio, errorePiano, erroreCapienza};
        String[] etichette = {"Codice (*)", "Nome (*)", "Edificio (*)", "Piano (*)", "Capienza (*)"};
        
        for (int i=0; i<campi.length; i++){
            campi[i].setStyle("");
            errori[i].setText("");
            errori[i].setVisible(false);
            errori[i].setManaged(false);
        }
        
        GridPane griglia = new GridPane();
        griglia.setHgap(12);
        griglia.setVgap(8);
        
        for (int i=0; i<campi.length; i++){
            Label lbl = new Label(etichette[i]);
            lbl.setMinWidth(100);
            VBox boxCampo = new VBox(3, campi[i], errori[i]);
            griglia.add(lbl, 0, i);
            griglia.add(boxCampo, 1, i);
        }
        
        HBox pulsanti = new HBox(10, bottoneAnnulla, bottoneSalva);
        pulsanti.setAlignment(Pos.CENTER_RIGHT);
        
        VBox radice = new VBox(10, griglia, pulsanti);
        radice.setPadding(new Insets(18));
        radice.setPrefWidth(420);
        
        finestra = new Stage();
        finestra.setTitle(titolo);
        finestra.initModality(Modality.WINDOW_MODAL);
        if(proprietario != null){
            finestra.initOwner(proprietario);
        }
        finestra.setResizable(false);
        finestra.setOnCloseRequest(e -> risultato = null);
        finestra.setScene(new Scene(radice));
        finestra.getScene().getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());
        
        if(modalitaModifica){
            campoNome.requestFocus();
        } else {
            campoCodice.requestFocus();
        }
        
        finestra.showAndWait();
    }
    
    /**
     * @brief Gestisce il salvataggio inviando i dati al service e gestendo eventuali eccezioni sui campi.
     */
    private void gestisciSalva(){
        TextField[] campi = {campoCodice, campoNome, campoEdificio, campoPiano, campoCapienza};
        Label[] errori = {erroreCodice, erroreNome, erroreEdificio, errorePiano, erroreCapienza};
        
        for (int i=0; i<campi.length; i++){
            campi[i].setStyle("");
            errori[i].setText("");
            errori[i].setVisible(false);
            errori[i].setManaged(false);
        }
    
        try{
            if(modalitaModifica){
                risultato = service.modificaAula(campoCodice.getText(), campoNome.getText(), campoEdificio.getText(), campoPiano.getText(), campoCapienza.getText());
            } else {
                risultato = service.inserisciAula(campoCodice.getText(), campoNome.getText(), campoEdificio.getText(), campoPiano.getText(), campoCapienza.getText());
            }
            finestra.close();
           
        } catch (ValidazioneException e){
            TextField targetCampo = campoCodice;
            Label targetErrore = erroreCodice;
            
            if("nome".equalsIgnoreCase(e.getCampo())){
                targetCampo = campoNome;
                targetErrore = erroreNome;
            } else if("edificio".equalsIgnoreCase(e.getCampo())){
                targetCampo = campoEdificio;
                targetErrore = erroreEdificio;
            } else if("piano".equalsIgnoreCase(e.getCampo())){
                targetCampo = campoPiano;
                targetErrore = errorePiano;
            } else if("capienza".equalsIgnoreCase(e.getCampo())){
                targetCampo = campoCapienza;
                targetErrore = erroreCapienza;
            }
            
            targetCampo.setStyle("-fx-border-color: #c62828; -fx-border-radius: 3;");
            targetErrore.setText(Messaggi.testoErrore(e));
            targetErrore.setVisible(true);
            targetErrore.setManaged(true);
            targetCampo.requestFocus();
            
        } catch (ElementoDuplicatoException e){
            campoCodice.setStyle("-fx-border-color: #c62828; -fx-border-radius: 3;");
            erroreCodice.setText(Messaggi.testoErrore(e));
            erroreCodice.setVisible(true);
            erroreCodice.setManaged(true);
            campoCodice.requestFocus();
                
        } catch (PersistenzaException e){
            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));
            finestra.close();
            
        } catch (ElementoNonTrovatoException e){
            Messaggi.mostraErrore("Errore", Messaggi.testoErrore(e));
            risultato = null;
            finestra.close();
            
        }
        
    }
    
    
    /**
     * @brief Chiude la finestra modale, scartando le modifiche e impostando il risultato a {@code null}.
     */
    private void gestisciAnnulla(){
       this.risultato = null;
       if(finestra != null){
           finestra.close();
       }
    }
}
