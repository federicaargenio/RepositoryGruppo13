package it.unisa.uniroom.ui;
 
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe ConfermaDialog.
 *
 * L'interfaccia grafica non è coperta
 * da JUnit: qui si verifica solo che la finestra venga creata correttamente.
 * Il metodo mostra() apre una finestra modale e aspetta l'utente, quindi
 * si verifica a mano.
 *
 * @author StefaniaFriello
 */
public class ConfermaDialogTest {
 
    /**
     * @brief Avvia JavaFX una sola volta per tutti i test della classe.
     *
     * @pre nessuna.
     * @post Il toolkit JavaFX è avviato e non si chiude quando non ci sono finestre aperte.
     */
    @BeforeAll
    public static void avviaJavaFX() {
        new JFXPanel();
        Platform.setImplicitExit(false);
    }
 
    /**
     * @brief Esegue il codice sul thread di JavaFX e aspetta che finisca.
     *
     * Le finestre JavaFX possono essere create solo da quel thread.
     *
     * @param codice codice da eseguire.
     * @throws Exception se l'attesa del thread JavaFX viene interrotta.
     *
     * @pre codice != null e il toolkit JavaFX è avviato.
     * @post codice è stato eseguito sul thread JavaFX; un suo errore fa fallire il test.
     */
    private static void suThreadJavaFX(Runnable codice) throws Exception {
        CountDownLatch fatto = new CountDownLatch(1);
        Throwable[] errore = new Throwable[1];
        Platform.runLater(() -> {
            try {
                codice.run();
            } catch (Throwable t) {
                errore[0] = t;
            } finally {
                fatto.countDown();
            }
        });
        assertTrue(fatto.await(10, TimeUnit.SECONDS), "JavaFX non ha risposto");
        if (errore[0] instanceof AssertionError) {
            throw (AssertionError) errore[0];
        }
        assertNull(errore[0], "Eccezione sul thread JavaFX: " + errore[0]);
    }
 
    /**
     * @brief Il costruttore crea la finestra senza lanciare eccezioni.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato (avviaJavaFX).
     * @post La finestra creata non viene mostrata.
     */
    @Test
    public void costruttoreCreaLaFinestraSenzaErrori() throws Exception {
        suThreadJavaFX(() -> {
            ConfermaDialog dialog = new ConfermaDialog();
            assertNotNull(dialog);
        });
    }
 
    /**
     * @brief Due chiamate al costruttore creano due finestre distinte.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato (avviaJavaFX).
     * @post La finestra creata non viene mostrata.
     */
    @Test
    public void siPossonoCreareDueFinestreIndipendenti() throws Exception {
        suThreadJavaFX(() -> {
            ConfermaDialog prima = new ConfermaDialog();
            ConfermaDialog seconda = new ConfermaDialog();
            assertNotSame(prima, seconda);
        });
    }
}
 