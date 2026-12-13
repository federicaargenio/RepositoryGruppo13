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
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file MessaggiTest.java
 * @class MessaggiTest
 * @brief Suite di test unitari JUnit per la classe di utilità {@link Messaggi}.
 *
 * Verifica le costanti informative e di esito, la formattazione dei messaggi di errore
 * a partire dalle eccezioni e la mappatura delle etichette per {@link TipoAttivita} 
 * (RF-UI-05, RF-AUL-08, RF-DOC-08, RF-PRE-02, RF-PRE-17, NFR-USA-02, NFR-USA-04, 
 * NFR-MAN-04, TC-UI-05, TC-UI-10, TC-USA-02, TC-USA-04, CK-09).
 *
 * @see it.unisa.uniroom.ui.Messaggi
 *
 * @author Federica Argenio
 */
public class MessaggiTest {

    /**
     * @brief TC-UI-05 - Verifica che le costanti testuali per elenchi vuoti,
     *        sovrapposizioni e salvataggio siano valorizzate e coerenti.
     *
     * @pre nessuna.
     * @post le costanti pubbliche di Messaggi contengono le stringhe attese.
     */
    @Test
    public void testCostantiMessaggi() {
        assertEquals("Nessuna aula trovata", Messaggi.INFO_NESSUNA_AULA);
        assertEquals("Nessun docente trovato", Messaggi.INFO_NESSUN_DOCENTE);
        assertEquals("Nessuna prenotazione trovato", Messaggi.INFO_NESSUNA_PRENOTAZIONE);
        assertEquals("Nessuna aula disponibile", Messaggi.INFO_NESSUNA_AULA_DISPONIBILE);
        assertTrue(Messaggi.ERR_SOVRAPPOSIZIONE.contains("Aula o docente"));
        assertEquals("Operazione completata e archivio salvato.", Messaggi.SUCC_SALVATAGGIO);
    }

    /**
     * @brief TC-USA-02, TC-USA-04 - Verifica la formattazione di testoErrore() per
     *        ValidazioneException, ElementoDuplicatoException ed ElementoNonTrovatoException.
     *
     * @pre istanze delle eccezioni con campo, regola e chiavi valorizzate.
     * @post i messaggi restituiti includono i dettagli dell'errore e l'azione correttiva.
     */
    @Test
    public void testErroriValidazioneEDuplicati() {
        ValidazioneException ve = new ValidazioneException("codiceAula", "obbligatorio");
        String msgValidazione = Messaggi.testoErrore(ve);
        assertTrue(msgValidazione.contains("codiceAula"));
        assertTrue(msgValidazione.contains("obbligatorio"));

        ElementoDuplicatoException ede = new ElementoDuplicatoException("F3");
        String msgDuplicato = Messaggi.testoErrore(ede);
        assertTrue(msgDuplicato.contains("F3"));

        ElementoNonTrovatoException ente = new ElementoNonTrovatoException("m.rossi@unisa.it");
        String msgNonTrovato = Messaggi.testoErrore(ente);
        assertTrue(msgNonTrovato.contains("m.rossi@unisa.it"));
    }

    /**
     * @brief TC-UI-10 - Verifica la formattazione di testoErrore() per
     *        SovrapposizioneException, VincoloIntegritaException (singolo e multiplo),
     *        PersistenzaException e eccezione null o generica.
     *
     * @pre eccezioni di sovrapposizione, integrità referenziale, persistenza e generica.
     * @post testoErrore() restituisce messaggi non nulli e aderenti al caso d'uso.
     */
    @Test
    public void testErroriSovrapposizioneIntegritaEPersistenza() {
        SovrapposizioneException se = new SovrapposizioneException(
                Collections.emptyList(), Collections.emptyList()
        );
        assertEquals(Messaggi.ERR_SOVRAPPOSIZIONE, Messaggi.testoErrore(se));

        VincoloIntegritaException singola = new VincoloIntegritaException("F3", 1);
        assertTrue(Messaggi.testoErrore(singola).contains("1 prenotazione collegata"));

        VincoloIntegritaException multiple = new VincoloIntegritaException("F3", 3);
        assertTrue(Messaggi.testoErrore(multiple).contains("3 prenotazioni collegate"));

        File fileProva = new File("UniRoom/archivio.dat");
        PersistenzaException pe = new PersistenzaException(fileProva, new IOException("Errore I/O"));
        assertTrue(Messaggi.testoErrore(pe).contains(fileProva.toString()));

        assertNotNull(Messaggi.testoErrore((UniRoomException) null));
    }

    /**
     * @brief TC-UI-05 - Verifica che etichetta(TipoAttivita) restituisca la
     *        descrizione leggibile in italiano per ciascun valore dell'enum e stringa vuota per null.
     *
     * @pre tutti i valori di TipoAttivita e il valore null.
     * @post etichetta() restituisce l'etichetta corrispondente o stringa vuota se null.
     */
    @Test
    public void testEtichettaTipoAttivita() {
        assertEquals("", Messaggi.etichetta(null));
        assertEquals("Lezione", Messaggi.etichetta(TipoAttivita.LEZIONE));
        assertEquals("Esame", Messaggi.etichetta(TipoAttivita.ESAME));
        assertEquals("Seduta di laurea", Messaggi.etichetta(TipoAttivita.LAUREA));
        assertEquals("Seminario", Messaggi.etichetta(TipoAttivita.SEMINARIO));
        assertEquals("Riunione", Messaggi.etichetta(TipoAttivita.RIUNIONE));
        assertEquals("Altro", Messaggi.etichetta(TipoAttivita.ALTRO));
    }
}