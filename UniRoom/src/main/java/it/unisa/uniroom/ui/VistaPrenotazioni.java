package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.service.AulaService;
import it.unisa.uniroom.service.DocenteService;
import it.unisa.uniroom.service.PrenotazioneService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


/**
 * @brief Area "Prenotazioni" della schermata principale per consultazione, filtraggio e cancellazione.
 *
 * Mostra le prenotazioni in una tabella ordinata per data, ora di inizio e codice aula,
 * risolvendo i nomi di aule e docenti tramite {@link AulaService} e {@link DocenteService},
 * e consente l'avvio di nuove prenotazioni tramite {@link PrenotazioneForm}.
 * @invariant prenotazioneService != null && aulaService != null && docenteService != null && form != null
 * @invariant La vista non accede mai direttamente all'archivio, ma passa sempre per i service.
 *
 * @see PrenotazioneService
 * @see PrenotazioneForm
 * @see ConfermaDialog
 * @see Messaggi
 *
 * @author Giovanni Carillo
 */
public class VistaPrenotazioni {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    private final PrenotazioneService prenotazioneService;
    private final AulaService aulaService;
    private final DocenteService docenteService;
    private final PrenotazioneForm form;

    private TableView<Prenotazione> tabella;
    private TableColumn<Prenotazione, String> colonnaData;
    private TableColumn<Prenotazione, String> colonnaInizio;
    private TableColumn<Prenotazione, String> colonnaFine;
    private TableColumn<Prenotazione, String> colonnaAula;
    private TableColumn<Prenotazione, String> colonnaDocente;
    private TableColumn<Prenotazione, String> colonnaTipo;
    private TableColumn<Prenotazione, String> colonnaDenominazione;
    private TableColumn<Prenotazione, String> colonnaFineSerie;

    private ComboBox<Aula> filtroAula;
    private ComboBox<Docente> filtroDocente;

    private Label etichettaConteggio;
    private Label messaggioVuoto;

    private Button bottoneNuova;
    private Button bottoneCancella;
    private Button bottoneCancellaSerie;
    private Button bottoneFiltra;
    private Button bottoneRimuoviFiltri;

    /** @brief Contenitore grafico principale dell'area, restituito da getNodo(). */
    private Parent nodoRadice;

    /** @brief Finestra di conferma usata prima di ogni cancellazione. */
    private ConfermaDialog conferma;

    /**
     * @brief Costruisce la vista delle prenotazioni collegandola ai servizi e al modulo di inserimento.
     *
     * @param prenotazioneService servizio per la consultazione e la cancellazione delle prenotazioni.
     * @param aulaService servizio usato per risolvere il nome dell'aula e popolare il filtro aule.
     * @param docenteService servizio usato per risolvere il nominativo del docente e popolare il filtro docenti.
     * @param form modulo di inserimento condiviso per creare nuove prenotazioni.
     * @pre {@code prenotazioneService != null && aulaService != null && docenteService != null && form != null}.
     * @post È creata un'istanza di {@code VistaPrenotazioni}.
     */
    public VistaPrenotazioni(PrenotazioneService prenotazioneService,
            AulaService aulaService, DocenteService docenteService,
            PrenotazioneForm form) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.form = form;
        this.conferma = new ConfermaDialog();

        // Riga dei filtri
        filtroAula = new ComboBox<>();
        filtroDocente = new ComboBox<>();
        configuraFiltri();

        bottoneFiltra = new Button("Filtra");
        bottoneRimuoviFiltri = new Button("Rimuovi filtri");
        HBox rigaFiltri = new HBox(10, new Label("Aula"), filtroAula,
                new Label("Docente"), filtroDocente, bottoneFiltra, bottoneRimuoviFiltri);
        rigaFiltri.setAlignment(Pos.CENTER_LEFT);

        // Conteggio
        etichettaConteggio = new Label();

        // Tabella
        tabella = new TableView<>();
        configuraColonne();

        messaggioVuoto = new Label(Messaggi.INFO_NESSUNA_PRENOTAZIONE);
        tabella.setPlaceholder(messaggioVuoto);

        // Pulsanti
        bottoneNuova = new Button("Nuova prenotazione");
        bottoneCancella = new Button("Cancella prenotazione");
        bottoneCancellaSerie = new Button("Cancella occorrenze future della serie");
        bottoneCancella.setDisable(true);
        bottoneCancellaSerie.setDisable(true);

        tabella.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, selezionata) -> {
            bottoneCancella.setDisable(selezionata == null);
            bottoneCancellaSerie.setDisable(selezionata == null || !selezionata.faParteDiSerie());
        });

        HBox rigaPulsanti = new HBox(10, bottoneNuova, bottoneCancella, bottoneCancellaSerie);

        // Contenitore principale
        VBox contenitore = new VBox(10, rigaFiltri, etichettaConteggio, tabella, rigaPulsanti);
        contenitore.setPadding(new Insets(15));
        VBox.setVgrow(tabella, Priority.ALWAYS);
        nodoRadice = contenitore;

        // Eventi
        bottoneNuova.setOnAction(e -> gestisciInserimento());
        bottoneFiltra.setOnAction(e -> applicaFiltri());
        bottoneRimuoviFiltri.setOnAction(e -> rimuoviFiltri());
        bottoneCancella.setOnAction(e -> cancellaPrenotazioneSelezionata());
        bottoneCancellaSerie.setOnAction(e -> cancellaSerieFutura());

        aggiorna();
    }

    /**
     * @brief Restituisce il nodo grafico radice dell'area prenotazioni da inserire nella schermata principale.
     *
     * @return nodo {@link Parent} contenente l'interfaccia dell'area prenotazioni.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'archivio non cambia.
     */
    public Parent getNodo() {
        return nodoRadice;
    }

    /**
     * @brief Ricarica l'elenco delle prenotazioni dal servizio applicando i filtri correnti e aggiorna la tabella.
     *
     * @pre Nessuna precondizione.
     * @post La tabella e il conteggio delle prenotazioni visualizzate riflettono i dati aggiornati.
     */
    public void aggiorna() {
        Aula aulaScelta = filtroAula.getValue();
        Docente docenteScelto = filtroDocente.getValue();

        filtroAula.getItems().clear();
        filtroAula.getItems().add(null);
        filtroAula.getItems().addAll(aulaService.elencaAule());
        if (aulaScelta != null && filtroAula.getItems().contains(aulaScelta)) {
            filtroAula.setValue(aulaScelta);
        } else {
            filtroAula.setValue(null);
        }

        filtroDocente.getItems().clear();
        filtroDocente.getItems().add(null);
        filtroDocente.getItems().addAll(docenteService.elencaDocenti());
        if (docenteScelto != null && filtroDocente.getItems().contains(docenteScelto)) {
            filtroDocente.setValue(docenteScelto);
        } else {
            filtroDocente.setValue(null);
        }

        applicaFiltri();
    }


    
    /**
     * @brief Applica i filtri selezionati per aula e/o docente aggiornando la tabella dei risultati.
     *
     * @pre Nessuna precondizione.
     * @post La tabella mostra le sole prenotazioni che soddisfano i filtri selezionati.
     */
    private void applicaFiltri() {
        Aula aula = filtroAula.getValue();
        Docente docente = filtroDocente.getValue();

        String codiceAula = (aula != null) ? aula.getCodice() : null;
        String emailDocente = (docente != null) ? docente.getEmail() : null;

        List<Prenotazione> prenotazioni = prenotazioneService.elencaPrenotazioni(codiceAula, emailDocente);
        tabella.getItems().setAll(prenotazioni);
        etichettaConteggio.setText("Prenotazioni: " + prenotazioni.size());
    }
    
    

    /**
     * @brief Azzera i filtri per aula e docente e ripristina la visualizzazione dell'elenco completo.
     *
     * @pre Nessuna precondizione.
     * @post I filtri tornano ai valori predefiniti e la tabella mostra tutte le prenotazioni.
     */
    private void rimuoviFiltri() {
        filtroAula.setValue(null);
        filtroDocente.setValue(null);
        applicaFiltri();
    }

    /**
     * @brief Avvia la cancellazione della prenotazione selezionata previa conferma dell'utente.
     *
     * @pre Una prenotazione è selezionata nella tabella.
     * @post Se confermata dall'utente, la prenotazione viene eliminata e la vista viene aggiornata.
     */
    private void cancellaPrenotazioneSelezionata() {
        Prenotazione selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            Messaggi.mostraErrore("Cancella prenotazione", "Seleziona una prenotazione dalla tabella.");
            return;
        }

        String riepilogo = "Vuoi cancellare la prenotazione del "
                + selezionata.getData().format(FORMATO_DATA) + " ("
                + selezionata.getOraInizio().format(FORMATO_ORA) + " - "
                + selezionata.getOraFine().format(FORMATO_ORA) + ") in aula "
                + testoAula(selezionata.getCodiceAula()) + " per \""
                + selezionata.getDenominazione() + "\"?";

        if (selezionata.faParteDiSerie()) {
            riepilogo = riepilogo + "\nLe altre occorrenze della serie resteranno invariate.";
        }

        if (!conferma.mostra("Cancella prenotazione", riepilogo)) {
            return;
        }

        try {
            prenotazioneService.cancellaPrenotazione(selezionata.getId());
            aggiorna();
            Messaggi.mostraSuccesso("Cancella prenotazione", Messaggi.SUCC_SALVATAGGIO);
        } catch (ElementoNonTrovatoException e) {
            Messaggi.mostraErrore("Cancella prenotazione", Messaggi.testoErrore(e));
            aggiorna();
        } catch (PersistenzaException e) {
            aggiorna();
            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));
        }
    }

    /**
     * @brief Avvia la cancellazione delle occorrenze future della serie selezionata previa conferma dell'utente.
     *
     * @pre La prenotazione selezionata appartiene a una serie ricorrente.
     * @post Se esistono occorrenze future e l'utente conferma, vengono rimosse e la vista viene aggiornata.
     */
    private void cancellaSerieFutura() {
        Prenotazione selezionata = tabella.getSelectionModel().getSelectedItem();
        if (selezionata == null || !selezionata.faParteDiSerie()) {
            return;
        }

        LocalDateTime adesso = LocalDateTime.now();
        try {
            List<Prenotazione> future = prenotazioneService.occorrenzeFuture(selezionata.getId(), adesso);
            if (future.isEmpty()) {
                Messaggi.mostraErrore("Cancella occorrenze future",
                        "La serie selezionata non ha occorrenze future da cancellare.");
                return;
            }

            String primaData = future.get(0).getData().format(FORMATO_DATA);
            String ultimaData = future.get(future.size() - 1).getData().format(FORMATO_DATA);

            String riepilogo = "Vuoi cancellare " + future.size()
                    + " occorrenze future della serie \"" + selezionata.getDenominazione()
                    + "\" (dal " + primaData + " al " + ultimaData + ")?"
                    + "\nLe occorrenze passate resteranno nell'archivio.";

            if (!conferma.mostra("Cancella occorrenze future", riepilogo)) {
                return;
            }

            prenotazioneService.cancellaOccorrenzeFuture(selezionata.getId(), adesso);
            aggiorna();
            Messaggi.mostraSuccesso("Cancella occorrenze future", Messaggi.SUCC_SALVATAGGIO);

        } catch (ElementoNonTrovatoException e) {
            Messaggi.mostraErrore("Cancella occorrenze future", Messaggi.testoErrore(e));
            aggiorna();
        } catch (PersistenzaException e) {
            aggiorna();
            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));
        }
    }



    /**
     * @brief Gestisce il pulsante "Nuova prenotazione": apre il form modale e aggiorna l'elenco.
     *
     * Separa la gestione dell'evento di inserimento dal costruttore, analogamente a quanto
     * fatto nelle altre viste dell'applicazione, delegando a {@link PrenotazioneForm} la raccolta
     * e validazione dei dati e aggiornando la tabella solo se almeno una prenotazione è stata creata.
     *
     * @pre La vista è mostrata in una finestra.
     * @post Se l'utente annulla, l'archivio e la tabella restano invariati.
     */
    private void gestisciInserimento() {
        List<Prenotazione> nuove = form.mostraInserimento(finestraProprietaria());
        if (nuove != null && !nuove.isEmpty()) {
            aggiorna();
            Messaggi.mostraSuccesso("Nuova prenotazione", Messaggi.SUCC_SALVATAGGIO);
        }
    }

    
    
    
     /**
     * @brief Configura le otto colonne della tabella delle prenotazioni (RF-PRE-12).
     *
     * Questo metodo di supporto è stato separato dal costruttore per mantenerne bassa
     * la complessità e la lunghezza: a differenza delle altre viste con poche colonne,
     * la tabella delle prenotazioni richiede otto colonne (data, ora inizio, ora fine,
     * aula, docente, tipo, denominazione e data di termine mostrata solo per le serie, AS-11).
     *
     * @pre tabella != null
     * @post La tabella contiene le otto colonne configurate con i rispettivi estrattori di valore.
     */
    private void configuraColonne() {
        colonnaData = new TableColumn<>("Data");
        colonnaData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getData().format(FORMATO_DATA)));

        colonnaInizio = new TableColumn<>("Inizio");
        colonnaInizio.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getOraInizio().format(FORMATO_ORA)));

        colonnaFine = new TableColumn<>("Fine");
        colonnaFine.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getOraFine().format(FORMATO_ORA)));

        colonnaAula = new TableColumn<>("Aula");
        colonnaAula.setCellValueFactory(c -> new SimpleStringProperty(
                testoAula(c.getValue().getCodiceAula())));

        colonnaDocente = new TableColumn<>("Docente");
        colonnaDocente.setCellValueFactory(c -> new SimpleStringProperty(
                testoDocente(c.getValue().getEmailDocente())));

        colonnaTipo = new TableColumn<>("Tipo");
        colonnaTipo.setCellValueFactory(c -> {
            String etichetta = Messaggi.etichetta(c.getValue().getTipoAttivita());
            if (etichetta == null || etichetta.isEmpty()) {
                etichetta = c.getValue().getTipoAttivita().name();
            }
            return new SimpleStringProperty(etichetta);
        });

        colonnaDenominazione = new TableColumn<>("Denominazione");
        colonnaDenominazione.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDenominazione()));

        colonnaFineSerie = new TableColumn<>("Termine serie");
        colonnaFineSerie.setCellValueFactory(c -> {
            Prenotazione p = c.getValue();
            if (p.faParteDiSerie() && p.getDataTermine() != null) {
                return new SimpleStringProperty(p.getDataTermine().format(FORMATO_DATA));
            }
            return new SimpleStringProperty("");
        });

        tabella.getColumns().add(colonnaData);
        tabella.getColumns().add(colonnaInizio);
        tabella.getColumns().add(colonnaFine);
        tabella.getColumns().add(colonnaAula);
        tabella.getColumns().add(colonnaDocente);
        tabella.getColumns().add(colonnaTipo);
        tabella.getColumns().add(colonnaDenominazione);
        tabella.getColumns().add(colonnaFineSerie);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    /**
     * @brief Configura la visualizzazione dei menu a tendina per i filtri Aula e Docente (RF-PRE-11).
     *
     * A differenza delle ricerche basate su semplici campi di testo, qui i filtri sono due
     * {@code ComboBox} che includono anche l'opzione {@code null} per rappresentare l'assenza
     * di filtro: questo metodo di supporto imposta le celle grafiche affinché mostrino
     * "Tutte le aule" e "Tutti i docenti" quando il valore è {@code null}, e formattino
     * in modo leggibile codice/nome dell'aula e cognome/nome del docente (necessario anche
     * perché {@link Docente} non ridefinisce {@code toString()}).
     *
     * @pre filtroAula != null && filtroDocente != null
     * @post I due menu a tendina mostrano etichette testuali leggibili sia per {@code null} sia per gli elementi.
     */
    private void configuraFiltri() {
        filtroAula.setPromptText("Tutte le aule");
        filtroAula.setButtonCell(new ListCell<Aula>() {
            @Override
            protected void updateItem(Aula item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "Tutte le aule" : item.getCodice() + " - " + item.getNome());
            }
        });
        filtroAula.setCellFactory(lv -> new ListCell<Aula>() {
            @Override
            protected void updateItem(Aula item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText("");
                } else {
                    setText((item == null) ? "Tutte le aule" : item.getCodice() + " - " + item.getNome());
                }
            }
        });

        filtroDocente.setPromptText("Tutti i docenti");
        filtroDocente.setButtonCell(new ListCell<Docente>() {
            @Override
            protected void updateItem(Docente item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "Tutti i docenti" : item.getCognome() + " " + item.getNome());
            }
        });
        filtroDocente.setCellFactory(lv -> new ListCell<Docente>() {
            @Override
            protected void updateItem(Docente item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText("");
                } else {
                    setText((item == null) ? "Tutti i docenti" : item.getCognome() + " " + item.getNome());
                }
            }
        });
    }

    /**
     * @brief Risolve e formatta codice e nome dell'aula a partire dal solo codice (RF-PRE-12).
     *
     * Per ridurre l'accoppiamento, {@link Prenotazione} memorizza solo la chiave {@code codiceAula}
     * e non il riferimento all'oggetto {@link Aula}; questo metodo interroga {@link AulaService}
     * per recuperare il nome aggiornato dell'aula da mostrare nelle righe della tabella e
     * nella finestra di conferma della cancellazione.
     *
     * @param codiceAula codice identificativo dell'aula salvato nella prenotazione.
     * @return stringa nel formato "codice - nome", oppure il solo codice se l'aula non è trovata.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'archivio non cambia.
     */
    private String testoAula(String codiceAula) {
        Aula a = aulaService.trovaAula(codiceAula);
        if (a == null) {
            return codiceAula;
        }
        return a.getCodice() + " - " + a.getNome();
    }

    /**
     * @brief Risolve e formatta cognome e nome del docente a partire dalla sola e-mail (RF-PRE-12).
     *
     * Poiché {@link Prenotazione} conserva solo l'e-mail istituzionale ({@code emailDocente})
     * e non l'oggetto {@link Docente}, questo metodo usa {@link DocenteService} per ottenere
     * cognome e nome aggiornati del docente da visualizzare nella tabella delle prenotazioni.
     *
     * @param emailDocente e-mail istituzionale del docente salvata nella prenotazione.
     * @return stringa nel formato "cognome nome", oppure l'e-mail se il docente non è trovato.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'archivio non cambia.
     */
    private String testoDocente(String emailDocente) {
        Docente d = docenteService.trovaDocente(emailDocente);
        if (d == null) {
            return emailDocente;
        }
        return d.getCognome() + " " + d.getNome();
    }

    /**
     * @brief Restituisce la finestra principale che contiene la vista, usata come proprietaria del form.
     *
     * Consente di aprire {@link PrenotazioneForm} come finestra modale bloccante rispetto
     * alla finestra principale dell'applicazione, senza dover salvare un riferimento fisso allo {@code Stage}.
     *
     * @return lo {@code Stage} della finestra principale, oppure {@code null} se la vista non è ancora in una scena.
     * @pre Nessuna precondizione.
     * @post Lo stato della vista non cambia.
     */
    private Stage finestraProprietaria() {
        if (tabella.getScene() == null) {
            return null;
        }
        return (Stage) tabella.getScene().getWindow();
    }


}
