package it.unisa.uniroom.ui;
 
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.service.DocenteService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe DocenteForm.
 *
 * L'interfaccia grafica non è coperta
 * da JUnit: qui si verifica solo la creazione del form. mostraInserimento()
 * e mostraModifica() aprono una finestra modale e aspettano l'utente, quindi
 * si verificano a mano.
 * Le regole sui dati inseriti sono già coperte da ValidatoreTest e
 * DocenteServiceTest.
 *
 * @author StefaniaFriello
 */
public class DocenteFormTest {
 
    /**
     * @brief Crea un service con un archivio vuoto e un repository che non
     *        scrive su file.
     *
     * @return il service creato.
     *
     * @pre nessuna.
     * @post Il risultato != null e usa un archivio vuoto.
     */
    private DocenteService creaService() {
        ArchivioRepository repositoryFinto = new ArchivioRepository() {
            @Override
            public Archivio carica() {
                return new Archivio();
            }
 
            @Override
            public void salva(Archivio archivio) {
                // non scrive niente
            }
        };
        return new DocenteService(new Archivio(), repositoryFinto);
    }
 
    /**
     * @brief Il costruttore crea il form senza aprire finestre e senza eccezioni.
     *
     * @pre nessuna.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void costruttoreNonApreFinestre() {
        // Il costruttore salva solo il service: non serve avviare JavaFX
        DocenteForm form = assertDoesNotThrow(() -> new DocenteForm(creaService()));
        assertNotNull(form);
    }
 
    /**
     * @brief Più form possono essere creati con lo stesso service.
     *
     * @pre nessuna.
     * @post Nessuna finestra viene aperta e nessun file viene scritto.
     */
    @Test
    public void dueFormPossonoUsareLoStessoService() {
        DocenteService service = creaService();
        DocenteForm primo = new DocenteForm(service);
        DocenteForm secondo = new DocenteForm(service);
        assertNotSame(primo, secondo);
    }
}
 