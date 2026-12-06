package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.service.DocenteService;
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

        throw new UnsupportedOperationException("Da implementare");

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

        throw new UnsupportedOperationException("Da implementare");

    }

}
