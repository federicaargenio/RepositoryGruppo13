package it.unisa.uniroom.exception;

import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe {@link PersistenzaException}.
 */
public class PersistenzaExceptionTest {

    @Test
    void testCostruttoreConFileECausa() {
        File file = new File("archivio.dat");
        IOException causa = new IOException("Disco pieno");

        PersistenzaException e = new PersistenzaException(file, causa);

        assertEquals(file, e.getPercorsoFile());
        assertEquals(causa, e.getCause());
        assertEquals(file.getPath(), e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

    @Test
    void testCostruttoreConFileNull() {
        PersistenzaException e = new PersistenzaException(null, null);

        assertNull(e.getPercorsoFile());
        assertNull(e.getCause());
        assertNull(e.getMessage());
    }

}
    