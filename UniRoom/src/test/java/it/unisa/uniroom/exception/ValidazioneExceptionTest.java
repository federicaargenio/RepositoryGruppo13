package it.unisa.uniroom.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per l'eccezione {@link ValidazioneException}.
 *
 * Verifica la memorizzazione del nome del campo non valido, della regola
 * violata e la composizione del messaggio tecnico ereditato da {@link UniRoomException}.
 *
 * @see ValidazioneException
 * @see UniRoomException
 *
 * @author Giovanni Carillo
 */
public class ValidazioneExceptionTest {

    /**
     * @brief Verifica il costruttore e i metodi {@code getCampo()}, {@code getRegola()} e {@code getMessage()}.
     *
     * @pre Nessuna precondizione.
     * @post L'istanza espone il campo e la regola passati al costruttore ed estende {@link UniRoomException}.
     */
    @Test
    void testCostruttoreEGetter() {
        ValidazioneException e = new ValidazioneException("denominazione", "Campo obbligatorio");

        assertEquals("denominazione", e.getCampo());
        assertEquals("Campo obbligatorio", e.getRegola());
        assertEquals("denominazione: Campo obbligatorio", e.getMessage());
        assertTrue(e instanceof UniRoomException);
    }

}
