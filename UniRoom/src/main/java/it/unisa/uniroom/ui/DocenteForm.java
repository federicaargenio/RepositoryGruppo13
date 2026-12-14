package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.service.DocenteService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Finestra per inserire un nuovo docente o modificarne uno esistente.
 *
 * In modalità inserimento mostra i campi vuoti; in modalità modifica mostra i
 * dati attuali e il campo e-mail si vede ma non si può cambiare (l'e-mail è la
 * chiave del docente, AS-08).
 *
 * Il form non controlla i dati da solo: li passa a DocenteService, che usa il
 * Validatore. Quando il service solleva una ValidazioneException, il form legge
 * il campo indicato nell'eccezione e mostra il messaggio accanto a esso, senza
 * cancellare gli altri campi; con una ElementoDuplicatoException mostra
 * l'errore accanto all'e-mail. Se l'utente annulla, l'archivio non cambia.
 *
 * Si compila anche solo con la tastiera: Tab per muoversi, Invio per
 * confermare, Esc per annullare.
 *
 *
 * @invariant service != null
 * @invariant Il form non accede mai direttamente all'archivio: ogni
 *            modifica passa per il service.
 *
 * @see DocenteService
 * @see VistaDocenti
 *
 * @author StefaniaFriello
 */
public class DocenteForm {

    /** @brief Service a cui vengono passati i dati inseriti. */
    private DocenteService service;
    
    /** @brief Campo dell'e-mail istituzionale. */
    private TextField campoEmail;
    
    /** @brief Campo del nome. */
    private TextField campoNome;
    
    /** @brief Campo del cognome. */
    private TextField campoCognome;
    
    /** @brief Messaggio d'errore mostrato accanto al campo e-mail. */
    private Label erroreEmail;
    
    /** @brief Messaggio d'errore mostrato accanto al campo nome. */
    private Label erroreNome;
    
    /** @brief Messaggio d'errore mostrato accanto al campo cognome. */
    private Label erroreCognome;
    
    /** @brief Pulsante "Conferma": invia i dati al service (si attiva anche con Invio). */
    private Button bottoneConferma;
    
    /** @brief Pulsante "Annulla": chiude senza salvare (si attiva anche con Esc). */
    private Button bottoneAnnulla;
    
    /** @brief Finestra modale del form, creata a ogni apertura. */
    private Stage finestra;
    
    /** @brief Docente da restituire al chiamante; null se l'utente annulla. */
    private Docente risultato;
    
    /** @brief true se il form è in modalità modifica, false in inserimento. */
    private boolean modalita;

    /**
     * @brief Crea il form dei docenti.
     *
     * @param service service dei docenti usato per inserire e modificare.
     *
     * @pre service != null
     * @post Il form usa il service ricevuto; nessuna finestra è aperta.
     */
    public DocenteForm(DocenteService service){

        this.service = service;

    }
    
    
    /**
     * @brief Gestisce il pulsante "Conferma": passa i dati al service e
     *        mostra gli eventuali errori accanto ai campi.
     *
     * Se l'operazione riesce chiude la finestra; con ValidazioneException o
     * ElementoDuplicatoException la finestra resta aperta e gli altri valori
     * non vengono cancellati. Con PersistenzaException il docente
     * è già in memoria: mostra l'errore e chiude comunque.
     *
     * @pre La finestra è aperta.
     * @post Se la finestra è chiusa, risultato contiene il docente inserito
     *       o modificato (oppure null se non è stato trovato).
     */
    private void gestisciConferma() {
        
        pulisciErrori();

        String email = campoEmail.getText();
        String nome = campoNome.getText();
        String cognome = campoCognome.getText();

        try {

            if (modalita) {
                risultato = service.modificaDocente(email, nome, cognome);
            } else {
                risultato = service.inserisciDocente(email, nome, cognome);
            }
            finestra.close();

        } catch (ValidazioneException e) {

            mostraErroreCampo(e.getCampo(), e.getRegola());

        } catch (ElementoDuplicatoException e) {

            mostraErroreCampo("email", "E-mail già presente: " + e.getChiave());

        } catch (ElementoNonTrovatoException e) {

            Messaggi.mostraErrore("Docente non trovato", Messaggi.testoErrore(e));
            risultato = null;
            finestra.close();

        } catch (PersistenzaException e) {

            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));
            risultato = service.trovaDocente(email);
            finestra.close();

        }
        
    }
    
    /**
     * @brief Gestisce il pulsante "Annulla": chiude il form senza salvare.
     *
     * @pre La finestra è aperta.
     * @post risultato == null, la finestra è chiusa e il service non è
     *       stato chiamato (l'archivio non cambia, PO-01).
     */
    private void gestisciAnnulla(){
        
        risultato = null;
        finestra.close();
        
    }
    
    /**
     * @brief Crea la finestra del form con campi vuoti, errori vuoti e pulsanti.
     *
     * L'ordine in cui i controlli sono aggiunti decide l'ordine del tasto Tab.
     * "Conferma" è il pulsante predefinito (Invio), "Annulla" quello di
     * annullamento (Esc); anche la chiusura con la X vale come annullamento.
     *
     * @param proprietario finestra rispetto alla quale il form è modale.
     * @param titolo       titolo della finestra.
     *
     * @pre proprietario != null && titolo != null
     * @post finestra != null, modale, non ancora visibile; risultato == null.
     */
    private void creaFinestra(Stage proprietario, String titolo){
        
        risultato = null;

        campoEmail = new TextField();
        campoNome = new TextField();
        campoCognome = new TextField();

        erroreEmail = new Label();
        erroreNome = new Label();
        erroreCognome = new Label();
        erroreEmail.setStyle("-fx-text-fill: red;");
        erroreNome.setStyle("-fx-text-fill: red;");
        erroreCognome.setStyle("-fx-text-fill: red;");

        bottoneConferma = new Button("Conferma");
        bottoneAnnulla = new Button("Annulla");
        bottoneConferma.setDefaultButton(true);
        bottoneAnnulla.setCancelButton(true);
        bottoneConferma.setOnAction(e -> gestisciConferma());
        bottoneAnnulla.setOnAction(e -> gestisciAnnulla());

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(8);
        griglia.setPadding(new Insets(15));

        griglia.add(new Label("E-mail istituzionale"), 0, 0);
        griglia.add(campoEmail, 1, 0);
        griglia.add(erroreEmail, 2, 0);

        griglia.add(new Label("Nome"), 0, 1);
        griglia.add(campoNome, 1, 1);
        griglia.add(erroreNome, 2, 1);

        griglia.add(new Label("Cognome"), 0, 2);
        griglia.add(campoCognome, 1, 2);
        griglia.add(erroreCognome, 2, 2);

        HBox pulsanti = new HBox(10, bottoneConferma, bottoneAnnulla);
        pulsanti.setAlignment(Pos.CENTER_RIGHT);
        griglia.add(pulsanti, 1, 3, 2, 1);

        finestra = new Stage();
        finestra.initOwner(proprietario);
        finestra.initModality(Modality.WINDOW_MODAL);
        finestra.setTitle(titolo);
        finestra.setScene(new Scene(griglia));
        finestra.getScene().getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());
        finestra.setOnCloseRequest(e -> risultato = null);
        
    }
    
    /**
     * @brief Cancella i messaggi d'errore mostrati accanto ai campi.
     *
     * @pre Le tre etichette d'errore esistono.
     * @post Le tre etichette d'errore sono vuote; i campi non cambiano.
     */
    private void pulisciErrori(){
        
        erroreEmail.setText("");
        erroreNome.setText("");
        erroreCognome.setText("");
        
    }
    
    /**
     * @brief Mostra un messaggio d'errore accanto al campo indicato e ci
     *        sposta il cursore.
     *
     * @param campo     nome del campo ("email", "nome" o "cognome"), come
     *                  in ValidazioneException.getCampo().
     * @param messaggio testo da mostrare.
     *
     * @pre messaggio != null
     * @post L'etichetta d'errore del campo contiene messaggio; gli altri
     *       campi non cambiano.
     */
    private void mostraErroreCampo(String campo,String messaggio){
        
        if ("email".equals(campo)) {
            erroreEmail.setText(messaggio);
            campoEmail.requestFocus();
        } else if ("nome".equals(campo)) {
            erroreNome.setText(messaggio);
            campoNome.requestFocus();
        } else if ("cognome".equals(campo)) {
            erroreCognome.setText(messaggio);
            campoCognome.requestFocus();
        } else {
            Messaggi.mostraErrore("Dati non validi", messaggio);
        }

    }


    /**
     * @brief Apre la finestra vuota per l'inserimento di un nuovo docente.
     *
     * Alla conferma chiama DocenteService.inserisciDocente(); se il service
     * solleva un'eccezione la finestra resta aperta e mostra l'errore.
     *
     * @param proprietario finestra principale, rispetto alla quale il form è modale.
     * @return il docente inserito, oppure null se l'utente annulla.
     *
     * @pre proprietario != null
     * @pre PC-01: l'archivio è stato caricato e la schermata principale è visibile.
     * @post Se il risultato != null, il docente è nell'archivio e l'archivio è
     *       salvato (oppure è stato mostrato l'errore di salvataggio, RF-PER-05).
     * @post Se il risultato == null, l'archivio è invariato (PO-01).
     * @post La finestra è chiusa quando il metodo termina.
     */
    public Docente mostraInserimento(Stage proprietario){

        creaFinestra(proprietario, "Nuovo docente");

        modalita = false;
        finestra.showAndWait();
        
        return risultato;
       
    }

    /**
     * @brief Apre la finestra precompilata per modificare nome e cognome di un docente.
     *
     * Il campo e-mail è disabilitato. Alla conferma chiama
     * DocenteService.modificaDocente().
     *
     * @param proprietario finestra principale, rispetto alla quale il form è modale.
     * @param docente      docente da modificare, selezionato nella tabella.
     * @return il docente aggiornato, oppure null se l'utente annulla.
     *
     * @pre proprietario != null && docente != null
     * @pre docente è presente nell'archivio.
     * @post L'e-mail del docente non cambia.
     * @post Se il risultato != null, il docente ha i nuovi nome e cognome.
     * @post Se il risultato == null, l'archivio è invariato (PO-01).
     * @post La finestra è chiusa quando il metodo termina.
     */
    public Docente mostraModifica(Stage proprietario, Docente docente){

        creaFinestra(proprietario, "Modifica docente");
  
        modalita = true;
        
        campoEmail.setText(docente.getEmail());
        campoNome.setText(docente.getNome());
        campoCognome.setText(docente.getCognome());
        
        campoEmail.setDisable(true);
        
        finestra.showAndWait();
        return risultato;
                

    }

}
