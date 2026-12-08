package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.service.DocenteService;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @brief Area "Docenti" della schermata principale.
 *
 * Mostra la tabella dei docenti (cognome, nome, e-mail), ordinati per cognome
 * e nome, con sopra il numero dei docenti visualizzati. Permette di cercare
 * per cognome (anche parziale) o per e-mail e offre i pulsanti "Nuovo",
 * "Modifica" e "Cancella". Se non ci sono docenti o la ricerca non produce
 * risultati mostra "Nessun docente trovato".
 *
 * "Nuovo" e "Modifica" aprono DocenteForm. Alla pressione di "Cancella" la vista
 * chiede prima al service il numero di prenotazioni collegate
 * (contaPrenotazioniCollegate): se è maggiore di zero mostra l'errore con il
 * numero e suggerisce di cancellare prima le prenotazioni, senza aprire la
 * conferma; altrimenti apre ConfermaDialog e, se l'utente conferma, chiama
 * cancellaDocente. Così l'ordine è lo stesso di UC-08 (prima la verifica,
 * poi la conferma).
 *
 *
 * @invariant service != null && tabella != null
 * @invariant Il numero mostrato sopra la tabella è uguale al numero di righe
 *            della tabella (RF-UI-09).
 * @invariant Le righe della tabella sono ordinate per cognome e, a parità,
 *            per nome.
 * @invariant La vista non accede mai direttamente all'archivio: passa sempre
 *            per il service.
 *
 * @see DocenteService
 * @see DocenteForm
 * @see ConfermaDialog
 * @see Messaggi
 *
 * @author StefaniaFriello
 */
public class VistaDocenti {

    /** @brief Service dei docenti, unico punto di accesso ai dati. */
    private DocenteService service;

    /** @brief Tabella dei docenti (colonne cognome, nome, e-mail). */
    private TableView<Docente> tabella;
    
    /** @brief Colonna del cognome. */
    private TableColumn<Docente,String> colonnaCognome;
    
    /** @brief Colonna del nome. */
    private TableColumn<Docente,String> colonnaNome;
    
    /** @brief Colonna dell'e-mail. */
    private TableColumn<Docente,String> colonnaEmail;
    
    /** @brief Criterio di ricerca: cognome o parte del cognome. */
    private TextField campoCognome;
    
    /** @brief Criterio di ricerca: e-mail esatta. */
    private TextField campoEmail;
    
    /** @brief Numero dei docenti visualizzati, mostrato sopra la tabella. */
    private Label etichettaConteggio;
    
    /**
     * @brief Messaggio "Nessun docente trovato", mostrato dalla
     *        tabella al posto delle righe quando è vuota.
     */
    private Label messaggioVuoto;
    
    /** @brief Pulsante "Nuovo": apre DocenteForm in inserimento. */
    private Button bottoneNuovo;
    
    /** @brief Pulsante "Modifica": apre DocenteForm sul docente selezionato. */
    private Button bottoneModifica;
    
    /** @brief Pulsante "Cancella": cancella il docente selezionato. */
    private Button bottoneCancella;
    
    /** @brief Pulsante "Cerca": applica i criteri di ricerca. */
    private Button bottoneCerca;
    
    /** @brief Contenitore di tutta l'area, restituito da getNodo(). */
    private Parent nodoRadice;
    
    /** @brief Form per inserire e modificare i docenti, creato una sola volta. */
    private DocenteForm form;
    
    /** @brief Finestra di conferma usata prima di ogni cancellazione. */
    private ConfermaDialog conferma;
    

    /**
     * @brief Crea l'area Docenti.
     *
     * @param service service dei docenti.
     *
     * @pre service != null
     * @pre Il toolkit JavaFX è avviato.
     * @post La vista usa il service ricevuto.
     */
    public VistaDocenti(DocenteService service){

        this.service = service;
        this.form = new DocenteForm(this.service);
        this.conferma = new ConfermaDialog();
        
        // Riga di ricerca
        campoCognome = new TextField();
        campoCognome.setPromptText("Cognome (anche parziale)");
        campoEmail = new TextField();
        campoEmail.setPromptText("E-mail esatta");
        bottoneCerca = new Button("Cerca");
        HBox rigaRicerca = new HBox(10, new Label("Cognome"), campoCognome,
                new Label("E-mail"), campoEmail, bottoneCerca);
        rigaRicerca.setAlignment(Pos.CENTER_LEFT);

        // Conteggio
        etichettaConteggio = new Label();

        // Tabella
        tabella = new TableView<>();
        colonnaCognome = new TableColumn<>("Cognome");
        colonnaCognome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognome()));
        colonnaNome = new TableColumn<>("Nome");
        colonnaNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));
        colonnaEmail = new TableColumn<>("E-mail");
        colonnaEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        tabella.getColumns().add(colonnaCognome);
        tabella.getColumns().add(colonnaNome);
        tabella.getColumns().add(colonnaEmail);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        messaggioVuoto = new Label(Messaggi.INFO_NESSUN_DOCENTE);
        tabella.setPlaceholder(messaggioVuoto);

        // Pulsanti
        bottoneNuovo = new Button("Nuovo");
        bottoneModifica = new Button("Modifica");
        bottoneCancella = new Button("Cancella");
        HBox rigaPulsanti = new HBox(10, bottoneNuovo, bottoneModifica, bottoneCancella);

        // Modifica e Cancella attivi solo con un docente selezionato
        bottoneModifica.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());
        bottoneCancella.disableProperty().bind(tabella.getSelectionModel().selectedItemProperty().isNull());

        // Contenitore principale
        VBox contenitore = new VBox(10, rigaRicerca, etichettaConteggio, tabella, rigaPulsanti);
        contenitore.setPadding(new Insets(15));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        nodoRadice = contenitore;

        // Eventi
        bottoneNuovo.setOnAction(e -> gestisciInserimento());
        bottoneModifica.setOnAction(e -> gestisciModifica());
        bottoneCancella.setOnAction(e -> gestisciCancellazione());
        bottoneCerca.setOnAction(e -> gestisciRicerca());
        campoCognome.setOnAction(e -> gestisciRicerca());
        campoEmail.setOnAction(e -> gestisciRicerca());

        aggiorna();

    }

    /**
     * @brief Restituisce il contenuto grafico dell'area.
     *
     * @return il nodo radice dell'area, che FinestraPrincipale inserisce nella
     *         scheda "Docenti".
     *
     * @pre nessuna.
     * @post Il risultato != null; chiamate successive restituiscono lo stesso nodo.
     */
    public Parent getNodo(){

        return nodoRadice;

    }

    /**
     * @brief Ricarica l'elenco dei docenti dal service e aggiorna tabella,
     *        conteggio e messaggio di elenco vuoto.
     *
     * È chiamato dopo ogni operazione (inserimento, modifica, cancellazione).
     *
     * @pre Il metodo è chiamato dal thread dell'interfaccia JavaFX.
     * @post La tabella contiene i docenti restituiti dal service, nello stesso
     *       ordine, e il conteggio è aggiornato.
     * @post Se l'elenco è vuoto è visibile il messaggio "Nessun docente
     *       trovato".
     * @post L'archivio non viene modificato.
     */
    public void aggiorna(){

        List<Docente> docenti = service.cercaDocenti(campoCognome.getText(), campoEmail.getText());
        tabella.getItems().setAll(docenti);
        etichettaConteggio.setText("Docenti: " + docenti.size());
        
    }

    /**
     * @brief Gestisce il pulsante "Nuovo": apre il form vuoto e, se il docente
     *        viene inserito, aggiorna l'elenco.
     *
     * @pre La vista è mostrata in una finestra.
     * @post Se l'utente annulla, l'archivio e la tabella non cambiano.
     */
    private void gestisciInserimento(){

        Docente nuovo = form.mostraInserimento(finestraProprietaria());
        if (nuovo != null) {
            aggiorna();
            Messaggi.mostraSuccesso("Nuovo docente", Messaggi.SUCC_SALVATAGGIO);
        }

    }
    
    /**
     * @brief Gestisce il pulsante "Modifica": apre il form con i dati del
     *        docente selezionato e, se viene modificato, aggiorna l'elenco.
     *
     * @pre La vista è mostrata in una finestra.
     * @post Se nessun docente è selezionato viene mostrato un errore; se
     *       l'utente annulla, l'archivio e la tabella non cambiano.
     */
    private void gestisciModifica(){

        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Messaggi.mostraErrore("Modifica docente", "Seleziona un docente dalla tabella.");
            return;
        }

        Docente modificato = form.mostraModifica(finestraProprietaria(), selezionato);
        if (modificato != null) {
            aggiorna();
            Messaggi.mostraSuccesso("Modifica docente", Messaggi.SUCC_SALVATAGGIO);
        }

    }

    /**
     * @brief Gestisce il pulsante "Cancella":
     *        prima verifica le prenotazioni collegate, poi chiede la conferma,
     *        infine cancella.
     *
     * Se il docente ha prenotazioni collegate mostra il loro numero e non apre
     * la conferma. Tutte le eccezioni sono gestite qui, così
     * l'utente non vede mai errori tecnici.
     *
     * @pre La vista è mostrata in una finestra.
     * @post Se l'utente annulla o il docente ha prenotazioni, l'archivio
     *       non cambia.
     */
    private void gestisciCancellazione(){

        Docente selezionato = tabella.getSelectionModel().getSelectedItem();
        if (selezionato == null) {
            Messaggi.mostraErrore("Cancella docente", "Seleziona un docente dalla tabella.");
            return;
        }

        String email = selezionato.getEmail();

        try {

            int numero = service.contaPrenotazioniCollegate(email);
            if (numero > 0) {
                Messaggi.mostraErrore("Cancella docente", testoPrenotazioniCollegate(numero));
                return;
            }

            String riepilogo = "Vuoi cancellare il docente " + selezionato.getCognome() + " "
                    + selezionato.getNome() + " (" + email + ")?";
            if (!conferma.mostra("Cancella docente", riepilogo)) {
                return;
            }

            service.cancellaDocente(email);
            aggiorna();
            Messaggi.mostraSuccesso("Cancella docente", Messaggi.SUCC_SALVATAGGIO);

        } catch (ElementoNonTrovatoException e) {

            Messaggi.mostraErrore("Cancella docente", Messaggi.testoErrore(e));
            aggiorna();

        } catch (VincoloIntegritaException e) {

            Messaggi.mostraErrore("Cancella docente", testoPrenotazioniCollegate(e.getNumeroPrenotazioni()));

        } catch (PersistenzaException e) {

            aggiorna();
            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));

        }

    }

    /**
     * @brief Gestisce il pulsante "Cerca": applica i criteri di ricerca.
     *
     * @pre nessuna.
     * @post La tabella mostra i docenti che soddisfano i criteri compilati,
     *       o tutti se i criteri sono vuoti; l'archivio non cambia.
     */
    private void gestisciRicerca(){

        aggiorna();

    }

    /**
     * @brief Restituisce la finestra che contiene la vista, usata come
     *        proprietaria del form.
     *
     * @return la finestra principale.
     *
     * @pre La vista è mostrata in una finestra.
     * @post Lo stato della vista non cambia.
     */
    private Stage finestraProprietaria(){

        return (Stage) tabella.getScene().getWindow();

    }

    /**
     * @brief Costruisce il messaggio di errore per un docente con
     *        prenotazioni collegate.
     *
     * @param numero numero di prenotazioni collegate.
     * @return il testo del messaggio.
     *
     * @pre numero > 0
     * @post Lo stato della vista non cambia.
     */
    private String testoPrenotazioniCollegate(int numero){

        return "Impossibile cancellare il docente: ha " + numero
                + " prenotazioni collegate. Cancellale prima dall'area Prenotazioni.";

    }
    
}
