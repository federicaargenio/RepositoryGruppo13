package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link VincoloIntegritaException}.
 *
 * Verifica la memorizzazione della chiave dell'entità non eliminabile e del
 * numero di prenotazioni associate che bloccano l'operazione ({@code RF-DAT-04}).
 *
 * @see VincoloIntegritaException
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class VincoloIntegritaExceptionTest {

    /**
     * @brief Verifica il costruttore e i metodi {@code getChiave()} e {@code getNumeroPrenotazioni()}.
     *
     * @pre Nessuna precondizione.
     * @post L'istanza conserva la chiave, il conteggio delle prenotazioni collegate e il messaggio formattato.
     */
    @Test
    void testCostruttoreEGetter() {
        VincoloIntegritaException e = new VincoloIntegritaException("m.rossi@unisa.it", 3);

        assertEquals("m.rossi@unisa.it", e.getChiave());
        assertEquals(3, e.getNumeroPrenotazioni());
        assertEquals("m.rossi@unisa.it (3)", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
