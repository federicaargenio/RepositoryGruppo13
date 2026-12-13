package it.unisa.uniroom.exception;

import java.io.File;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link PersistenzaException}.
 *
 * Verifica la memorizzazione del file d'archivio coinvolto nell'errore, della
 * causa di I/O sottostante e la gestione difensiva del caso con file {@code null}.
 *
 * @see PersistenzaException
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class PersistenzaExceptionTest {

    /**
     * @brief Verifica il costruttore con percorso file valido ed eccezione di I/O come causa.
     *
     * @pre Nessuna precondizione.
     * @post {@code getPercorsoFile()}, {@code getCause()} e {@code getMessage()} restituiscono i valori attesi.
     */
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

    /**
     * @brief Verifica la gestione difensiva del costruttore quando file e causa sono {@code null}.
     *
     * @pre Nessuna precondizione.
     * @post {@code getPercorsoFile()}, {@code getCause()} e {@code getMessage()} restituiscono {@code null} senza errori.
     */
    @Test
    void testCostruttoreConFileNull() {
        PersistenzaException e = new PersistenzaException(null, null);

        assertNull(e.getPercorsoFile());
        assertNull(e.getCause());
        assertNull(e.getMessage());
    }

}
