package it.unisa.uniroom.service;
 
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * @brief Test di unità della classe Validatore.
 *
 * Ogni metodo pubblico è provato con un valore valido e con i valori limite.
 *
 * @author StefaniaFriello
 */
public class ValidatoreTest {
 
    /** @brief Istante "corrente" fisso usato nei test sulle prenotazioni. */
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 3, 10, 10, 0);
 
    /**
     * @brief Crea una stringa di n caratteri uguali (utile per i limiti di lunghezza).
     *
     * @param n numero di caratteri.
     * @return una stringa di n lettere 'a'.
     *
     * @pre n >= 0
     * @post Il risultato ha esattamente n caratteri.
     */
    private static String testoLungo(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append('a');
        }
        return sb.toString();
    }
 
    // ---------------- normalizza ----------------
 
    /**
     * @brief normalizza toglie gli spazi iniziali e finali.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void normalizzaTogliSpazi() {
        assertEquals("Rossi", Validatore.normalizza("  Rossi  "));
    }
 
    /**
     * @brief normalizza con null restituisce null.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void normalizzaNull() {
        assertNull(Validatore.normalizza(null));
    }
 
    // ---------------- validaTesto ----------------
 
    /**
     * @brief validaTesto accetta un testo valido e lo restituisce normalizzato.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaTestoValidoRestituisceTestoNormalizzato() throws ValidazioneException {
        assertEquals("Mario", Validatore.validaTesto("  Mario ", "nome", 50));
    }
 
    /**
     * @brief validaTesto rifiuta un testo vuoto e indica il campo sbagliato.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaTestoVuotoRifiutato() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaTesto("", "nome", 50));
        assertEquals("nome", e.getCampo());
    }
 
    /**
     * @brief validaTesto rifiuta un testo fatto solo di spazi.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaTestoSoloSpaziRifiutato() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaTesto("   ", "nome", 50));
    }
 
    /**
     * @brief validaTesto rifiuta null.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaTestoNullRifiutato() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaTesto(null, "nome", 50));
    }
 
    /**
     * @brief validaTesto accetta la lunghezza massima e rifiuta un carattere in più.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaTestoLimiteLunghezza() throws ValidazioneException {
        assertEquals(50, Validatore.validaTesto(testoLungo(50), "nome", 50).length());
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaTesto(testoLungo(51), "nome", 50));
    }
 
    // ---------------- validaIntero ----------------
 
    /**
     * @brief validaIntero converte un numero valido.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaInteroValido() throws ValidazioneException {
        assertEquals(3, Validatore.validaIntero(" 3 ", "piano", -5, 30));
    }
 
    /**
     * @brief validaIntero accetta i due estremi dell'intervallo e rifiuta i valori subito fuori.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaInteroLimiti() throws ValidazioneException {
        assertEquals(-5, Validatore.validaIntero("-5", "piano", -5, 30));
        assertEquals(30, Validatore.validaIntero("30", "piano", -5, 30));
        assertThrows(ValidazioneException.class, () -> Validatore.validaIntero("-6", "piano", -5, 30));
        assertThrows(ValidazioneException.class, () -> Validatore.validaIntero("31", "piano", -5, 30));
    }
 
    /**
     * @brief validaIntero rifiuta un testo non numerico.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaInteroNonNumerico() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaIntero("dieci", "capienza", 1, 1000));
        assertEquals("capienza", e.getCampo());
    }
 
    /**
     * @brief validaIntero rifiuta un campo vuoto.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaInteroVuoto() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaIntero("", "piano", -5, 30));
    }
 
    // ---------------- validaCodiceAula ----------------
 
    /**
     * @brief validaCodiceAula accetta lettere, cifre e trattino.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCodiceAulaValido() throws ValidazioneException {
        assertEquals("P3-12", Validatore.validaCodiceAula(" P3-12 "));
    }
 
    /**
     * @brief validaCodiceAula rifiuta caratteri non ammessi come underscore e spazio.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCodiceAulaCaratteriNonAmmessi() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaCodiceAula("A_1"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaCodiceAula("A 1"));
    }
 
    /**
     * @brief validaCodiceAula accetta 10 caratteri e rifiuta 11.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCodiceAulaLimiteLunghezza() throws ValidazioneException {
        assertEquals(10, Validatore.validaCodiceAula(testoLungo(10)).length());
        assertThrows(ValidazioneException.class, () -> Validatore.validaCodiceAula(testoLungo(11)));
    }
 
    // ---------------- validaAula ----------------
 
    /**
     * @brief validaAula accetta un'aula con tutti i dati validi.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaAulaValida() {
        assertDoesNotThrow(() -> Validatore.validaAula("P3", "Aula Magna", "Edificio F", "0", "200"));
    }
 
    /**
     * @brief validaAula rifiuta una capienza fuori dall'intervallo ammesso.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaAulaCapienzaFuoriLimite() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaAula("P3", "Aula Magna", "Edificio F", "0", "1001"));
        assertEquals("capienza", e.getCampo());
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaAula("P3", "Aula Magna", "Edificio F", "0", "0"));
    }
 
    /**
     * @brief validaAula rifiuta un edificio vuoto.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaAulaEdificioVuoto() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaAula("P3", "Aula Magna", "", "0", "200"));
        assertEquals("edificio", e.getCampo());
    }
 
    // ---------------- validaCapienzaMinima ----------------
 
    /**
     * @brief validaCapienzaMinima con campo vuoto restituisce null (nessun filtro).
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCapienzaMinimaVuotaRestituisceNull() throws ValidazioneException {
        assertNull(Validatore.validaCapienzaMinima("  "));
        assertNull(Validatore.validaCapienzaMinima(null));
    }
 
    /**
     * @brief validaCapienzaMinima converte un valore valido.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCapienzaMinimaValida() throws ValidazioneException {
        assertEquals(Integer.valueOf(50), Validatore.validaCapienzaMinima("50"));
    }
 
    /**
     * @brief validaCapienzaMinima rifiuta un valore fuori intervallo o non numerico.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaCapienzaMinimaFuoriIntervallo() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaCapienzaMinima("0"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaCapienzaMinima("abc"));
    }
 
    // ---------------- validaEmail ----------------
 
    /**
     * @brief validaEmail accetta un'e-mail ben formata.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaEmailValida() throws ValidazioneException {
        assertEquals("mario.rossi@unisa.it", Validatore.validaEmail(" mario.rossi@unisa.it "));
        assertEquals("a@b", Validatore.validaEmail("a@b"));
    }
 
    /**
     * @brief validaEmail rifiuta e-mail senza @, con più @ o con una parte vuota.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaEmailFormatoNonValido() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaEmail("mario.unisa.it"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaEmail("@unisa.it"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaEmail("mario@"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaEmail("ma@rio@unisa.it"));
    }
 
    /**
     * @brief validaEmail accetta 100 caratteri e rifiuta 101.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaEmailLimiteLunghezza() throws ValidazioneException {
        String email100 = testoLungo(94) + "@b.com";   // 94 + 6 = 100 caratteri
        String email101 = testoLungo(95) + "@b.com";   // 101 caratteri
        assertEquals(100, Validatore.validaEmail(email100).length());
        assertThrows(ValidazioneException.class, () -> Validatore.validaEmail(email101));
    }
 
    /**
     * @brief validaEmail rifiuta un'e-mail vuota.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaEmailVuota() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaEmail(""));
        assertEquals("email", e.getCampo());
    }
 
    // ---------------- validaDocente ----------------
 
    /**
     * @brief validaDocente accetta un docente con tutti i dati validi.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDocenteValido() {
        assertDoesNotThrow(() -> Validatore.validaDocente("m.rossi@unisa.it", "Mario", "Rossi"));
    }
 
    /**
     * @brief validaDocente indica nell'eccezione il campo non valido.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDocenteIndicaCampoSbagliato() {
        ValidazioneException e1 = assertThrows(ValidazioneException.class,
                () -> Validatore.validaDocente("m.rossi@unisa.it", "", "Rossi"));
        assertEquals("nome", e1.getCampo());
 
        ValidazioneException e2 = assertThrows(ValidazioneException.class,
                () -> Validatore.validaDocente("m.rossi@unisa.it", "Mario", testoLungo(51)));
        assertEquals("cognome", e2.getCampo());
    }
 
    // ---------------- validaData ----------------
 
    /**
     * @brief validaData converte una data valida nel formato gg/mm/aaaa.
     *
     * @throws ValidazioneException se il Validatore rifiuta un valore valido (in quel caso il test fallisce).
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDataValida() throws ValidazioneException {
        assertEquals(LocalDate.of(2027, 2, 28), Validatore.validaData("28/02/2027"));
    }
 
    /**
     * @brief validaData rifiuta una data che non esiste nel calendario.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDataInesistente() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaData("31/02/2027"));
    }
 
    /**
     * @brief validaData rifiuta una data in un formato diverso da gg/mm/aaaa.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDataFormatoSbagliato() {
        assertThrows(ValidazioneException.class, () -> Validatore.validaData("2027-02-28"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaData(""));
    }
 
    // ---------------- validaFascia ----------------
 
    /**
     * @brief validaFascia accetta una fascia valida.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaFasciaValida() {
        assertDoesNotThrow(() -> Validatore.validaFascia(LocalTime.of(9, 0), LocalTime.of(11, 15)));
        assertDoesNotThrow(() -> Validatore.validaFascia(LocalTime.of(0, 0), LocalTime.of(23, 45)));
    }
 
    /**
     * @brief validaFascia rifiuta orari con minuti non multipli di 15.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaFasciaMinutiNonMultipliDi15() {
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(LocalTime.of(9, 10), LocalTime.of(10, 0)));
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(LocalTime.of(9, 0), LocalTime.of(10, 25)));
    }
 
    /**
     * @brief validaFascia rifiuta una fascia in cui la fine non è dopo l'inizio.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaFasciaFineNonDopoInizio() {
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(LocalTime.of(10, 0), LocalTime.of(10, 0)));
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(LocalTime.of(11, 0), LocalTime.of(10, 0)));
    }
 
    /**
     * @brief validaFascia rifiuta una fascia che non sta nella giornata e un orario mancante.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaFasciaFuoriIntervallo() {
        // l'inizio alle 23:45 non lascia spazio per una fine valida
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(LocalTime.of(23, 45), LocalTime.of(23, 45)));
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaFascia(null, LocalTime.of(10, 0)));
    }
 
    // ---------------- validaPrenotazione ----------------
 
    /**
     * @brief validaPrenotazione accetta una prenotazione futura con dati validi.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaPrenotazioneValida() {
        assertDoesNotThrow(() -> Validatore.validaPrenotazione(TipoAttivita.LEZIONE, "Analisi I",
                LocalDate.of(2027, 3, 11), LocalTime.of(9, 0), LocalTime.of(11, 0), ADESSO));
    }
 
    /**
     * @brief validaPrenotazione accetta una prenotazione che inizia esattamente adesso.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaPrenotazioneAdessoEsattoAmmessa() {
        assertDoesNotThrow(() -> Validatore.validaPrenotazione(TipoAttivita.ESAME, "Esame",
                LocalDate.of(2027, 3, 10), LocalTime.of(10, 0), LocalTime.of(11, 0), ADESSO));
    }
 
    /**
     * @brief validaPrenotazione rifiuta una prenotazione nel passato.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaPrenotazioneNelPassatoRifiutata() {
        // data passata
        assertThrows(ValidazioneException.class, () -> Validatore.validaPrenotazione(TipoAttivita.LEZIONE,
                "Analisi I", LocalDate.of(2027, 3, 9), LocalTime.of(9, 0), LocalTime.of(11, 0), ADESSO));
        // oggi, ma ora già passata
        assertThrows(ValidazioneException.class, () -> Validatore.validaPrenotazione(TipoAttivita.LEZIONE,
                "Analisi I", LocalDate.of(2027, 3, 10), LocalTime.of(9, 45), LocalTime.of(11, 0), ADESSO));
    }
 
    /**
     * @brief validaPrenotazione accetta una denominazione di 100 caratteri e rifiuta 101.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaPrenotazioneDenominazioneLimite() {
        assertDoesNotThrow(() -> Validatore.validaPrenotazione(TipoAttivita.ALTRO, testoLungo(100),
                LocalDate.of(2027, 3, 11), LocalTime.of(9, 0), LocalTime.of(10, 0), ADESSO));
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaPrenotazione(TipoAttivita.ALTRO, testoLungo(101),
                        LocalDate.of(2027, 3, 11), LocalTime.of(9, 0), LocalTime.of(10, 0), ADESSO));
        assertEquals("denominazione", e.getCampo());
    }
 
    /**
     * @brief validaPrenotazione rifiuta una prenotazione senza tipo di attività.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaPrenotazioneTipoMancante() {
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaPrenotazione(null, "Analisi I",
                        LocalDate.of(2027, 3, 11), LocalTime.of(9, 0), LocalTime.of(10, 0), ADESSO));
        assertEquals("tipoAttivita", e.getCampo());
    }
 
    // ---------------- validaDataTermine ----------------
 
    /**
     * @brief validaDataTermine accetta una data di termine uguale o successiva alla prima occorrenza.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDataTermineValida() {
        LocalDate inizio = LocalDate.of(2027, 3, 1);
        assertDoesNotThrow(() -> Validatore.validaDataTermine(inizio, inizio));
        assertDoesNotThrow(() -> Validatore.validaDataTermine(inizio, LocalDate.of(2027, 6, 1)));
    }
 
    /**
     * @brief validaDataTermine rifiuta una data di termine precedente alla prima occorrenza o mancante.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaDataTermineNonValida() {
        LocalDate inizio = LocalDate.of(2027, 3, 1);
        assertThrows(ValidazioneException.class,
                () -> Validatore.validaDataTermine(inizio, LocalDate.of(2027, 2, 28)));
        assertThrows(ValidazioneException.class, () -> Validatore.validaDataTermine(inizio, null));
    }
 
    // ---------------- validaNumeroOccorrenze ----------------
 
    /**
     * @brief validaNumeroOccorrenze accetta 53 occorrenze e rifiuta 54, indicando il campo "dataTermine".
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaNumeroOccorrenzeLimite() {
        assertDoesNotThrow(() -> Validatore.validaNumeroOccorrenze(53));
        ValidazioneException e = assertThrows(ValidazioneException.class,
                () -> Validatore.validaNumeroOccorrenze(54));
        assertEquals("dataTermine", e.getCampo());
    }
 
    // ---------------- validaArchivio ----------------
 
    /**
     * @brief Crea un archivio valido con un'aula, un docente e una prenotazione.
     *
     * @return l'archivio creato.
     *
     * @pre nessuna.
     * @post L'archivio contiene un'aula, un docente e una prenotazione che li collega.
     */
    private Archivio archivioValido() {
        Archivio a = new Archivio();
        a.aggiungiAula(new Aula("P3", "Aula Magna", "Edificio F", 0, 200));
        a.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        a.aggiungiPrenotazioni(Arrays.asList(new Prenotazione("P1", "P3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Analisi I", LocalDate.of(2020, 1, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
        return a;
    }
 
    /**
     * @brief validaArchivio accetta un archivio coerente.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaArchivioValido() {
        // contiene anche una prenotazione passata: al caricamento è ammessa
        assertDoesNotThrow(() -> Validatore.validaArchivio(archivioValido()));
    }
 
    /**
     * @brief validaArchivio accetta un archivio vuoto.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaArchivioVuoto() {
        assertDoesNotThrow(() -> Validatore.validaArchivio(new Archivio()));
    }
 
    /**
     * @brief validaArchivio rifiuta una prenotazione che fa riferimento a un docente non presente.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaArchivioDocenteInesistente() {
        Archivio a = archivioValido();
        a.aggiungiPrenotazioni(Arrays.asList(new Prenotazione("P2", "P3", "nessuno@unisa.it",
                TipoAttivita.ESAME, "Esame", LocalDate.of(2027, 5, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
        assertThrows(ValidazioneException.class, () -> Validatore.validaArchivio(a));
    }
 
    /**
     * @brief validaArchivio rifiuta una prenotazione che fa riferimento a un'aula non presente.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaArchivioAulaInesistente() {
        Archivio a = archivioValido();
        a.aggiungiPrenotazioni(Arrays.asList(new Prenotazione("P2", "X99", "m.rossi@unisa.it",
                TipoAttivita.ESAME, "Esame", LocalDate.of(2027, 5, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0))));
        assertThrows(ValidazioneException.class, () -> Validatore.validaArchivio(a));
    }
 
    /**
     * @brief validaArchivio rifiuta un archivio con un docente dai dati non validi.
     *
     * @pre nessuna.
     * @post Nessuno stato viene modificato: Validatore ha solo metodi statici.
     */
    @Test
    public void validaArchivioDocenteNonValido() {
        Archivio a = archivioValido();
        a.aggiungiDocente(new Docente("email-senza-chiocciola", "Luca", "Bianchi"));
        assertThrows(ValidazioneException.class, () -> Validatore.validaArchivio(a));
    }
 
}
 