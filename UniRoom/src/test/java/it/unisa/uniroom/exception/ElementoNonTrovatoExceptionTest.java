package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link ElementoNonTrovatoException}.
 *
 * Verifica la corretta memorizzazione della chiave non trovata nell'archivio e
 * l'ereditarietà dalla classe base {@link UniRoomException}.
 *
 * @see ElementoNonTrovatoException
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class ElementoNonTrovatoExceptionTest {

    /**
     * @brief Verifica il costruttore e il metodo {@code getChiave()}.
     *
     * @pre Nessuna precondizione.
     * @post {@code getChiave()} e {@code getMessage()} restituiscono la chiave ricercata e non trovata.
     */
    @Test
    void testCostruttoreEGetChiave() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException("P99");

        assertEquals("P99", e.getChiave());
        assertEquals("P99", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
