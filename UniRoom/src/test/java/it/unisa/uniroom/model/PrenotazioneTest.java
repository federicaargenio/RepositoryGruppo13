package it.unisa.uniroom.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per la classe di dominio {@link Prenotazione}.
 *
 * Verifica la corretta inizializzazione tramite i costruttori per prenotazione
 * singola e per occorrenza di serie ricorrente, il funzionamento dei metodi
 * osservatori, il calcolo di {@link Prenotazione#getInizio()} e
 * {@link Prenotazione#isFutura(LocalDateTime)} ({@code AS-06}), l'ordinamento
 * naturale definito da {@link Prenotazione#compareTo(Prenotazione)} ({@code TC-PRE-10}),
 * l'uguaglianza basata sull'identificativo e la rappresentazione testuale.
 *
 * @see Prenotazione
 * @see TipoAttivita
 *
 * @author Giovanni Carillo
 */
public class PrenotazioneTest {

    /**
     * @brief Verifica il costruttore per prenotazione singola e tutti i relativi getter.
     *
     * Controlla che una prenotazione non appartenente a una serie abbia
     * {@code idSerie == null}, {@code dataTermine == null} e
     * {@code faParteDiSerie() == false}.
     *
     * @pre Nessuna precondizione.
     * @post Tutti gli attributi restituiti dai getter coincidono con i valori passati al costruttore.
     */
    @Test
    void testCostruttorePrenotazioneSingolaEGetter() {
        LocalDate data = LocalDate.of(2026, 12, 15);
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        Prenotazione p = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Ingegneria del Software", data, inizio, fine);

        assertEquals("P1", p.getId());
        assertEquals("F3", p.getCodiceAula());
        assertEquals("m.rossi@unisa.it", p.getEmailDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipoAttivita());
        assertEquals("Ingegneria del Software", p.getDenominazione());
        assertEquals(data, p.getData());
        assertEquals(inizio, p.getOraInizio());
        assertEquals(fine, p.getOraFine());
        assertNull(p.getIdSerie());
        assertNull(p.getDataTermine());
        assertFalse(p.faParteDiSerie());
    }

    /**
     * @brief Verifica il costruttore completo per un'occorrenza di serie ricorrente.
     *
     * Controlla che {@code idSerie} e {@code dataTermine} siano valorizzati
     * correttamente e che {@code faParteDiSerie()} restituisca {@code true}.
     *
     * @pre Nessuna precondizione.
     * @post L'istanza risulta associata alla serie indicata e conserva la data di termine originaria.
     */
    @Test
    void testCostruttorePrenotazioneSerieEGetter() {
        LocalDate data = LocalDate.of(2026, 12, 15);
        LocalDate termine = LocalDate.of(2027, 1, 12);
        LocalTime inizio = LocalTime.of(14, 30);
        LocalTime fine = LocalTime.of(16, 30);

        Prenotazione p = new Prenotazione("P2", "A1", "l.bianchi@unisa.it",
                TipoAttivita.SEMINARIO, "Sicurezza Cloud", data, inizio, fine, "S1", termine);

        assertEquals("P2", p.getId());
        assertEquals("S1", p.getIdSerie());
        assertEquals(termine, p.getDataTermine());
        assertTrue(p.faParteDiSerie());
    }

    /**
     * @brief Verifica il calcolo dell'istante di inizio e il controllo di prenotazione futura ({@code AS-06}).
     *
     * Controlla i casi con istante precedente all'inizio (futura), esattamente uguale
     * all'inizio (non futura secondo {@code AS-06}), successivo all'inizio (passata)
     * e il caso difensivo con riferimento {@code null}.
     *
     * @pre Nessuna precondizione.
     * @post {@code isFutura} restituisce {@code true} solo per istanti strettamente precedenti a {@code getInizio()}.
     */
    @Test
    void testGetInizioEIsFutura() {
        Prenotazione p = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.ESAME, "Programmazione",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertEquals(LocalDateTime.of(2026, 12, 15, 9, 0), p.getInizio());

        // Istante precedente all'inizio -> futura (AS-06)
        assertTrue(p.isFutura(LocalDateTime.of(2026, 12, 15, 8, 59)));

        // Istante esattamente uguale all'inizio -> non futura (AS-06)
        assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 15, 9, 0)));

        // Istante successivo all'inizio -> passata
        assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 15, 10, 0)));

        // Caso difensivo con parametro null
        assertFalse(p.isFutura(null));
    }

    /**
     * @brief Verifica l'ordinamento naturale per data, ora di inizio e codice aula ({@code TC-PRE-10}, {@code RF-PRE-10}).
     *
     * Controlla la precedenza per data crescente, a parità di data per ora di inizio
     * crescente, e a parità di data e ora per codice aula senza distinzione tra
     * maiuscole e minuscole.
     *
     * @pre Nessuna precondizione.
     * @post {@code compareTo} rispetta la gerarchia di ordinamento data, ora di inizio, codice aula.
     */
    @Test
    void testCompareToOrdinaPerDataOraECodiceAula() {
        Prenotazione giorno1Ora9AulaA = new Prenotazione("P1", "A1", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso 1",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione giorno1Ora9AulaF = new Prenotazione("P2", "f3", "l.bianchi@unisa.it",
                TipoAttivita.LEZIONE, "Corso 2",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione giorno1Ora11 = new Prenotazione("P3", "A1", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso 3",
                LocalDate.of(2026, 12, 15), LocalTime.of(11, 0), LocalTime.of(13, 0));
        Prenotazione giorno2Ora9 = new Prenotazione("P4", "A1", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso 4",
                LocalDate.of(2026, 12, 16), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTrue(giorno1Ora9AulaA.compareTo(giorno2Ora9) < 0);
        assertTrue(giorno2Ora9.compareTo(giorno1Ora9AulaA) > 0);
        assertTrue(giorno1Ora9AulaA.compareTo(giorno1Ora11) < 0);
        assertTrue(giorno1Ora9AulaA.compareTo(giorno1Ora9AulaF) < 0);
        assertEquals(0, giorno1Ora9AulaA.compareTo(giorno1Ora9AulaA));
    }

    /**
     * @brief Verifica la coerenza di {@code equals} e {@code hashCode} basati sull'identificativo {@code id}.
     *
     * Controlla riflessività, uguaglianza a parità di {@code id}, disuguaglianza per
     * {@code id} diversi, confronto con {@code null} o tipi diversi e gestione
     * difensiva del caso con {@code id == null}.
     *
     * @pre Nessuna precondizione.
     * @post Due istanze di {@link Prenotazione} risultano uguali se e solo se hanno lo stesso {@code id}.
     */
    @Test
    void testEqualsEHashCode() {
        Prenotazione p1 = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso A",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p1StessoId = new Prenotazione("P1", "A1", "l.bianchi@unisa.it",
                TipoAttivita.ESAME, "Corso B",
                LocalDate.of(2026, 12, 20), LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione p2 = new Prenotazione("P2", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso A",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertEquals(p1, p1);
        assertEquals(p1, p1StessoId);
        assertEquals(p1.hashCode(), p1StessoId.hashCode());
        assertNotEquals(p1, p2);
        assertFalse(p1.equals(null));
        assertFalse(p1.equals("non una prenotazione"));

        // Caso difensivo con id null
        Prenotazione idNull1 = new Prenotazione(null, "F3", "m.rossi@unisa.it",
                TipoAttivita.ALTRO, "Test",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(10, 0));
        Prenotazione idNull2 = new Prenotazione(null, "A1", "m.rossi@unisa.it",
                TipoAttivita.ALTRO, "Test",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(idNull1, idNull2);
        assertNotEquals(idNull1, p1);
        assertEquals(0, idNull1.hashCode());
    }

    /**
     * @brief Verifica la formattazione restituita da {@code toString()} per prenotazione singola e serie.
     *
     * Controlla la presenza di data ({@code dd/MM/uuuu}), fascia oraria, codice aula
     * e l'indicazione della data di termine mostrata esclusivamente per le serie.
     *
     * @pre Nessuna precondizione.
     * @post La stringa prodotta include la dicitura {@code "Termine serie"} solo quando {@code faParteDiSerie()} è vera.
     */
    @Test
    void testToStringSingolaESerie() {
        Prenotazione singola = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
        String testoSingola = singola.toString();

        assertTrue(testoSingola.contains("15/12/2026"));
        assertTrue(testoSingola.contains("09:00-11:00"));
        assertTrue(testoSingola.contains("F3"));
        assertFalse(testoSingola.contains("Termine serie"));

        Prenotazione serie = new Prenotazione("P2", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0),
                "S1", LocalDate.of(2026, 12, 29));
        String testoSerie = serie.toString();

        assertTrue(testoSerie.contains("Termine serie: 29/12/2026"));
    }

}
