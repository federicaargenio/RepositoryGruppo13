package it.unisa.uniroom.exception;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per la classe base {@link UniRoomException}.
 *
 * Verifica la corretta inizializzazione del messaggio tecnico e dell'eventuale
 * causa originale tramite i due costruttori dell'eccezione controllata.
 *
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class UniRoomExceptionTest {

    /**
     * @brief Verifica il costruttore con solo messaggio descrittivo.
     *
     * @pre Nessuna precondizione.
     * @post {@code getMessage()} restituisce il messaggio passato e {@code getCause()} è {@code null}.
     */
    @Test
    void testCostruttoreSoloMessaggio() {
        UniRoomException e = new UniRoomException("Errore generico");

        assertEquals("Errore generico", e.getMessage());
        assertNull(e.getCause());
    }

    /**
     * @brief Verifica il costruttore con messaggio descrittivo ed eccezione causa.
     *
     * @pre Nessuna precondizione.
     * @post {@code getMessage()} e {@code getCause()} restituiscono i valori forniti al costruttore.
     */
    @Test
    void testCostruttoreConMessaggioECausa() {
        IOException causa = new IOException("Errore I/O");
        UniRoomException e = new UniRoomException("Errore di lettura", causa);

        assertEquals("Errore di lettura", e.getMessage());
        assertEquals(causa, e.getCause());
    }

    /**
     * @brief Verifica il costruttore a due parametri quando la causa passata è {@code null}.
     *
     * @pre Nessuna precondizione.
     * @post Il messaggio è conservato correttamente e {@code getCause()} restituisce {@code null}.
     */
    @Test
    void testCostruttoreConCausaNull() {
        UniRoomException e = new UniRoomException("Errore senza causa", null);

        assertEquals("Errore senza causa", e.getMessage());
        assertNull(e.getCause());
    }

}
