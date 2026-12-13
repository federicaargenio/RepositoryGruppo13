/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file ControlloSovrapposizioniTest.java
 * @class ControlloSovrapposizioniTest
 * @brief Suite di test unitari JUnit per {@link ControlloSovrapposizioni}.
 *
 * Verifica i casi d'uso UC-11, UC-12, UC-13, UC-18 e UC-19 e i casi di test
 * TC-PRE-01, TC-PRE-06, TC-PRE-07, TC-PRE-08, TC-PRE-15, TC-DAT-04, TC-PER-04 e TC-PRF-02
 * per il rilevamento dei conflitti su aula, su docente e sull'intero archivio.
 *
 * @see it.unisa.uniroom.service.ControlloSovrapposizioni
 *
 * @author Federica Argenio
 */
public class ControlloSovrapposizioniTest {

    /**
     * @brief TC-PRE-01 - Verifica la ricerca disponibilita' di un'aula libera
     *        su data e fascia oraria senza prenotazioni in conflitto.
     *
     * @pre archivio con aula F3 e docente, nessuna prenotazione nella fascia 14:00-16:00.
     * @post conflittiAula() restituisce una lista vuota (aula disponibile).
     */
    @Test
    public void testRicercaDisponibilitaAulaLibera() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        List<Prenotazione> conflitti = controllo.conflittiAula(
                "F3", LocalDate.of(2026, 12, 15), LocalTime.of(14, 0), LocalTime.of(16, 0)
        );

        assertNotNull(conflitti);
        assertTrue(conflitti.isEmpty());
    }

    /**
     * @brief TC-PRE-06, TC-PRE-07 - Verifica il rilevamento di conflitto sull'aula
     *        durante l'inserimento di una prenotazione sovrapposta e la disponibilita'
     *        immediata su fascia adiacente o dopo liberazione dell'aula.
     *
     * @pre prenotazione P1 su aula F3 dalle 09:00 alle 11:00.
     * @post fascia 10:00-12:00 restituisce P1 in conflitto; fascia 11:00-13:00 è libera.
     */
    @Test
    public void testInserimentoPrenotazioneConflittoAulaEAdiacenza() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        archivio.aggiungiPrenotazioni(Arrays.asList(p1));

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);

        List<Prenotazione> inConflitto = controllo.conflittiAula(
                "f3", data, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        assertEquals(1, inConflitto.size());
        assertEquals("P1", inConflitto.get(0).getId());

        List<Prenotazione> fasciaSuccessiva = controllo.conflittiAula(
                "F3", data, LocalTime.of(11, 0), LocalTime.of(13, 0)
        );
        assertTrue(fasciaSuccessiva.isEmpty());
    }

    /**
     * @brief TC-PRE-08, TC-PRE-15 - Verifica il rilevamento di conflitto per lo stesso
     *        docente anche in un'aula diversa e con email scritta con diverso case.
     *
     * @pre prenotazione P1 del docente m.rossi@unisa.it in aula F3 dalle 10:00 alle 12:00.
     * @post conflittiDocente() su aula A1 nella fascia 11:00-13:00 rileva P1.
     */
    @Test
    public void testConflittoDocenteSuAltraAulaECaseInsensitive() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
        archivio.aggiungiAula(new Aula("A1", "Aula A1", "Edificio A", 0, 80));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0)
        );
        archivio.aggiungiPrenotazioni(Arrays.asList(p1));

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        List<Prenotazione> conflitti = controllo.conflittiDocente(
                "M.ROSSI@UNISA.IT", data, LocalTime.of(11, 0), LocalTime.of(13, 0)
        );

        assertEquals(1, conflitti.size());
        assertEquals("P1", conflitti.get(0).getId());
    }

    /**
     * @brief TC-PER-04, TC-DAT-04 - Verifica che esistonoSovrapposizioni() rilevi
     *        prenotazioni sovrapposte nella stessa data (es. in fase di caricamento archivio)
     *        e ignori prenotazioni in date differenti.
     *
     * @pre archivio con due prenotazioni sovrapposte nella stessa data e una in altra data.
     * @post esistonoSovrapposizioni() restituisce true.
     */
    @Test
    public void testVerificaIntegritaArchivioSovrapposizioniEDataDiversa() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        LocalDate giorno1 = LocalDate.of(2026, 12, 15);
        LocalDate giorno2 = LocalDate.of(2026, 12, 16);

        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 1",
                giorno1, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        Prenotazione p2 = new Prenotazione(
                "P2", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 2",
                giorno1, LocalTime.of(10, 30), LocalTime.of(12, 0)
        );
        Prenotazione pAltroGiorno = new Prenotazione(
                "P3", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 3",
                giorno2, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2, pAltroGiorno));

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        assertTrue(controllo.esistonoSovrapposizioni());
    }

    /**
     * @brief TC-PRF-02 - Verifica che prenotazioni consecutive non sovrapposte
     *        e parametri nulli siano gestiti senza falsi positivi o modifiche all'archivio.
     *
     * @pre archivio con prenotazioni consecutive [09:00, 10:00) e [10:00, 11:00).
     * @post esistonoSovrapposizioni() restituisce false e i parametri nulli restituiscono null.
     */
    @Test
    public void testIntervalliConsecutiviEParametriNulli() {
        Archivio archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 1",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)
        );
        Prenotazione p2 = new Prenotazione(
                "P2", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 2",
                data, LocalTime.of(10, 0), LocalTime.of(11, 0)
        );
        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        assertFalse(controllo.esistonoSovrapposizioni());
        assertNull(controllo.conflittiAula(null, data, LocalTime.of(9, 0), LocalTime.of(10, 0)));
        assertNull(controllo.conflittiDocente(null, data, LocalTime.of(9, 0), LocalTime.of(10, 0)));
    }
}