/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.UniRoomException;
import it.unisa.uniroom.model.TipoAttivita;

/**
 *
 * @author Federica Argenio
 */
public class Messaggi {
    public static final String INFO_NESSUNA_AULA = "Nessuna aula trovata";
    public static final String INFO_NESSUN_DOCENTE = "Nessun docente trovato";
    public static final String INFO_NESSUNA_PRENOTAZIONE = "Nessuna prenotazione trovato";
    public static final String INFO_NESSUNA_AULA_DISPONIBILE = "Nessuna aula disponibile";
    public static final String ERR_SOVRAPPOSIZIONE = "Aula o docente già occupati in questa fascia. Scegliere un'altra aula o un altro orario.";
    public static final String SUCC_SALVATAGGIO = "Operazione completata e archivio salvato.";
    
    private Messaggi(){
        
    }
    
    public static String testoErrore(UniRoomException e){
        return "";
    }
    
    public static String etichetta (TipoAttivita tipo){
        return "";
    }
    
    public static void mostraSuccesso (String titolo, String messaggioTestuale){
        
    }
    
    public static void mostraErrore (String titoo, String messaggioTestuale){
    
    }
}
