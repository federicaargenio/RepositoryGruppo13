package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Prenotazione;
import java.util.List;
import javafx.scene.control.TableView;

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

    /** @brief Tabella delle prenotazioni in conflitto (una riga per prenotazione). */
    private TableView<Prenotazione> tabella;

    /**
     * @brief Crea la finestra dei conflitti, senza mostrarla.
     *
     * @pre Il toolkit JavaFX è avviato.
     * @post tabella != null e vuota; la finestra non è visibile.
     */
    public ConflittiDialog(){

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

    }

}
