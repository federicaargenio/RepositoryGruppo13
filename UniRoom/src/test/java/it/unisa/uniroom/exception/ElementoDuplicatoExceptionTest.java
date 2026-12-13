package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link ElementoDuplicatoException}.
 *
 * Verifica la corretta memorizzazione della chiave duplicata e l'ereditarietà
 * dalla classe base {@link UniRoomException}.
 *
 * @see ElementoDuplicatoException
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class ElementoDuplicatoExceptionTest {

    /**
     * @brief Verifica il costruttore e il metodo {@code getChiave()}.
     *
     * @pre Nessuna precondizione.
     * @post {@code getChiave()} e {@code getMessage()} restituiscono la chiave duplicata indicata.
     */
    @Test
    void testCostruttoreEGetChiave() {
        ElementoDuplicatoException e = new ElementoDuplicatoException("F3");

        assertEquals("F3", e.getChiave());
        assertEquals("F3", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
