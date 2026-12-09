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
 * delega la validazione e il salvataggio a {@link PrenotazioneService}, mostra gli errori
 * di validazione accanto al relativo campo e apre {@link ConflittiDialog} in caso di sovrapposizioni.
 */
public class PrenotazioneForm {

    private final PrenotazioneService prenotazioneService;
    private final AulaService aulaService;
    private final DocenteService docenteService;

    private ComboBox<Aula> sceltaAula;
    private ComboBox<Docente> sceltaDocente;
    private ComboBox<TipoAttivita> sceltaTipoAttivita;
    private TextField campoDenominazione;
    private DatePicker sceltaData;
    private DatePicker sceltaDataTermine;
    private ComboBox<LocalTime> sceltaInizio;
    private ComboBox<LocalTime> sceltaFine;
    private CheckBox casellaRicorrente;

    private Label erroreAula;
    private Label erroreDocente;
    private Label erroreTipoAttivita;
    private Label erroreDenominazione;
    private Label erroreData;
    private Label erroreInizio;
    private Label erroreFine;
    private Label erroreDataTermine;

    private Button bottoneSalva;
    private Button bottoneAnnulla;

    /** @brief Etichetta del campo data di termine, mostrata solo per le serie ricorrenti. */
    private Label etichettaDataTermine;

    /** @brief Finestra modale del form, creata a ogni apertura. */
    private Stage finestra;

    /** @brief Lista delle prenotazioni inserite; null se l'utente annulla. */
    private List<Prenotazione> risultato;

    /** @brief Finestra usata per mostrare eventuali conflitti di orario. */
    private ConflittiDialog conflitti;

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
     * @brief Apre la finestra modale con aula, data e fascia oraria già precompilate.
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

        sceltaAula.setValue(aula);
        sceltaData.setValue(data);
        sceltaInizio.setValue(inizio);
        sceltaFine.setValue(fine);

        finestra.showAndWait();

        return risultato;
    }

    /**
     * @brief Verifica che nell'archivio ci siano almeno un'aula e almeno un docente.
     *
     * @return {@code true} se è possibile aprire il form, {@code false} altrimenti.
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
     * @brief Crea la finestra modale del form con campi, etichette di errore e pulsanti.
     *
     * @param proprietario finestra principale rispetto alla quale il form è modale.
     */
    private void creaFinestra(Stage proprietario) {
        risultato = null;

        sceltaAula = new ComboBox<>();
        sceltaDocente = new ComboBox<>();
        configuraFormatoDocente();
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
        finestra.setOnCloseRequest(e -> risultato = null);
    }

    /**
     * @brief Imposta come mostrare cognome, nome ed e-mail di un docente nel menu a tendina.
     */
    private void configuraFormatoDocente() {
        sceltaDocente.setConverter(new StringConverter<Docente>() {
            @Override
            public String toString(Docente d) {
                if (d == null) {
                    return "";
                }
                return d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")";
            }

            @Override
            public Docente fromString(String s) {
                return null;
            }
        });
    }

    /**
     * @brief Carica gli elenchi aggiornati di aule, docenti, tipi di attività e orari nei menu a tendina.
     *
     * @pre I componenti del form sono stati inizializzati.
     * @post I selettori mostrano i dati correnti presenti nei rispettivi service.
     */
    private void popolaElenchi() {
        sceltaAula.getItems().setAll(aulaService.elencaAule());
        sceltaDocente.getItems().setAll(docenteService.elencaDocenti());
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
     * @brief Cancella tutti i messaggi di errore mostrati accanto ai campi.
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
     * @pre I campi del modulo sono stati inizializzati.
     * @post In caso di successo salva e chiude il dialogo; in caso di errore mantiene i campi e segnala il problema.
     */
    private void gestisciSalva() {
        pulisciErrori();

        Aula aula = sceltaAula.getValue();
        Docente docente = sceltaDocente.getValue();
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
