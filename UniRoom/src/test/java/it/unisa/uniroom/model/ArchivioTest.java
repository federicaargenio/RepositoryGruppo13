/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file ArchivioTest.java
 * @class ArchivioTest
 * @brief Suite di test unitari JUnit per la classe {@link Archivio}.
 *
 * Verifica lo stato iniziale dell'archivio, le operazioni su aule, docenti e
 * prenotazioni, l'unicità case-insensitive (TC-AUL-02, TC-DOC-02, TC-DAT-02),
 * il conteggio delle prenotazioni collegate (TC-AUL-06, TC-DOC-06),
 * l'aggiornamento dei conteggi alla rimozione (TC-DAT-03), la generazione degli ID
 * e la coerenza su sequenze casuali (TC-DAT-04).
 *
 * @see it.unisa.uniroom.model.Archivio
 *
 * @author Federica Argenio
 */
public class ArchivioTest {

    /**
     * @brief Verifica che un archivio appena istanziato sia vuoto e privo di elementi.
     *
     * @pre nessuna.
     * @post Le liste di aule, docenti e prenotazioni sono vuote e i conteggi valgono 0.
     */
    @Test
    public void testArchivioInizialmenteVuoto() {
        Archivio archivio = new Archivio();

        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertNull(archivio.trovaAula("B"));
        assertNull(archivio.trovaDocente("doc@unisa.it"));
        assertNull(archivio.trovaPrenotazione("P1"));
        assertEquals(0, archivio.contaPrenotazioniAula("B"));
        assertEquals(0, archivio.contaPrenotazioniDocente("doc@unisa.it"));
    }

    /**
     * @brief Verifica l'inserimento, la ricerca case-insensitive e la rimozione di un'aula.
     *
     * @pre nessuna.
     * @post L'aula viene inserita, trovata indipendentemente dal case del codice e poi rimossa.
     */
    @Test
    public void testAggiungiTrovaERimuoviAula() {
        Archivio archivio = new Archivio();
        Aula aula = new Aula("B", "Aula", "Edificio E2", 0, 250);

        archivio.aggiungiAula(aula);

        assertEquals(1, archivio.getAule().size());
        assertEquals(aula, archivio.trovaAula("B"));
        assertEquals(aula, archivio.trovaAula("b"));
        assertNull(archivio.trovaAula(null));

        archivio.rimuoviAula("b");

        assertNull(archivio.trovaAula("B"));
        assertTrue(archivio.getAule().isEmpty());
    }

    /**
     * @brief TC_AUL_02, TC_DAT_02 - Verifica l'unicità del codice aula (case-insensitive) in fase di inserimento.
     *
     * @pre nessuna.
     * @post L'inserimento di un'aula con codice già presente (anche con case diverso)
     *       non sovrascrive l'aula esistente.
     */
    @Test
    public void testUnicitaAulaCaseInsensitive() {
        Archivio archivio = new Archivio();
        Aula prima = new Aula("A101", "Aula 101", "Edificio A", 1, 80);
        Aula duplicata = new Aula("a101", "Aula 101 Modificata", "Edificio B", 2, 120);

        archivio.aggiungiAula(prima);
        archivio.aggiungiAula(duplicata);

        assertEquals(1, archivio.getAule().size());
        assertEquals("Aula 101", archivio.trovaAula("A101").getNome());
        assertEquals(80, archivio.trovaAula("a101").getCapienza());
    }

    /**
     * @brief Verifica l'inserimento, la ricerca case-insensitive e la rimozione di un docente.
     *
     * @pre nessuna.
     * @post Il docente viene inserito, trovato indipendentemente dal case dell'e-mail e poi rimosso.
     */
    @Test
    public void testAggiungiTrovaERimuoviDocente() {
        Archivio archivio = new Archivio();
        Docente docente = new Docente("m.rossi@unisa.it", "Mario", "Rossi");

        archivio.aggiungiDocente(docente);

        assertEquals(1, archivio.getDocenti().size());
        assertEquals(docente, archivio.trovaDocente("M.ROSSI@UNISA.IT"));
        assertNull(archivio.trovaDocente(null));

        archivio.rimuoviDocente("M.ROSSI@UNISA.IT");

        assertNull(archivio.trovaDocente("m.rossi@unisa.it"));
        assertTrue(archivio.getDocenti().isEmpty());
    }

    /**
     * @brief TC_DOC_02, TC_DAT_02 - Verifica l'unicità dell'e-mail del docente (case-insensitive) in fase di inserimento.
     *
     * @pre nessuna.
     * @post L'inserimento di un docente con e-mail già presente (anche con case diverso)
     *       non sovrascrive il docente esistente.
     */
    @Test
    public void testUnicitaDocenteCaseInsensitive() {
        Archivio archivio = new Archivio();
        Docente primo = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente duplicato = new Docente("MARIO.ROSSI@UNISA.IT", "Luigi", "Verdi");

        archivio.aggiungiDocente(primo);
        archivio.aggiungiDocente(duplicato);

        assertEquals(1, archivio.getDocenti().size());
        assertEquals("Mario", archivio.trovaDocente("mario.rossi@unisa.it").getNome());
        assertEquals("Rossi", archivio.trovaDocente("MARIO.ROSSI@UNISA.IT").getCognome());
    }

     /**
     * @brief TC_AUL_06 - Verifica il conteggio delle prenotazioni associate a un'aula (una e più prenotazioni).
     *
     * @pre nessuna.
     * @post {@code contaPrenotazioniAula} restituisce il numero esatto di prenotazioni collegate.
     */
    @Test
    public void testConteggioPrenotazioniAula() {
        Archivio archivio = new Archivio();
        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)
        );
        Prenotazione p2 = new Prenotazione(
                "P2", "f3", "l.bianchi@unisa.it",
                TipoAttivita.LEZIONE, "Fisica 1",
                data, LocalTime.of(10, 0), LocalTime.of(11, 0)
        );

        archivio.aggiungiPrenotazioni(Arrays.asList(p1));
        assertEquals(1, archivio.contaPrenotazioniAula("F3"));

        archivio.aggiungiPrenotazioni(Arrays.asList(p2));
        assertEquals(2, archivio.contaPrenotazioniAula("F3"));
    }

     /**
     * @brief TC_DOC_06 - Verifica il conteggio delle prenotazioni associate a un docente (una e più prenotazioni).
     *
     * @pre nessuna.
     * @post {@code contaPrenotazioniDocente} restituisce il numero esatto di prenotazioni collegate.
     */
    @Test
    public void testConteggioPrenotazioniDocente() {
        Archivio archivio = new Archivio();
        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)
        );
        Prenotazione p2 = new Prenotazione(
                "P2", "A1", "MARIO.ROSSI@UNISA.IT",
                TipoAttivita.ESAME, "Appello Analisi 1",
                data, LocalTime.of(11, 0), LocalTime.of(12, 0)
        );

        archivio.aggiungiPrenotazioni(Arrays.asList(p1));
        assertEquals(1, archivio.contaPrenotazioniDocente("m.rossi@unisa.it"));

        archivio.aggiungiPrenotazioni(Arrays.asList(p2));
        assertEquals(2, archivio.contaPrenotazioniDocente("m.rossi@unisa.it"));
    }

     /**
     * @brief Verifica il recupero delle prenotazioni per data e per identificativo serie.
     *
     * @pre nessuna.
     * @post Le liste restituite filtrano correttamente per data e serie; argomenti null restituiscono null.
     */
    @Test
    public void testFiltriPrenotazioniPerDataESerie() {
        Archivio archivio = new Archivio();
        LocalDate data1 = LocalDate.of(2026, 12, 15);
        LocalDate data2 = LocalDate.of(2026, 12, 22);

        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data1, LocalTime.of(9, 0), LocalTime.of(10, 0),
                "S1", data2
        );
        Prenotazione p2 = new Prenotazione(
                "P2", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data2, LocalTime.of(9, 0), LocalTime.of(10, 0),
                "S1", data2
        );

        archivio.aggiungiPrenotazioni(Arrays.asList(p1, p2));

        assertEquals(1, archivio.getPrenotazioniInData(data1).size());
        assertEquals(1, archivio.getPrenotazioniInData(data2).size());
        assertNull(archivio.getPrenotazioniInData(null));

        assertEquals(2, archivio.getPrenotazioniSerie("S1").size());
        assertTrue(archivio.getPrenotazioniSerie("S99").isEmpty());
        assertNull(archivio.getPrenotazioniSerie(null));
    }

     /**
     * @brief TC_DAT_03 - Verifica che la rimozione di una prenotazione aggiorni i conteggi di aula e docente.
     *
     * @pre nessuna.
     * @post Dopo {@code rimuoviPrenotazione}, la prenotazione non è più trovata e i conteggi
     *       associati scendono a 0.
     */
    @Test
    public void testRimozionePrenotazioneAggiornaConteggiERiferimenti() {
        Archivio archivio = new Archivio();
        LocalDate data = LocalDate.of(2026, 12, 15);
        Prenotazione p1 = new Prenotazione(
                "P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0)
        );

        archivio.aggiungiPrenotazioni(Arrays.asList(p1));
        assertEquals(1, archivio.contaPrenotazioniAula("F3"));
        assertEquals(1, archivio.contaPrenotazioniDocente("m.rossi@unisa.it"));

        archivio.rimuoviPrenotazione("P1");

        assertNull(archivio.trovaPrenotazione("P1"));
        assertEquals(0, archivio.contaPrenotazioniAula("F3"));
        assertEquals(0, archivio.contaPrenotazioniDocente("m.rossi@unisa.it"));
    }

    /**
     * @brief Verifica la generazione incrementale degli identificativi per prenotazioni e serie.
     *
     * @pre nessuna.
     * @post Gli ID generati incrementano progressivamente con prefissi {@code P} ed {@code S}.
     */
    @Test
    public void testGeneraIdIncrementali() {
        Archivio archivio = new Archivio();

        assertEquals("P1", archivio.generaIdPrenotazione());
        assertEquals("S2", archivio.generaIdSerie());
        assertEquals("P3", archivio.generaIdPrenotazione());
    }

    /**
     * @brief Verifica che {@code aggiungiPrenotazioni} gestisca liste nulle o vuote senza alterare l'archivio.
     *
     * @pre nessuna.
     * @post L'elenco delle prenotazioni rimane vuoto.
     */
    @Test
    public void testAggiungiPrenotazioneVuotaENull() {
        Archivio archivio = new Archivio();

        archivio.aggiungiPrenotazioni(null);
        archivio.aggiungiPrenotazioni(Collections.emptyList());

        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

     /**
     * @brief TC_DAT_04 - Verifica la coerenza delle strutture dell'archivio su una sequenza casuale di 1000 operazioni.
     *
     * @pre nessuna.
     * @post Dopo 1000 operazioni casuali l'archivio mantiene collezioni non nulle e conteggi coerenti.
     */
    @Test
    public void testSequenzaCasualeOperazioneCoerenzaArchivio() {
        Archivio archivio = new Archivio();
        Random rng = new Random(42L);
        LocalDate baseDate = LocalDate.of(2026, 12, 10);

        for (int i = 0; i < 1000; i++) {
            int op = rng.nextInt(5);
            String codiceAula = "A" + rng.nextInt(10);
            String emailDoc = "doc" + rng.nextInt(10) + "@unisa.it";

            switch (op) {
                case 0:
                    archivio.aggiungiAula(new Aula(codiceAula, "Aula " + codiceAula, "Edificio A", 0, 50));
                    break;
                case 1:
                    archivio.aggiungiDocente(new Docente(emailDoc, "Nome", "Cognome"));
                    break;
                case 2:
                    String id = archivio.generaIdPrenotazione();
                    Prenotazione p = new Prenotazione(
                            id, codiceAula, emailDoc,
                            TipoAttivita.LEZIONE, "Attività " + id,
                            baseDate.plusDays(rng.nextInt(5)),
                            LocalTime.of(9, 0), LocalTime.of(10, 0)
                    );
                    archivio.aggiungiPrenotazioni(Arrays.asList(p));
                    break;
                case 3:
                    if (!archivio.getPrenotazioni().isEmpty()) {
                        Prenotazione daRimuovere = archivio.getPrenotazioni().get(0);
                        archivio.rimuoviPrenotazione(daRimuovere.getId());
                    }
                    break;
                case 4:
                    assertNotNull(archivio.getAule());
                    assertNotNull(archivio.getDocenti());
                    assertNotNull(archivio.getPrenotazioni());
                    break;
            }
        }

        int sommaAula = archivio.getAule().stream()
                .mapToInt(a -> archivio.contaPrenotazioniAula(a.getCodice()))
                .sum();
        assertTrue(sommaAula <= archivio.getPrenotazioni().size());
    }
}