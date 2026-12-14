package it.unisa.uniroom.ui;

import java.util.Optional;
import javafx.scene.control.Alert;
import static javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;

/**
 * @brief Finestra modale che chiede all'utente di confermare una cancellazione.
 *
 * Blocca temporaneamente l'applicazione, mostra un riepilogo di cosa si sta
 * per cancellare e restituisce la scelta dell'utente. Non esegue nessuna
 * cancellazione e non dipende dai service: chiede solo il permesso di farla.
 * Se l'utente annulla, l'archivio non cambia.
 *
 * È usata da VistaAule, VistaDocenti e VistaPrenotazioni, ognuna con la
 * propria frase di riepilogo (per una serie: numero di occorrenze e date
 * della prima e dell'ultima).
 *
 * L'aspetto della finestra è impostato da un metodo privato
 * (configuraFinestra()), coerente con il resto dell'applicazione. I pulsanti
 * sono ButtonType ("Conferma" e "Annulla") e non Button, come previsto
 * da Alert di JavaFX.
 *
 *
 * @invariant finestra != null, è modale e offre solo i pulsanti "Conferma"
 *            e "Annulla".
 * @invariant La classe non modifica mai l'archivio.
 *
 * @see VistaAule
 * @see VistaDocenti
 * @see VistaPrenotazioni
 *
 * @author StefaniaFriello
 */
public class ConfermaDialog {

    /** @brief Finestra di dialogo JavaFX di tipo conferma. */
    private Alert finestra;
    
    /** @brief Pulsante di Conferma : autorizza la cancellazione. */
    private ButtonType bottoneConferma;
    
    /** @brief Pulsante di Annulla : anche Esc e la chiusura della finestra valgono come annullamento. */
    private ButtonType bottoneAnnulla;

    /**
     * @brief Crea la finestra di conferma, senza mostrarla.
     *
     * @pre Il toolkit JavaFX è avviato.
     * @post finestra != null, configurata ma non visibile; bottoneConferma != null && bottoneAnnulla != null.
     */
    public ConfermaDialog(){

        this.finestra = new Alert(Alert.AlertType.CONFIRMATION);
        this.bottoneConferma = new ButtonType("Conferma", ButtonData.OK_DONE);
        this.bottoneAnnulla = new ButtonType("Annulla", ButtonData.CANCEL_CLOSE);
        
        configuraFinestra();
        
    }
    
    
    /**
     * @brief Imposta l'aspetto e il comportamento della finestra, in modo
     *        coerente con il resto dell'applicazione.
     *
     * Sostituisce i pulsanti predefiniti dell'Alert con "Conferma" e "Annulla",
     * rende la finestra modale rispetto all'applicazione e toglie
     * l'intestazione predefinita.
     *
     * @pre finestra, bottoneConferma e bottoneAnnulla sono già stati creati.
     * @post La finestra offre solo i pulsanti "Conferma" e "Annulla", è
     *       modale e non è visibile.
     */
    private void configuraFinestra(){

        finestra.getButtonTypes().setAll(bottoneConferma, bottoneAnnulla);
        finestra.initModality(Modality.APPLICATION_MODAL);
        finestra.setHeaderText(null);
        finestra.getDialogPane().getStylesheets().add(getClass().getResource("/stile.css").toExternalForm());

    }

    /**
     * @brief Mostra la finestra in modo modale e attende la risposta dell'utente.
     *
     * @param titolo    titolo della finestra (per esempio "Cancella docente").
     * @param riepilogo testo che descrive cosa si sta per cancellare.
     * @return true se e solo se l'utente preme "Conferma";
     *         false con "Annulla", con il tasto Esc o chiudendo la finestra.
     *
     * @pre titolo != null && riepilogo != null
     * @pre Il metodo è chiamato dal thread dell'interfaccia JavaFX.
     * @post La finestra è chiusa quando il metodo termina.
     * @post L'archivio non viene modificato: la cancellazione vera e propria
     *       è eseguita dal chiamante tramite il service.
     */
    public boolean mostra(String titolo, String riepilogo){

        finestra.setTitle(titolo);
        finestra.setContentText(riepilogo);
        Optional<ButtonType> o = finestra.showAndWait();
        return o.isPresent() && o.get() == bottoneConferma;

    }

}
