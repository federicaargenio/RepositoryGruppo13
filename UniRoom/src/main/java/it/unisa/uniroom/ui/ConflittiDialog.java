package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Prenotazione;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @brief Finestra che mostra le prenotazioni in conflitto con una nuova
 *        prenotazione o serie.
 *
 * Mostra una tabella con data, orario, aula, docente e motivo del conflitto
 * (aula occupata, docente occupato o entrambi). Il motivo si ricava dalle due
 * liste: se la stessa prenotazione compare in tutte e due, il motivo è
 * "entrambi" e la riga compare una sola volta. Non modifica l'archivio.
 *
 * È aperta da PrenotazioneForm, che le passa solo le due liste della
 * SovrapposizioneException e non l'intera eccezione (accoppiamento per dati).
 *
 *
 * @invariant tabella != null
 * @invariant La classe non modifica mai l'archivio.
 *
 * @see PrenotazioneForm
 * @see it.unisa.uniroom.exception.SovrapposizioneException
 *
 * @author StefaniaFriello
 */
public class ConflittiDialog {

    /** @brief Formato delle date mostrate in tabella. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    /** @brief Formato degli orari mostrati in tabella. */
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    
    /** @brief Tabella delle prenotazioni in conflitto (una riga per prenotazione). */
    private TableView<Prenotazione> tabella;
    
    /** @brief Pulsante "Chiudi": chiude la finestra (si attiva anche con Invio ed Esc). */
    private Button bottoneChiudi;
        
    /** @brief Finestra modale che contiene la tabella. */
    private Stage finestra;
    
    /** @brief Identificativi delle prenotazioni in conflitto per l'aula. */
    private Set<String> idAula;
    
    /** @brief Identificativi delle prenotazioni in conflitto per il docente. */
    private Set<String> idDocente;
    
    

    /**
     * @brief Crea la finestra dei conflitti, senza mostrarla.
     *
     * @pre Il toolkit JavaFX è avviato.
     * @post tabella != null e vuota; la finestra non è visibile.
     */
    public ConflittiDialog(){
        
        idAula = new HashSet<>();
        idDocente = new HashSet<>();

        // Tabella con le cinque colonne
        tabella = new TableView<>();

        TableColumn<Prenotazione, String> colonnaData = new TableColumn<>("Data");
        colonnaData.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getData().format(FORMATO_DATA)));

        TableColumn<Prenotazione, String> colonnaOrario = new TableColumn<>("Orario");
        colonnaOrario.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getOraInizio().format(FORMATO_ORA) + " - "
                + c.getValue().getOraFine().format(FORMATO_ORA)));

        TableColumn<Prenotazione, String> colonnaAula = new TableColumn<>("Aula");
        colonnaAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodiceAula()));

        TableColumn<Prenotazione, String> colonnaDocente = new TableColumn<>("Docente");
        colonnaDocente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmailDocente()));

        TableColumn<Prenotazione, String> colonnaMotivo = new TableColumn<>("Motivo");
        colonnaMotivo.setCellValueFactory(c -> new SimpleStringProperty(motivo(c.getValue())));

        tabella.getColumns().add(colonnaData);
        tabella.getColumns().add(colonnaOrario);
        tabella.getColumns().add(colonnaAula);
        tabella.getColumns().add(colonnaDocente);
        tabella.getColumns().add(colonnaMotivo);
        tabella.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Pulsante di chiusura
        bottoneChiudi = new Button("Chiudi");
        bottoneChiudi.setDefaultButton(true);
        bottoneChiudi.setCancelButton(true);
        bottoneChiudi.setOnAction(e -> finestra.close());
        HBox rigaPulsanti = new HBox(bottoneChiudi);
        rigaPulsanti.setAlignment(Pos.CENTER_RIGHT);

        // Contenitore
        Label spiegazione = new Label(Messaggi.ERR_SOVRAPPOSIZIONE);
        spiegazione.setWrapText(true);
        VBox contenitore = new VBox(10, spiegazione, tabella, rigaPulsanti);
        contenitore.setPadding(new Insets(15));
        VBox.setVgrow(tabella, Priority.ALWAYS);

        finestra = new Stage();
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setTitle("Conflitti rilevati");
        finestra.setScene(new Scene(contenitore, 650, 350));
        finestra.getScene().getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());
        
    }
    
    /**
     * @brief Calcola il motivo del conflitto di una prenotazione, in base alla
     *        lista o alle liste in cui compare.
     *
     * @param p prenotazione della tabella.
     * @return "Aula e docente occupati", "Aula occupata" oppure "Docente occupato".
     *
     * @pre p != null ed è presente in almeno una delle due liste passate a mostra().
     * @post Lo stato della finestra non cambia.
     */
    private String motivo(Prenotazione p){

        boolean aula = idAula.contains(p.getId());
        boolean docente = idDocente.contains(p.getId());

        if (aula && docente) {
            return "Aula e docente occupati";
        } else if (aula) {
            return "Aula occupata";
        } else {
            return "Docente occupato";
        }

    }

    /**
     * @brief Mostra la finestra con le prenotazioni in conflitto e attende che
     *        l'utente la chiuda.
     *
     * @param conflittiAula    prenotazioni della stessa aula che si sovrappongono
     *                         alla fascia richiesta (lista vuota se l'aula è libera).
     * @param conflittiDocente prenotazioni dello stesso docente, in qualunque aula,
     *                         che si sovrappongono alla fascia richiesta.
     *
     * @pre conflittiAula != null && conflittiDocente != null
     * @pre Almeno una delle due liste non è vuota.
     * @pre Il metodo è chiamato dal thread dell'interfaccia JavaFX.
     * @post La tabella contiene una sola riga per ogni prenotazione presente
     *       in almeno una delle due liste.
     * @post La finestra è chiusa quando il metodo termina.
     * @post L'archivio non viene modificato.
     */
    public void mostra(List<Prenotazione> conflittiAula, List<Prenotazione> conflittiDocente){

        idAula.clear();
        idDocente.clear();
        for (Prenotazione p : conflittiAula) {
            idAula.add(p.getId());
        }
        for (Prenotazione p : conflittiDocente) {
            idDocente.add(p.getId());
        }

        // Una riga per prenotazione: prima quelle dell'aula, poi quelle del
        // docente che non sono già presenti (confronto per identificativo).
        List<Prenotazione> righe = new ArrayList<>(conflittiAula);
        for (Prenotazione p : conflittiDocente) {
            if (!idAula.contains(p.getId())) {
                righe.add(p);
            }
        }

        // Ordine per data e ora di inizio
        righe.sort(Comparator.comparing(Prenotazione::getData)
                .thenComparing(Prenotazione::getOraInizio));

        tabella.getItems().setAll(righe);
        finestra.showAndWait();
        
    }

}
