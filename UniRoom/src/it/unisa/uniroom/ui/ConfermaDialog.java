package it.unisa.uniroom.ui;

import javafx.scene.control.Alert;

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

    /**
     * @brief Crea la finestra di conferma, senza mostrarla.
     *
     * @pre Il toolkit JavaFX è avviato.
     * @post finestra != null, configurata ma non visibile.
     */
    public ConfermaDialog(){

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

        throw new UnsupportedOperationException("Da implementare");

    }

}
