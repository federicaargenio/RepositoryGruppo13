package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe {@link ElementoNonTrovatoException}.
 */
public class ElementoNonTrovatoExceptionTest {

    @Test
    void testCostruttoreEGetChiave() {
        ElementoNonTrovatoException e = new ElementoNonTrovatoException("P99");

        assertEquals("P99", e.getChiave());
        assertEquals("P99", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
