package it.unisa.uniroom.exception;

import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link SovrapposizioneException}.
 *
 * Verifica la conservazione separata delle liste di conflitti sull'aula e sul
 * docente ({@code RF-PRE-06}, {@code RF-PRE-07}), la gestione difensiva di parametri
 * {@code null} e l'immutabilità delle liste restituite dai getter.
 *
 * @see SovrapposizioneException
 * @see Prenotazione
 *
 * @author Giovanni Carillo
 */
public class SovrapposizioneExceptionTest {

    /**
     * @brief Verifica il costruttore con liste di prenotazioni in conflitto di aula e di docente.
     *
     * @pre Nessuna precondizione.
     * @post {@code getConflittiAula()} e {@code getConflittiDocente()} contengono gli elementi passati al costruttore.
     */
    @Test
    void testCostruttoreConListeConflitti() {
        Prenotazione p1 = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione p2 = new Prenotazione("P2", "A1", "m.rossi@unisa.it",
                TipoAttivita.ESAME, "Programmazione",
                LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(12, 0));

        List<Prenotazione> conflittiAula = new ArrayList<>();
        conflittiAula.add(p1);
        List<Prenotazione> conflittiDocente = new ArrayList<>();
        conflittiDocente.add(p2);

        SovrapposizioneException e = new SovrapposizioneException(conflittiAula, conflittiDocente);

        assertEquals(1, e.getConflittiAula().size());
        assertEquals(p1, e.getConflittiAula().get(0));
        assertEquals(1, e.getConflittiDocente().size());
        assertEquals(p2, e.getConflittiDocente().get(0));
        assertNotNull(e.getMessage());
    }

    /**
     * @brief Verifica che il passaggio di riferimenti {@code null} al costruttore produca liste vuote non nulle.
     *
     * @pre Nessuna precondizione.
     * @post Entrambi i getter restituiscono liste non {@code null} e vuote.
     */
    @Test
    void testCostruttoreConListeNullRestituisceListeVuote() {
        SovrapposizioneException e = new SovrapposizioneException(null, null);

        assertNotNull(e.getConflittiAula());
        assertNotNull(e.getConflittiDocente());
        assertTrue(e.getConflittiAula().isEmpty());
        assertTrue(e.getConflittiDocente().isEmpty());
    }

    /**
     * @brief Verifica che le liste di conflitti esposte dall'eccezione siano non modificabili dall'esterno.
     *
     * @pre Nessuna precondizione.
     * @post Qualsiasi tentativo di modifica sulle liste restituite solleva {@code UnsupportedOperationException}.
     */
    @Test
    void testListeConflittiNonModificabili() {
        List<Prenotazione> conflittiAula = new ArrayList<>();
        SovrapposizioneException e = new SovrapposizioneException(conflittiAula, new ArrayList<>());

        Prenotazione p = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertThrows(UnsupportedOperationException.class, () -> e.getConflittiAula().add(p));
        assertThrows(UnsupportedOperationException.class, () -> e.getConflittiDocente().add(p));
    }

}
