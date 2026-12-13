package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe {@link ElementoDuplicatoException}.
 */
public class ElementoDuplicatoExceptionTest {

    @Test
    void testCostruttoreEGetChiave() {
        ElementoDuplicatoException e = new ElementoDuplicatoException("F3");

        assertEquals("F3", e.getChiave());
        assertEquals("F3", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
