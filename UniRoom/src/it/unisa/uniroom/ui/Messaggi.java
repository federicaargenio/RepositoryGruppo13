/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.UniRoomException;
import it.unisa.uniroom.model.TipoAttivita;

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
 * @version 1.0
 */
public class Messaggi {

    /** @brief Messaggio informativo standard quando non viene trovata alcuna aula. */
    public static final String INFO_NESSUNA_AULA = "Nessuna aula trovata";

    /** @brief Messaggio informativo standard quando non viene trovato alcun docente. */
    public static final String INFO_NESSUN_DOCENTE = "Nessun docente trovato";

    /** @brief Messaggio informativo standard quando non viene trovata alcuna prenotazione. */
    public static final String INFO_NESSUNA_PRENOTAZIONE = "Nessuna prenotazione trovato";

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
        return "";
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
        return "";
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
    
    }
}