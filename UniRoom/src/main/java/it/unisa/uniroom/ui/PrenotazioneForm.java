package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.SovrapposizioneException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import it.unisa.uniroom.service.AulaService;
import it.unisa.uniroom.service.DocenteService;
import it.unisa.uniroom.service.PrenotazioneService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

/**
 * @brief Finestra di dialogo modale per l'inserimento di una prenotazione singola o ricorrente.
 *
 * Raccoglie i dati dall'utente (anche con precompilazione da {@link VistaDisponibilita}),
 * consente la selezione di aula e docente con ricerca per testo ({@code RF-UI-06}),
 * delega la validazione e il salvataggio a {@link PrenotazioneService}, mostra gli errori
 * di validazione accanto al relativo campo e apre {@link ConflittiDialog} in caso di sovrapposizioni.
 *
 * @invariant prenotazioneService != null && aulaService != null && docenteService != null
 * @invariant Il form non accede mai direttamente all'archivio, ma passa sempre per i service.
 *
 * @see PrenotazioneService
 * @see VistaPrenotazioni
 * @see VistaDisponibilita
 * @see ConflittiDialog
 *
 * @author Giovanni Carillo
 */
public class PrenotazioneForm {

    /** @brief Servizio per l'inserimento di prenotazioni singole e ricorrenti. */
    private final PrenotazioneService prenotazioneService;

    /** @brief Servizio per recuperare l'elenco delle aule registrate. */
    private final AulaService aulaService;

    /** @brief Servizio per recuperare l'elenco dei docenti registrati. */
    private final DocenteService docenteService;

    /** @brief Menu a tendina modificabile con ricerca per testo per la scelta dell'aula. */
    private ComboBox<Aula> sceltaAula;

    /** @brief Menu a tendina modificabile con ricerca per testo per la scelta del docente. */
    private ComboBox<Docente> sceltaDocente;

    /** @brief Menu a tendina per la scelta del tipo di attività. */
    private ComboBox<TipoAttivita> sceltaTipoAttivita;

    /** @brief Campo di testo per la denominazione dell'attività. */
    private TextField campoDenominazione;

    /** @brief Selettore della data della prenotazione. */
    private DatePicker sceltaData;

    /** @brief Selettore della data di termine della serie ricorrente. */
    private DatePicker sceltaDataTermine;

    /** @brief Menu a tendina per l'ora di inizio (a passi di 15 minuti). */
    private ComboBox<LocalTime> sceltaInizio;

    /** @brief Menu a tendina per l'ora di fine (a passi di 15 minuti). */
    private ComboBox<LocalTime> sceltaFine;

    /** @brief Casella di spunta per attivare la ricorrenza settimanale. */
    private CheckBox casellaRicorrente;

    /** @brief Messaggio d'errore mostrato accanto al campo aula. */
    private Label erroreAula;

    /** @brief Messaggio d'errore mostrato accanto al campo docente. */
    private Label erroreDocente;

    /** @brief Messaggio d'errore mostrato accanto al campo tipo di attività. */
    private Label erroreTipoAttivita;

    /** @brief Messaggio d'errore mostrato accanto al campo denominazione. */
    private Label erroreDenominazione;

    /** @brief Messaggio d'errore mostrato accanto al campo data. */
    private Label erroreData;

    /** @brief Messaggio d'errore mostrato accanto al campo ora di inizio. */
    private Label erroreInizio;

    /** @brief Messaggio d'errore mostrato accanto al campo ora di fine. */
    private Label erroreFine;

    /** @brief Messaggio d'errore mostrato accanto al campo data di termine. */
    private Label erroreDataTermine;

    /** @brief Pulsante "Salva": invia i dati al service (attivo anche con Invio). */
    private Button bottoneSalva;

    /** @brief Pulsante "Annulla": chiude il modulo senza salvare (attivo anche con Esc). */
    private Button bottoneAnnulla;

    /** @brief Etichetta del campo data di termine, mostrata solo per le serie ricorrenti. */
    private Label etichettaDataTermine;

    /** @brief Finestra modale del form, creata a ogni apertura. */
    private Stage finestra;

    /** @brief Lista delle prenotazioni inserite; null se l'utente annulla. */
    private List<Prenotazione> risultato;

    /** @brief Finestra usata per mostrare eventuali conflitti di orario. */
    private ConflittiDialog conflitti;

    /** @brief Elenco completo delle aule, conservato per filtrare e ripristinare il menu durante la ricerca testuale. */
    private List<Aula> tutteLeAule;

    /** @brief Elenco completo dei docenti, conservato per filtrare e ripristinare il menu durante la ricerca testuale. */
    private List<Docente> tuttiIDocenti;

    /** @brief Flag che evita cicli ricorsivi sul listener del testo mentre la lista del ComboBox viene aggiornata. */
    private boolean aggiornamentoFiltro;

    /**
     * @brief Costruisce il modulo di inserimento prenotazione collegandolo ai servizi necessari.
     *
     * @param prenotazioneService servizio per l'inserimento di prenotazioni singole e serie ricorrenti.
     * @param aulaService servizio usato per popolare l'elenco delle aule disponibili.
     * @param docenteService servizio usato per popolare l'elenco dei docenti disponibili.
     * @pre {@code prenotazioneService != null && aulaService != null && docenteService != null}.
     * @post È creata un'istanza di {@code PrenotazioneForm}.
     */
    public PrenotazioneForm(PrenotazioneService prenotazioneService,
            AulaService aulaService, DocenteService docenteService) {
        this.prenotazioneService = prenotazioneService;
        this.aulaService = aulaService;
        this.docenteService = docenteService;
        this.conflitti = new ConflittiDialog();
        this.tutteLeAule = new ArrayList<>();
        this.tuttiIDocenti = new ArrayList<>();
    }

    /**
     * @brief Apre la finestra modale vuota per inserire una nuova prenotazione o serie ricorrente.
     *
     * @param proprietario finestra padre rispetto a cui rendere modale il dialogo.
     * @return lista delle prenotazioni registrate (una se singola, tutte le occorrenze se serie),
     *         oppure {@code null} se l'utente annulla o mancano aule/docenti in archivio.
     * @pre Nessuna precondizione.
     * @post Se l'utente annulla, l'archivio rimane invariato.
     */
    public List<Prenotazione> mostraInserimento(Stage proprietario) {
        if (!controllaAuleEDocenti()) {
            return null;
        }

        creaFinestra(proprietario);
        finestra.showAndWait();

        return risultato;
    }

    /**
     * @brief Apre la finestra modale con aula, data e fascia oraria già precompilate ({@code RF-UI-08}).
     *
     * @param proprietario finestra padre rispetto a cui rendere modale il dialogo.
     * @param aula aula selezionata dalla ricerca di disponibilità.
     * @param data giorno selezionato dalla ricerca di disponibilità.
     * @param inizio ora di inizio selezionata.
     * @param fine ora di fine selezionata.
     * @return lista delle prenotazioni registrate, oppure {@code null} se l'utente annulla o mancano aule/docenti.
     * @pre Nessuna precondizione.
     * @post Se l'utente annulla, l'archivio rimane invariato.
     */
    public List<Prenotazione> mostraInserimento(Stage proprietario, Aula aula,
            LocalDate data, LocalTime inizio, LocalTime fine) {
        if (!controllaAuleEDocenti()) {
            return null;
        }

        creaFinestra(proprietario);

        aggiornamentoFiltro = true;
        try {
            sceltaAula.setValue(aula);
            if (aula != null) {
                sceltaAula.getEditor().setText(testoAula(aula));
            }
        } finally {
            aggiornamentoFiltro = false;
        }
        sceltaData.setValue(data);
        sceltaInizio.setValue(inizio);
        sceltaFine.setValue(fine);

        finestra.showAndWait();

        return risultato;
    }

    /**
     * @brief Verifica la precondizione di apertura del modulo: esistenza di almeno un'aula e un docente (UC-12 A1).
     *
     * Questo metodo di supporto centralizza il controllo comune a entrambi i metodi {@code mostraInserimento},
     * evitando di aprire una finestra con menu a tendina vuoti e mostrando subito un messaggio esplicativo.
     *
     * @return {@code true} se esistono almeno un'aula e almeno un docente, {@code false} altrimenti.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'archivio non cambia.
     */
    private boolean controllaAuleEDocenti() {
        if (aulaService.elencaAule().isEmpty()) {
            Messaggi.mostraErrore("Nuova prenotazione", "Non ci sono aule registrate. Inserisci prima un'aula.");
            return false;
        }
        if (docenteService.elencaDocenti().isEmpty()) {
            Messaggi.mostraErrore("Nuova prenotazione", "Non ci sono docenti registrati. Inserisci prima un docente.");
            return false;
        }
        return true;
    }

    /**
     * @brief Crea la finestra modale del form con campi vuoti, etichette di errore e pulsanti.
     *
     * Analogamente a {@code DocenteForm}, separa la costruzione grafica del {@code GridPane}
     * e dello {@code Stage} dai due metodi {@code mostraInserimento}, evitando duplicazione
     * di codice tra l'apertura vuota da {@link VistaPrenotazioni} e l'apertura precompilata
     * da {@link VistaDisponibilita} (RF-UI-08). Imposta anche i pulsanti predefiniti per
     * permettere conferma con Invio e annullamento con Esc (NFR-USA-05).
     *
     * @param proprietario finestra principale rispetto alla quale il form è modale.
     * @pre Nessuna precondizione.
     * @post finestra != null, modale e non ancora visibile; risultato == null.
     */
    private void creaFinestra(Stage proprietario) {
        risultato = null;
        aggiornamentoFiltro = false;

        sceltaAula = new ComboBox<>();
        sceltaDocente = new ComboBox<>();
        sceltaTipoAttivita = new ComboBox<>();
        campoDenominazione = new TextField();

        sceltaData = new DatePicker();
        sceltaData.setEditable(false);
        sceltaDataTermine = new DatePicker();
        sceltaDataTermine.setEditable(false);

        sceltaInizio = new ComboBox<>();
        sceltaFine = new ComboBox<>();

        casellaRicorrente = new CheckBox("Ricorrente settimanale (max 53 occorrenze)");
        casellaRicorrente.setOnAction(e -> gestisciRicorrente());

        erroreAula = new Label();
        erroreDocente = new Label();
        erroreTipoAttivita = new Label();
        erroreDenominazione = new Label();
        erroreData = new Label();
        erroreInizio = new Label();
        erroreFine = new Label();
        erroreDataTermine = new Label();

        erroreAula.setStyle("-fx-text-fill: red;");
        erroreDocente.setStyle("-fx-text-fill: red;");
        erroreTipoAttivita.setStyle("-fx-text-fill: red;");
        erroreDenominazione.setStyle("-fx-text-fill: red;");
        erroreData.setStyle("-fx-text-fill: red;");
        erroreInizio.setStyle("-fx-text-fill: red;");
        erroreFine.setStyle("-fx-text-fill: red;");
        erroreDataTermine.setStyle("-fx-text-fill: red;");

        bottoneSalva = new Button("Salva");
        bottoneAnnulla = new Button("Annulla");
        bottoneSalva.setDefaultButton(true);
        bottoneAnnulla.setCancelButton(true);
        bottoneSalva.setOnAction(e -> gestisciSalva());
        bottoneAnnulla.setOnAction(e -> gestisciAnnulla());

        etichettaDataTermine = new Label("Data di termine (*)");

        popolaElenchi();
        configuraRicercaAula();
        configuraRicercaDocente();
        gestisciRicorrente();

        GridPane griglia = new GridPane();
        griglia.setHgap(10);
        griglia.setVgap(8);
        griglia.setPadding(new Insets(15));

        griglia.add(new Label("Aula (*)"), 0, 0);
        griglia.add(sceltaAula, 1, 0);
        griglia.add(erroreAula, 2, 0);

        griglia.add(new Label("Docente (*)"), 0, 1);
        griglia.add(sceltaDocente, 1, 1);
        griglia.add(erroreDocente, 2, 1);

        griglia.add(new Label("Tipo di attività (*)"), 0, 2);
        griglia.add(sceltaTipoAttivita, 1, 2);
        griglia.add(erroreTipoAttivita, 2, 2);

        griglia.add(new Label("Denominazione (*)"), 0, 3);
        griglia.add(campoDenominazione, 1, 3);
        griglia.add(erroreDenominazione, 2, 3);

        griglia.add(new Label("Data (*)"), 0, 4);
        griglia.add(sceltaData, 1, 4);
        griglia.add(erroreData, 2, 4);

        griglia.add(new Label("Ora di inizio (*)"), 0, 5);
        griglia.add(sceltaInizio, 1, 5);
        griglia.add(erroreInizio, 2, 5);

        griglia.add(new Label("Ora di fine (*)"), 0, 6);
        griglia.add(sceltaFine, 1, 6);
        griglia.add(erroreFine, 2, 6);

        griglia.add(casellaRicorrente, 1, 7);

        griglia.add(etichettaDataTermine, 0, 8);
        griglia.add(sceltaDataTermine, 1, 8);
        griglia.add(erroreDataTermine, 2, 8);

        HBox pulsanti = new HBox(10, bottoneSalva, bottoneAnnulla);
        pulsanti.setAlignment(Pos.CENTER_RIGHT);
        griglia.add(pulsanti, 1, 9, 2, 1);

        finestra = new Stage();
        if (proprietario != null) {
            finestra.initOwner(proprietario);
            finestra.initModality(Modality.WINDOW_MODAL);
        } else {
            finestra.initModality(Modality.APPLICATION_MODAL);
        }
        finestra.setTitle("Nuova prenotazione");
        finestra.setScene(new Scene(griglia));
        finestra.getScene().getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());
        finestra.setOnCloseRequest(e -> risultato = null);
    }

    /**
     * @brief Abilita la ricerca per testo sul selettore dell'aula ({@code RF-UI-06}).
     *
     * Rende modificabile il {@code ComboBox<Aula>}, imposta uno {@code StringConverter}
     * per convertire tra l'oggetto {@link Aula} e la stringa {@code "codice - nome"}
     * (accettando anche il solo codice) e collega un listener al testo dell'editor
     * per filtrare dinamicamente l'elenco delle aule mentre l'utente digita.
     *
     * @pre {@code sceltaAula != null && tutteLeAule != null}.
     * @post Il selettore dell'aula permette sia la scelta da elenco sia il filtraggio per testo.
     */
    private void configuraRicercaAula() {
        sceltaAula.setEditable(true);
        sceltaAula.getEditor().setPromptText("Cerca per codice o nome...");
        sceltaAula.setConverter(new StringConverter<Aula>() {
            @Override
            public String toString(Aula a) {
                return testoAula(a);
            }

            @Override
            public Aula fromString(String testo) {
                if (testo == null || testo.trim().isEmpty()) {
                    return null;
                }
                String cercato = testo.trim();
                for (Aula a : tutteLeAule) {
                    if (testoAula(a).equalsIgnoreCase(cercato)
                            || a.getCodice().equalsIgnoreCase(cercato)) {
                        return a;
                    }
                }
                return null;
            }
        });

        sceltaAula.getEditor().textProperty().addListener((obs, vecchio, nuovo) -> {
            if (aggiornamentoFiltro) {
                return;
            }
            Aula selezionata = sceltaAula.getValue();
            if (selezionata != null && testoAula(selezionata).equals(nuovo)) {
                return;
            }
            Platform.runLater(() -> filtraAule(nuovo));
        });
    }

    /**
     * @brief Filtra le voci del menu a tendina delle aule in base al testo digitato ({@code RF-UI-06}).
     *
     * Confronta senza distinzione tra maiuscole e minuscole il testo scritto dall'utente
     * con codice e nome di ciascuna aula in {@code tutteLeAule}, preservando il testo
     * nell'editor e la posizione del cursore durante l'aggiornamento della tendina.
     *
     * @param testo testo attualmente presente nell'editor di {@code sceltaAula}.
     * @pre {@code sceltaAula != null && tutteLeAule != null}.
     * @post {@code sceltaAula.getItems()} contiene tutte e sole le aule compatibili con il testo cercato.
     */
    private void filtraAule(String testo) {
        if (aggiornamentoFiltro) {
            return;
        }
        String digitato = (testo == null) ? "" : testo;
        Aula selezionata = sceltaAula.getValue();
        if (selezionata != null && testoAula(selezionata).equals(digitato)) {
            return;
        }

        String criterio = digitato.trim().toLowerCase();
        List<Aula> filtrate = new ArrayList<>();
        for (Aula a : tutteLeAule) {
            if (criterio.isEmpty() || testoAula(a).toLowerCase().contains(criterio)) {
                filtrate.add(a);
            }
        }

        aggiornamentoFiltro = true;
        try {
            sceltaAula.getSelectionModel().clearSelection();
            sceltaAula.getItems().setAll(filtrate);
            sceltaAula.getEditor().setText(digitato);
            sceltaAula.getEditor().positionCaret(digitato.length());
            if (!filtrate.isEmpty() && sceltaAula.getEditor().isFocused()) {
                sceltaAula.show();
            } else {
                sceltaAula.hide();
            }
        } finally {
            aggiornamentoFiltro = false;
        }
    }

    /**
     * @brief Abilita la ricerca per testo sul selettore del docente ({@code RF-UI-06}).
     *
     * Rende modificabile il {@code ComboBox<Docente>}, associa uno {@code StringConverter}
     * che formatta ogni docente come {@code "cognome nome (email)"} (necessario anche perché
     * {@link Docente} non ridefinisce {@code toString()}) e collega un listener all'editor
     * per filtrare l'elenco per cognome, nome o e-mail mentre l'utente digita.
     *
     * @pre {@code sceltaDocente != null && tuttiIDocenti != null}.
     * @post Il selettore del docente permette sia la scelta da elenco sia il filtraggio per testo.
     */
    private void configuraRicercaDocente() {
        sceltaDocente.setEditable(true);
        sceltaDocente.getEditor().setPromptText("Cerca per cognome, nome o e-mail...");
        sceltaDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente d) {
                return testoDocente(d);
            }

            @Override
            public Docente fromString(String testo) {
                if (testo == null || testo.trim().isEmpty()) {
                    return null;
                }
                String cercato = testo.trim();
                for (Docente d : tuttiIDocenti) {
                    if (testoDocente(d).equalsIgnoreCase(cercato)
                            || d.getEmail().equalsIgnoreCase(cercato)) {
                        return d;
                    }
                }
                return null;
            }
        });

        sceltaDocente.getEditor().textProperty().addListener((obs, vecchio, nuovo) -> {
            if (aggiornamentoFiltro) {
                return;
            }
            Docente selezionato = sceltaDocente.getValue();
            if (selezionato != null && testoDocente(selezionato).equals(nuovo)) {
                return;
            }
            Platform.runLater(() -> filtraDocenti(nuovo));
        });
    }

    /**
     * @brief Filtra le voci del menu a tendina dei docenti in base al testo digitato ({@code RF-UI-06}).
     *
     * Confronta senza distinzione tra maiuscole e minuscole il testo scritto dall'utente
     * con cognome, nome ed e-mail di ciascun docente in {@code tuttiIDocenti}, mantenendo
     * intatti il testo dell'editor e il cursore durante l'aggiornamento delle voci.
     *
     * @param testo testo attualmente presente nell'editor di {@code sceltaDocente}.
     * @pre {@code sceltaDocente != null && tuttiIDocenti != null}.
     * @post {@code sceltaDocente.getItems()} contiene tutti e soli i docenti compatibili con il testo cercato.
     */
    private void filtraDocenti(String testo) {
        if (aggiornamentoFiltro) {
            return;
        }
        String digitato = (testo == null) ? "" : testo;
        Docente selezionato = sceltaDocente.getValue();
        if (selezionato != null && testoDocente(selezionato).equals(digitato)) {
            return;
        }

        String criterio = digitato.trim().toLowerCase();
        List<Docente> filtrati = new ArrayList<>();
        for (Docente d : tuttiIDocenti) {
            if (criterio.isEmpty() || testoDocente(d).toLowerCase().contains(criterio)) {
                filtrati.add(d);
            }
        }

        aggiornamentoFiltro = true;
        try {
            sceltaDocente.getSelectionModel().clearSelection();
            sceltaDocente.getItems().setAll(filtrati);
            sceltaDocente.getEditor().setText(digitato);
            sceltaDocente.getEditor().positionCaret(digitato.length());
            if (!filtrati.isEmpty() && sceltaDocente.getEditor().isFocused()) {
                sceltaDocente.show();
            } else {
                sceltaDocente.hide();
            }
        } finally {
            aggiornamentoFiltro = false;
        }
    }

    /**
     * @brief Restituisce la rappresentazione testuale di un'aula usata nel selettore e nella ricerca.
     *
     * @param a aula da formattare (può essere {@code null}).
     * @return stringa nel formato {@code "codice - nome"}, oppure stringa vuota se {@code a == null}.
     * @pre Nessuna precondizione.
     * @post Lo stato dell'aula non viene modificato.
     */
    private String testoAula(Aula a) {
        if (a == null) {
            return "";
        }
        return a.getCodice() + " - " + a.getNome();
    }

    /**
     * @brief Restituisce la rappresentazione testuale di un docente usata nel selettore e nella ricerca.
     *
     * @param d docente da formattare (può essere {@code null}).
     * @return stringa nel formato {@code "cognome nome (email)"}, oppure stringa vuota se {@code d == null}.
     * @pre Nessuna precondizione.
     * @post Lo stato del docente non viene modificato.
     */
    private String testoDocente(Docente d) {
        if (d == null) {
            return "";
        }
        return d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
    }

    /**
     * @brief Carica gli elenchi aggiornati di aule, docenti, tipi di attività e orari nei menu a tendina.
     *
     * Salva anche le copie complete in {@code tutteLeAule} e {@code tuttiIDocenti}, così
     * da poter ripristinare le voci quando l'utente modifica o cancella il testo cercato.
     *
     * @pre I componenti del form sono stati inizializzati.
     * @post I selettori mostrano i dati correnti presenti nei rispettivi service.
     */
    private void popolaElenchi() {
        tutteLeAule = new ArrayList<>(aulaService.elencaAule());
        tuttiIDocenti = new ArrayList<>(docenteService.elencaDocenti());

        sceltaAula.getItems().setAll(tutteLeAule);
        sceltaDocente.getItems().setAll(tuttiIDocenti);
        sceltaTipoAttivita.getItems().setAll(TipoAttivita.values());

        List<LocalTime> orariInizio = new ArrayList<>();
        LocalTime ora = LocalTime.of(0, 0);
        while (!ora.isAfter(LocalTime.of(23, 30))) {
            orariInizio.add(ora);
            if (ora.equals(LocalTime.of(23, 30))) {
                break;
            }
            ora = ora.plusMinutes(15);
        }
        sceltaInizio.getItems().setAll(orariInizio);

        List<LocalTime> orariFine = new ArrayList<>();
        ora = LocalTime.of(0, 15);
        while (!ora.isAfter(LocalTime.of(23, 45))) {
            orariFine.add(ora);
            if (ora.equals(LocalTime.of(23, 45))) {
                break;
            }
            ora = ora.plusMinutes(15);
        }
        sceltaFine.getItems().setAll(orariFine);
    }

    /**
     * @brief Mostra o nasconde il selettore della data di termine in base allo stato della casella ricorrente.
     *
     * @pre {@code casellaRicorrente != null && sceltaDataTermine != null}.
     * @post La visibilità del campo data di termine riflette lo stato di {@code casellaRicorrente}.
     */
    private void gestisciRicorrente() {
        boolean attiva = casellaRicorrente.isSelected();
        etichettaDataTermine.setVisible(attiva);
        sceltaDataTermine.setVisible(attiva);
        sceltaDataTermine.setDisable(!attiva);
        erroreDataTermine.setVisible(attiva);

        if (!attiva) {
            sceltaDataTermine.setValue(null);
            erroreDataTermine.setText("");
        }
    }

    /**
     * @brief Cancella tutti i messaggi di errore mostrati accanto ai campi senza toccare i valori inseriti.
     *
     * Viene richiamato all'inizio di {@link #gestisciSalva()} così da rimuovere eventuali errori
     * di un tentativo precedente mantenendo però intatti tutti i campi già compilati dall'utente (RF-UI-02).
     *
     * @pre Tutte le etichette di errore sono state inizializzate.
     * @post Tutte le etichette di errore contengono la stringa vuota; i valori dei campi restano invariati.
     */
    private void pulisciErrori() {
        erroreAula.setText("");
        erroreDocente.setText("");
        erroreTipoAttivita.setText("");
        erroreDenominazione.setText("");
        erroreData.setText("");
        erroreInizio.setText("");
        erroreFine.setText("");
        erroreDataTermine.setText("");
    }

    /**
     * @brief Raccoglie i valori inseriti, invoca {@link PrenotazioneService} e gestisce esiti o eccezioni.
     *
     * Per aula e docente risolve il testo presente nell'editor tramite il rispettivo
     * {@code StringConverter}, così da funzionare correttamente anche quando l'utente
     * conferma con Invio subito dopo aver digitato senza uscire dal campo.
     *
     * @pre I campi del modulo sono stati inizializzati.
     * @post In caso di successo salva e chiude il dialogo; in caso di errore mantiene i campi e segnala il problema.
     */
    private void gestisciSalva() {
        pulisciErrori();

        Aula aula = sceltaAula.getConverter().fromString(sceltaAula.getEditor().getText());
        Docente docente = sceltaDocente.getConverter().fromString(sceltaDocente.getEditor().getText());
        String codiceAula = (aula != null) ? aula.getCodice() : null;
        String emailDocente = (docente != null) ? docente.getEmail() : null;
        TipoAttivita tipo = sceltaTipoAttivita.getValue();
        String denominazione = campoDenominazione.getText();
        LocalDate data = sceltaData.getValue();
        LocalTime inizio = sceltaInizio.getValue();
        LocalTime fine = sceltaFine.getValue();
        LocalDateTime adesso = LocalDateTime.now();

        try {
            if (casellaRicorrente.isSelected()) {
                LocalDate dataTermine = sceltaDataTermine.getValue();
                risultato = prenotazioneService.inserisciSerie(
                        codiceAula, emailDocente, tipo, denominazione, data, inizio, fine, dataTermine, adesso);
            } else {
                Prenotazione nuova = prenotazioneService.inserisciPrenotazione(
                        codiceAula, emailDocente, tipo, denominazione, data, inizio, fine, adesso);
                List<Prenotazione> lista = new ArrayList<>();
                lista.add(nuova);
                risultato = lista;
            }
            finestra.close();

        } catch (ValidazioneException e) {
            mostraErroreCampo(e.getCampo(), e.getRegola());
        } catch (SovrapposizioneException e) {
            conflitti.mostra(e.getConflittiAula(), e.getConflittiDocente());
        } catch (ElementoNonTrovatoException e) {
            Messaggi.mostraErrore("Elemento non trovato", Messaggi.testoErrore(e));
            risultato = null;
            finestra.close();
        } catch (PersistenzaException e) {
            Messaggi.mostraErrore("Errore di salvataggio", Messaggi.testoErrore(e));
            finestra.close();
        }
    }

    /**
     * @brief Mostra il messaggio d'errore di validazione accanto al campo specificato.
     *
     * @param campo identificativo del campo che ha causato l'errore.
     * @param messaggio testo dell'errore da visualizzare all'utente.
     * @pre Nessuna precondizione.
     * @post L'etichetta corrispondente al campo visualizza il messaggio indicato.
     */
    private void mostraErroreCampo(String campo, String messaggio) {
        if ("aula".equals(campo)) {
            erroreAula.setText(messaggio);
            sceltaAula.requestFocus();
        } else if ("docente".equals(campo)) {
            erroreDocente.setText(messaggio);
            sceltaDocente.requestFocus();
        } else if ("tipoAttivita".equals(campo)) {
            erroreTipoAttivita.setText(messaggio);
            sceltaTipoAttivita.requestFocus();
        } else if ("denominazione".equals(campo)) {
            erroreDenominazione.setText(messaggio);
            campoDenominazione.requestFocus();
        } else if ("data".equals(campo)) {
            erroreData.setText(messaggio);
            sceltaData.requestFocus();
        } else if ("oraInizio".equals(campo)) {
            erroreInizio.setText(messaggio);
            sceltaInizio.requestFocus();
        } else if ("oraFine".equals(campo)) {
            erroreFine.setText(messaggio);
            sceltaFine.requestFocus();
        } else if ("dataTermine".equals(campo)) {
            erroreDataTermine.setText(messaggio);
            sceltaDataTermine.requestFocus();
        } else {
            Messaggi.mostraErrore("Dati non validi", messaggio);
        }
    }

    /**
     * @brief Chiude il modulo scartando i dati inseriti senza modificare l'archivio.
     *
     * @pre Nessuna precondizione.
     * @post La finestra viene chiusa e il risultato restituito è {@code null}.
     */
    private void gestisciAnnulla() {
        risultato = null;
        finestra.close();
    }

}
