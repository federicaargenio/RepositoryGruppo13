package it.unisa.uniroom.model;
 
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe Docente.
 *
 * @author StefaniaFriello
 */
public class DocenteTest {
 
    /**
     * @brief Il costruttore salva e-mail, nome e cognome e i getter li restituiscono.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void costruttoreEGetter() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }
 
    /**
     * @brief setNome cambia il nome e lascia invariati e-mail e cognome.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void setNomeCambiaSoloIlNome() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        d.setNome("Marco");
        assertEquals("Marco", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals("m.rossi@unisa.it", d.getEmail());
    }
 
    /**
     * @brief setCognome cambia il cognome e lascia invariati e-mail e nome.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void setCognomeCambiaSoloIlCognome() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        d.setCognome("Verdi");
        assertEquals("Verdi", d.getCognome());
        assertEquals("Mario", d.getNome());
        assertEquals("m.rossi@unisa.it", d.getEmail());
    }
 
    /**
     * @brief Due docenti con la stessa e-mail scritta con maiuscole diverse sono uguali e hanno lo stesso hashCode.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void equalsIgnoraMaiuscole() {
        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("M.ROSSI@UNISA.IT", "Altro", "Nome");
        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
    }
 
    /**
     * @brief Due docenti con e-mail diverse non sono uguali.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void equalsEmailDiverse() {
        Docente d1 = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("l.bianchi@unisa.it", "Mario", "Rossi");
        assertNotEquals(d1, d2);
    }
 
    /**
     * @brief Un docente non è uguale a null né a un oggetto di un altro tipo.
     *
     * @pre nessuna.
     * @post Nessuno stato condiviso viene modificato: ogni test crea i propri docenti.
     */
    @Test
    public void equalsConNullEAltroTipo() {
        Docente d = new Docente("m.rossi@unisa.it", "Mario", "Rossi");
        assertNotEquals(null, d);
        assertNotEquals("m.rossi@unisa.it", d);
        assertEquals(d, d);
    }
 
}
 