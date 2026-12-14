/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.SovrapposizioneException;
import it.unisa.uniroom.exception.UniRoomException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import it.unisa.uniroom.model.TipoAttivita;
import static it.unisa.uniroom.model.TipoAttivita.*;
import javafx.scene.control.Alert;

/**
 * @file Messaggi.java
 * @class Messaggi
 * @brief Classe di utilità per la gestione centralizzata dei messaggi e degli avvisi dell'interfaccia utente.
 * Raccoglie tutte le stringhe di notifica (informative, di successo e di errore) e fornisce 
 * metodi statici per la formattazione dei messaggi d'eccezione e la visualizzazione di alert grafici.
 * Essendo una classe di utilità, possiede un costruttore privato per impedirne l'istanziazione.
 * 
 * @see UniRoomException
 * @see TipoAttivita
 * 
 * @author Federica Argenio
 */
public class Messaggi {

    /** @brief Messaggio informativo standard quando non viene trovata alcuna aula. */
    public static final String INFO_NESSUNA_AULA = "Nessuna aula trovata";

    /** @brief Messaggio informativo standard quando non viene trovato alcun docente. */
    public static final String INFO_NESSUN_DOCENTE = "Nessun docente trovato";

    /** @brief Messaggio informativo standard quando non viene trovata alcuna prenotazione. */
    public static final String INFO_NESSUNA_PRENOTAZIONE = "Nessuna prenotazione trovata";

    /** @brief Messaggio informativo standard quando non ci sono aule disponibili per la ricerca. */
    public static final String INFO_NESSUNA_AULA_DISPONIBILE = "Nessuna aula disponibile";

    /** @brief Messaggio di errore per segnalare una sovrapposizione temporale di aule o docenti. */
    public static final String ERR_SOVRAPPOSIZIONE = "Aula o docente già occupati in questa fascia. Scegliere un'altra aula o un altro orario.";

    /** @brief Messaggio di successo per confermare il completamento di un'operazione e il salvataggio. */
    public static final String SUCC_SALVATAGGIO = "Operazione completata e archivio salvato.";
    
    /**
     * @brief Costruttore privato per prevenire l'istanziazione della classe di utilità.
     * 
     * @pre nessuna.
     * @post L'oggetto non viene istanziato (classe di soli metodi e campi statici).
     */
    private Messaggi(){
        
    }
    
    /**
     * @brief Estrae e restituisce il testo descrittivo dell'errore a partire da un'eccezione del sistema.
     * 
     * @param e l'oggetto {@link UniRoomException} catturato dal sistema.
     * @return una stringa contenente il messaggio di errore formattato.
     * 
     * @pre e != null.
     * @post Lo stato del sistema non cambia.
     */
    public static String testoErrore(UniRoomException e){
        if(e == null){
            return "Errore non specificato. Riprovare l'operazione.";
        }
        if(e instanceof ValidazioneException){
            ValidazioneException ve = (ValidazioneException) e;
            return "Valore non valido per il campo '" + ve.getCampo() +"' ("+ ve.getRegola() + "). Correggere il campo e riprovare.";
        }
        if(e instanceof ElementoDuplicatoException){
            ElementoDuplicatoException ede = (ElementoDuplicatoException) e;
            return "Esiste già un elemento con identificativo '" + ede.getChiave() +"'. Inserire un identificativo diverso.";
        }
        if(e instanceof ElementoNonTrovatoException){
            ElementoNonTrovatoException ente = (ElementoNonTrovatoException) e;
            return "Elemento con chiave '" + ente.getChiave() + "' non trovato. Verificare la selezione ed aggiornare l'elenco.";
        }
        if(e instanceof SovrapposizioneException){
            return ERR_SOVRAPPOSIZIONE;
        }
        if(e instanceof VincoloIntegritaException){
            VincoloIntegritaException vie = (VincoloIntegritaException) e;
            if(vie.getNumeroPrenotazioni()> 1){
                return "Impossibile eliminare l'elemento: ci sono " + vie.getNumeroPrenotazioni() + " prenotazioni collegate. Rimuovere prima le prenotazioni associate.";
            }
            else {
                return "Impossibile eliminare l'elemento: c'è " + vie.getNumeroPrenotazioni() + " prenotazione collegata. Rimuovere prima la prenotazione associata.";
            }
        }
        if(e instanceof PersistenzaException){
            PersistenzaException pe = (PersistenzaException) e;
            String percorso = (pe.getPercorsoFile() != null) ? pe.getPercorsoFile().toString() : "file dell'archivio";
            return "Errore durante l'accesso al file '" + percorso + "'. Verificare i permessi e lo spazio su disco.";
        }
        
        String dettaglio = (e.getMessage() != null && !e.getMessage().isEmpty()) ? e.getMessage() : "Errore durante l'operazione.";
        return dettaglio + " Riprovare l'operazione.";
    }
    
    /**
     * @brief Restituisce l'etichetta testuale corrispondente a uno specifico tipo di attività.
     * 
     * @param tipo l'oggetto {@link TipoAttivita} di interesse.
     * @return la stringa rappresentante l'etichetta descrittiva dell'attività.
     * 
     * @pre tipo != null.
     * @post Lo stato del sistema non cambia.
     */
    public static String etichetta (TipoAttivita tipo){
        if(tipo == null){
            return "";
        }
        switch (tipo){
            case LEZIONE:
                return "Lezione";
            case ESAME:
                return "Esame";
            case LAUREA:
                return "Seduta di laurea";
            case SEMINARIO:
                return "Seminario";
            case RIUNIONE:
                return "Riunione";
            case ALTRO:
                return "Altro";
            default:
                return tipo.name();
        }
    }
    
     /**
     * @brief Crea e visualizza un dialogo JavaFX del tipo specificato.
     *
     * @param tipo              il tipo di alert JavaFX da visualizzare.
     * @param titolo            il titolo della finestra di dialogo.
     * @param messaggioTestuale il testo contenuto nel corpo dell'avviso.
     *
     * @pre tipo != null.
     * @post Viene mostrato l'alert configurato e si attende la chiusura dell'utente.
     */
    private static void mostraAlert(Alert.AlertType tipo, String titolo, String messaggioTestuale) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggioTestuale);
        alert.getDialogPane().getStylesheets().add(Messaggi.class.getResource("/stile.css").toExternalForm());
        alert.showAndWait();
    }
    
    /**
     * @brief Mostra all'utente un messaggio di successo tramite un componente grafico di notifica.
     * 
     * @param titolo              il titolo della finestra o del riquadro di successo.
     * @param messaggioTestuale   il corpo del messaggio di successo da visualizzare.
     * 
     * @pre titolo != null && messaggioTestuale != null.
     * @post Viene mostrato un avviso di successo all'utente.
     */
    public static void mostraSuccesso (String titolo, String messaggioTestuale){
        mostraAlert(Alert.AlertType.INFORMATION, titolo, messaggioTestuale);
    }
    
    /**
     * @brief Mostra all'utente un messaggio di errore tramite un componente grafico di alert.
     * 
     * @param titolo             il titolo della finestra o del riquadro di errore.
     * @param messaggioTestuale il corpo del messaggio di errore da visualizzare.
     * 
     * @pre titoo != null && messaggioTestuale != null.
     * @post Viene mostrato un avviso di errore all'utente.
     */
    public static void mostraErrore (String titolo, String messaggioTestuale){
        mostraAlert(Alert.AlertType.ERROR, titolo, messaggioTestuale);
    }
}