package it.unisa.uniroom.ui;
 
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.service.DocenteService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe VistaDocenti.
 *
 * L'interfaccia grafica non è coperta
 * da JUnit in modo completo: qui si controlla il contenuto della vista
 * (tabella, conteggio, pulsanti) senza aprire finestre. I pulsanti
 * Nuovo/Modifica/Cancella aprono finestre modali e si verificano a mano.
 *
 * @author StefaniaFriello
 */
public class VistaDocentiTest {
 
    /** @brief Archivio usato dal service della vista. */
    private Archivio archivio;
 
    /** @brief Service passato alla vista. */
    private DocenteService service;
 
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
     * @brief Prepara un archivio vuoto e un repository che non scrive su file.
     *
     * @pre nessuna.
     * @post archivio è vuoto e service lo usa con un repository che non scrive file.
     */
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        ArchivioRepository repositoryFinto = new ArchivioRepository() {
            @Override
            public Archivio carica() {
                return new Archivio();
            }
 
            @Override
            public void salva(Archivio a) {
                // non scrive niente
            }
        };
        service = new DocenteService(archivio, repositoryFinto);
    }
 
    /**
     * @brief Esegue il codice sul thread di JavaFX e aspetta che finisca.
     *
     * La vista crea anche le finestre di DocenteForm e ConfermaDialog, che
     * possono essere create solo da quel thread.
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
     * @brief Restituisce la tabella contenuta nella vista.
     *
     * @param nodo nodo radice della vista.
     * @return la tabella dei docenti.
     *
     * @pre nodo è il nodo restituito da VistaDocenti.getNodo().
     * @post La vista non viene modificata.
     */
    private static TableView<?> tabella(Parent nodo) {
        return (TableView<?>) nodo.lookup(".table-view");
    }
 
    /**
     * @brief Restituisce il pulsante con il testo indicato.
     *
     * @param nodo  nodo radice della vista.
     * @param testo testo del pulsante (per esempio "Modifica").
     * @return il pulsante trovato, oppure null se non esiste.
     *
     * @pre nodo è il nodo restituito da VistaDocenti.getNodo() && testo != null.
     * @post La vista non viene modificata.
     */
    private static Button pulsante(Parent nodo, String testo) {
        for (Node n : nodo.lookupAll(".button")) {
            if (n instanceof Button && testo.equals(((Button) n).getText())) {
                return (Button) n;
            }
        }
        return null;
    }
 
    /**
     * @brief Restituisce il testo dell'etichetta del conteggio.
     *
     * @param nodo nodo radice della vista.
     * @return il testo "Docenti: N", oppure null se l'etichetta non esiste.
     *
     * @pre nodo è il nodo restituito da VistaDocenti.getNodo().
     * @post La vista non viene modificata.
     */
    private static String conteggio(Parent nodo) {
        for (Node n : nodo.lookupAll(".label")) {
            if (n instanceof Label && ((Label) n).getText().startsWith("Docenti:")) {
                return ((Label) n).getText();
            }
        }
        return null;
    }
 
    /**
     * @brief getNodo restituisce un nodo non nullo e sempre lo stesso.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void getNodoRestituisceSempreLoStessoNodo() throws Exception {
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            assertNotNull(vista.getNodo());
            assertSame(vista.getNodo(), vista.getNodo());
        });
    }
 
    /**
     * @brief Con l'archivio vuoto la tabella è vuota e il conteggio è "Docenti: 0".
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void archivioVuotoMostraZeroDocenti() throws Exception {
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            assertEquals(0, tabella(vista.getNodo()).getItems().size());
            assertEquals("Docenti: 0", conteggio(vista.getNodo()));
        });
    }
 
    /**
     * @brief La tabella mostra i docenti dell'archivio, ordinati per cognome, e il conteggio corretto.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void tabellaMostraIDocentiDellArchivio() throws Exception {
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        archivio.aggiungiDocente(new Docente("l.bianchi@unisa.it", "Luca", "Bianchi"));
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            TableView<?> t = tabella(vista.getNodo());
            assertEquals(2, t.getItems().size());
            // Ordine per cognome: Bianchi prima di Rossi
            assertEquals("Bianchi", ((Docente) t.getItems().get(0)).getCognome());
            assertEquals("Docenti: 2", conteggio(vista.getNodo()));
        });
    }
 
    /**
     * @brief aggiorna() mostra i docenti aggiunti dopo la creazione della vista.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void aggiornaMostraIDocentiAggiuntiDopo() throws Exception {
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
            vista.aggiorna();
            assertEquals(1, tabella(vista.getNodo()).getItems().size());
            assertEquals("Docenti: 1", conteggio(vista.getNodo()));
        });
    }
 
    /**
     * @brief Modifica e Cancella sono disattivati senza selezione e si attivano selezionando una riga.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void modificaECancellaAttiviSoloConUnaSelezione() throws Exception {
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            Button modifica = pulsante(vista.getNodo(), "Modifica");
            Button cancella = pulsante(vista.getNodo(), "Cancella");
 
            // Nessuna riga selezionata
            assertTrue(modifica.isDisable());
            assertTrue(cancella.isDisable());
 
            // Seleziono la prima riga
            tabella(vista.getNodo()).getSelectionModel().select(0);
            assertFalse(modifica.isDisable());
            assertFalse(cancella.isDisable());
        });
    }
 
    /**
     * @brief Il pulsante Nuovo è sempre attivo.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre Il toolkit JavaFX è avviato e setUp() ha creato un archivio vuoto e il service.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void pulsanteNuovoSempreAttivo() throws Exception {
        suThreadJavaFX(() -> {
            VistaDocenti vista = new VistaDocenti(service);
            assertFalse(pulsante(vista.getNodo(), "Nuovo").isDisable());
        });
    }
}
 