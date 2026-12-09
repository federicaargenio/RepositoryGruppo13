package it.unisa.uniroom.service;
 
import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import it.unisa.uniroom.persistence.ArchivioRepository;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe DocenteService.
 *
 * Usa un Archivio vero e un repository finto (RepositoryFinto) che non scrive
 * su file: conta i salvataggi e, se richiesto, simula un errore di scrittura.
 *
 * @author StefaniaFriello
 */
public class DocenteServiceTest {
 
    /**
     * @brief Repository finto usato al posto di FileArchivioRepository.
     */
    private static class RepositoryFinto implements ArchivioRepository {
 
        /** @brief Numero di chiamate a salva(). */
        int salvataggi = 0;
 
        /** @brief Se true, salva() simula un errore di scrittura. */
        boolean fallisci = false;
 
        /**
         * @brief Restituisce un archivio vuoto, senza leggere file.
         *
         * @return un nuovo archivio vuoto.
         *
         * @pre nessuna.
         * @post Nessun file viene letto.
         */
        @Override
        public Archivio carica() {
            return new Archivio();
        }
 
        /**
         * @brief Conta il salvataggio, senza scrivere file.
         *
         * @param archivio archivio da salvare (non usato).
         * @throws PersistenzaException se fallisci è true.
         *
         * @pre nessuna.
         * @post salvataggi è aumentato di 1; nessun file viene scritto.
         */
        @Override
        public void salva(Archivio archivio) throws PersistenzaException {
            salvataggi++;
            if (fallisci) {
                throw new PersistenzaException(new File("archivio.dat"), new IOException("disco pieno"));
            }
        }
    }
 
    /** @brief Archivio in memoria usato dal service. */
    private Archivio archivio;
 
    /** @brief Repository finto che conta i salvataggi. */
    private RepositoryFinto repository;
 
    /** @brief Service sotto test. */
    private DocenteService service;
 
    /**
     * @brief Prepara un archivio vuoto, il repository finto e il service prima di ogni test.
     *
     * @pre nessuna.
     * @post archivio è vuoto, repository.salvataggi == 0 e service usa archivio e repository.
     */
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        repository = new RepositoryFinto();
        service = new DocenteService(archivio, repository);
    }
 
    /**
     * @brief Aggiunge all'archivio una prenotazione del docente indicato.
     *
     * @param id    identificativo della prenotazione.
     * @param email e-mail del docente.
     *
     * @pre id != null && email != null
     * @post L'archivio contiene una prenotazione in più per il docente indicato; il repository non viene usato.
     */
    private void aggiungiPrenotazione(String id, String email) {
        archivio.aggiungiPrenotazioni(Arrays.asList(new Prenotazione(id, "P3", email,
                TipoAttivita.LEZIONE, "Analisi I", LocalDate.of(2027, 3, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
    }
 
    // ---------------- inserisciDocente ----------------
 
    /**
     * @brief Un docente valido viene inserito con i dati normalizzati e l'archivio viene salvato una volta.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void inserisciDocenteValido() throws Exception {
        Docente d = service.inserisciDocente("  m.rossi@unisa.it ", " Mario ", " Rossi ");
 
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
        assertEquals(1, service.elencaDocenti().size());
        assertEquals(1, repository.salvataggi);
    }
 
    /**
     * @brief Un docente con un'e-mail già presente (anche con maiuscole diverse) viene rifiutato.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void inserisciDocenteDuplicatoConMaiuscoleDiverse() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        assertThrows(ElementoDuplicatoException.class,
                () -> service.inserisciDocente("M.ROSSI@unisa.it", "Marco", "Rossi"));
        assertEquals(1, service.elencaDocenti().size());
    }
 
    /**
     * @brief Con dati non validi viene lanciata ValidazioneException e l'archivio non cambia né viene salvato.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void inserisciDocenteNonValidoNonModificaArchivio() {
        assertThrows(ValidazioneException.class,
                () -> service.inserisciDocente("email-sbagliata", "Mario", "Rossi"));
        assertThrows(ValidazioneException.class,
                () -> service.inserisciDocente("m.rossi@unisa.it", "", "Rossi"));
 
        assertTrue(service.elencaDocenti().isEmpty());
        assertEquals(0, repository.salvataggi);
    }
 
    /**
     * @brief Se il salvataggio fallisce viene lanciata PersistenzaException ma il docente resta in memoria.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void inserisciDocenteSalvataggioFallitoRestaInMemoria() {
        repository.fallisci = true;
 
        assertThrows(PersistenzaException.class,
                () -> service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi"));
        assertNotNull(service.trovaDocente("m.rossi@unisa.it"));
    }
 
    // ---------------- modificaDocente ----------------
 
    /**
     * @brief La modifica aggiorna nome e cognome del docente e salva l'archivio.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void modificaDocenteCambiaNomeECognome() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        Docente d = service.modificaDocente("m.rossi@unisa.it", " Marco ", "Verdi");
 
        assertEquals("Marco", d.getNome());
        assertEquals("Verdi", d.getCognome());
        assertEquals("m.rossi@unisa.it", d.getEmail());
        assertEquals("Marco", service.trovaDocente("m.rossi@unisa.it").getNome());
    }
 
    /**
     * @brief Una modifica con dati non validi viene rifiutata e il docente resta com'era.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void modificaDocenteNonValidaNonCambiaNiente() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        // nome valido ma cognome vuoto: non deve cambiare neanche il nome
        assertThrows(ValidazioneException.class,
                () -> service.modificaDocente("m.rossi@unisa.it", "Marco", ""));
 
        Docente d = service.trovaDocente("m.rossi@unisa.it");
        assertEquals("Mario", d.getNome());
        assertEquals("Rossi", d.getCognome());
    }
 
    /**
     * @brief La modifica di un docente non presente lancia ElementoNonTrovatoException.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void modificaDocenteInesistente() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> service.modificaDocente("nessuno@unisa.it", "Mario", "Rossi"));
    }
 
    // ---------------- contaPrenotazioniCollegate e cancellaDocente ----------------
 
    /**
     * @brief Il conteggio restituisce il numero di prenotazioni collegate al docente.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void contaPrenotazioniCollegate() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        assertEquals(0, service.contaPrenotazioniCollegate("m.rossi@unisa.it"));
 
        aggiungiPrenotazione("P1", "m.rossi@unisa.it");
        aggiungiPrenotazione("P2", "m.rossi@unisa.it");
        assertEquals(2, service.contaPrenotazioniCollegate("M.Rossi@unisa.it"));
    }
 
    /**
     * @brief Il conteggio per un docente non presente lancia ElementoNonTrovatoException.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void contaPrenotazioniDocenteInesistente() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> service.contaPrenotazioniCollegate("nessuno@unisa.it"));
    }
 
    /**
     * @brief Un docente senza prenotazioni viene cancellato e l'archivio viene salvato.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cancellaDocenteSenzaPrenotazioni() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        service.cancellaDocente("m.rossi@unisa.it");
 
        assertNull(service.trovaDocente("m.rossi@unisa.it"));
        assertTrue(service.elencaDocenti().isEmpty());
    }
 
    /**
     * @brief Un docente con una prenotazione non viene cancellato (VincoloIntegritaException con conteggio 1).
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cancellaDocenteConUnaPrenotazione() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        aggiungiPrenotazione("P1", "m.rossi@unisa.it");
 
        VincoloIntegritaException e = assertThrows(VincoloIntegritaException.class,
                () -> service.cancellaDocente("m.rossi@unisa.it"));
        assertEquals(1, e.getNumeroPrenotazioni());
        assertNotNull(service.trovaDocente("m.rossi@unisa.it"));
    }
 
    /**
     * @brief Un docente con più prenotazioni non viene cancellato e l'eccezione riporta il numero esatto.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cancellaDocenteConPiuPrenotazioni() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        aggiungiPrenotazione("P1", "m.rossi@unisa.it");
        aggiungiPrenotazione("P2", "m.rossi@unisa.it");
        aggiungiPrenotazione("P3", "m.rossi@unisa.it");
 
        VincoloIntegritaException e = assertThrows(VincoloIntegritaException.class,
                () -> service.cancellaDocente("m.rossi@unisa.it"));
        assertEquals(3, e.getNumeroPrenotazioni());
    }
 
    /**
     * @brief La cancellazione di un docente non presente lancia ElementoNonTrovatoException.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cancellaDocenteInesistente() {
        assertThrows(ElementoNonTrovatoException.class,
                () -> service.cancellaDocente("nessuno@unisa.it"));
    }
 
    // ---------------- trovaDocente ----------------
 
    /**
     * @brief trovaDocente ignora maiuscole e spazi e restituisce null se il docente non c'è.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void trovaDocenteIgnoraMaiuscoleESpazi() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        assertNotNull(service.trovaDocente(" M.ROSSI@unisa.it "));
        assertNull(service.trovaDocente("nessuno@unisa.it"));
        assertNull(service.trovaDocente(null));
    }
 
    // ---------------- elencaDocenti ----------------
 
    /**
     * @brief L'elenco è ordinato per cognome e poi per nome, senza distinguere maiuscole e accenti.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void elencaDocentiOrdinatoPerCognomeENome() throws Exception {
        service.inserisciDocente("a@unisa.it", "Luca", "Rossi");
        service.inserisciDocente("b@unisa.it", "Anna", "rossi");      // omonimo, minuscolo
        service.inserisciDocente("c@unisa.it", "Paolo", "Àlvaro");    // accentato
        service.inserisciDocente("d@unisa.it", "Sara", "Bianchi");
 
        List<Docente> elenco = service.elencaDocenti();
 
        assertEquals("Àlvaro", elenco.get(0).getCognome());
        assertEquals("Bianchi", elenco.get(1).getCognome());
        assertEquals("Anna", elenco.get(2).getNome());   // rossi Anna prima di Rossi Luca
        assertEquals("Luca", elenco.get(3).getNome());
    }
 
    /**
     * @brief Con l'archivio vuoto l'elenco è vuoto.
     *
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void elencaDocentiVuoto() {
        assertNotNull(service.elencaDocenti());
        assertTrue(service.elencaDocenti().isEmpty());
    }
 
    // ---------------- cercaDocenti ----------------
 
    /**
     * @brief La ricerca per cognome trova anche una parte del cognome, senza distinguere maiuscole.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cercaDocentiPerCognomeParziale() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente("l.bianchi@unisa.it", "Luca", "Bianchi");
 
        List<Docente> trovati = service.cercaDocenti("OSS", null);
 
        assertEquals(1, trovati.size());
        assertEquals("Rossi", trovati.get(0).getCognome());
    }
 
    /**
     * @brief La ricerca per e-mail trova solo il docente con quell'e-mail esatta.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cercaDocentiPerEmailEsatta() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente("l.bianchi@unisa.it", "Luca", "Bianchi");
 
        assertEquals(1, service.cercaDocenti("", "L.BIANCHI@unisa.it").size());
        assertEquals(0, service.cercaDocenti("", "bianchi@unisa.it").size());   // non è uguale
    }
 
    /**
     * @brief Con cognome ed e-mail insieme vengono restituiti solo i docenti che soddisfano entrambi.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cercaDocentiCriteriCombinati() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente("l.rossi@unisa.it", "Luca", "Rossi");
 
        assertEquals(1, service.cercaDocenti("ros", "l.rossi@unisa.it").size());
        assertEquals(0, service.cercaDocenti("bianchi", "l.rossi@unisa.it").size());
    }
 
    /**
     * @brief Senza criteri la ricerca restituisce tutti i docenti.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cercaDocentiSenzaCriteriRestituisceTutti() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
        service.inserisciDocente("l.bianchi@unisa.it", "Luca", "Bianchi");
 
        assertEquals(2, service.cercaDocenti(null, null).size());
        assertEquals(2, service.cercaDocenti("  ", "").size());
    }
 
    /**
     * @brief Se nessun docente soddisfa i criteri la ricerca restituisce una lista vuota.
     *
     * @throws Exception se si verifica un errore inatteso (in quel caso il test fallisce).
     * @pre setUp() ha creato un archivio vuoto, il repository finto e il service.
     * @post Nessun file viene scritto: i salvataggi vanno al repository finto.
     */
    @Test
    public void cercaDocentiNessunRisultato() throws Exception {
        service.inserisciDocente("m.rossi@unisa.it", "Mario", "Rossi");
 
        List<Docente> trovati = service.cercaDocenti("Verdi", null);
        assertNotNull(trovati);
        assertTrue(trovati.isEmpty());
    }
 
}
 