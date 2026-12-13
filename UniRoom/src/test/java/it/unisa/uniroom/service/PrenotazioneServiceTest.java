package it.unisa.uniroom.service;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.SovrapposizioneException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import it.unisa.uniroom.persistence.ArchivioRepository;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Test unitari per la classe di servizio {@link PrenotazioneService}.
 *
 * Verifica in isolamento dal file system (tramite uno stub in memoria di
 * {@link ArchivioRepository}) tutti i casi di test previsti dalla specifica dei
 * requisiti: ricerca di aule disponibili ({@code TC-PRE-01}, {@code TC-PRE-02}),
 * inserimento singolo e ricorrente ({@code TC-PRE-03}..{@code TC-PRE-05}),
 * rilevamento di conflitti di aula e docente e atomicità delle serie
 * ({@code TC-PRE-06}..{@code TC-PRE-08}), regole temporali e di validazione
 * ({@code TC-PRE-09a..09d}, {@code TC-DAT-01}, {@code TC-DAT-05}), ordinamento
 * e filtri ({@code TC-PRE-10}, {@code TC-PRE-11}), cancellazione singola e di
 * occorrenze future ({@code TC-PRE-13}..{@code TC-PRE-16}) e gestione degli
 * errori di salvataggio ({@code TC-PER-05}).
 *
 * @see PrenotazioneService
 * @see ControlloSovrapposizioni
 * @see ArchivioRepository
 *
 * @author Giovanni Carillo
 */
public class PrenotazioneServiceTest {

    /**
     * @brief Implementazione fittizia in memoria di {@link ArchivioRepository} per i test unitari.
     *
     * Consente di contare il numero di salvataggi effettuati dal service senza
     * accedere al disco e di simulare un errore di I/O su richiesta ({@code TC-PER-05}).
     *
     * @see ArchivioRepository
     */
    private static class RepositoryFinto implements ArchivioRepository {

        /** @brief Contatore delle invocazioni andate a buon fine del metodo {@link #salva(Archivio)}. */
        int numeroSalvataggi = 0;

        /** @brief Flag che, se attivo, forza il lancio di {@link PersistenzaException} durante il salvataggio. */
        boolean fallisciSalvataggio = false;

        /**
         * @brief Restituisce un archivio vuoto in memoria.
         *
         * @return nuova istanza vuota di {@link Archivio}.
         */
        @Override
        public Archivio carica() {
            return new Archivio();
        }

        /**
         * @brief Simula il salvataggio dell'archivio incrementando il contatore o sollevando un errore.
         *
         * @param archivio archivio da salvare.
         * @throws PersistenzaException se {@code fallisciSalvataggio} è impostato a {@code true}.
         */
        @Override
        public void salva(Archivio archivio) throws PersistenzaException {
            if (fallisciSalvataggio) {
                throw new PersistenzaException(new File("archivio_test.dat"), new IOException("Errore scrittura"));
            }
            numeroSalvataggi++;
        }
    }

    /** @brief Archivio in memoria popolato prima di ogni test con aule e docenti di prova. */
    private Archivio archivio;

    /** @brief Repository fittizio usato per intercettare e verificare i salvataggi. */
    private RepositoryFinto repository;

    /** @brief Istanza del servizio di gestione prenotazioni sottoposta a test. */
    private PrenotazioneService service;

    /** @brief Istante corrente fisso usato come riferimento deterministico nei test temporali. */
    private LocalDateTime adesso;

    /** @brief Data futura di riferimento rispetto ad {@code adesso} usata per le prenotazioni valide. */
    private LocalDate dataFutura;

    /**
     * @brief Inizializza un ambiente di test pulito prima dell'esecuzione di ciascun caso di test.
     *
     * Crea un {@link Archivio} con due aule ({@code F3} da 300 posti e {@code A1} da 50 posti)
     * e due docenti, istanzia {@link RepositoryFinto}, {@link ControlloSovrapposizioni} e
     * {@link PrenotazioneService}, e fissa l'istante di riferimento {@code adesso}.
     *
     * @post {@code archivio}, {@code repository}, {@code service}, {@code adesso} e {@code dataFutura} sono inizializzati.
     */
    @BeforeEach
    void setUp() {
        archivio = new Archivio();
        archivio.aggiungiAula(new Aula("F3", "Aula Magna", "Edificio F", 0, 300));
        archivio.aggiungiAula(new Aula("A1", "Lab Informatica", "Edificio E", 1, 50));
        archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
        archivio.aggiungiDocente(new Docente("l.bianchi@unisa.it", "Laura", "Bianchi"));

        repository = new RepositoryFinto();
        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        service = new PrenotazioneService(archivio, repository, controllo);

        adesso = LocalDateTime.of(2026, 12, 10, 8, 30);
        dataFutura = LocalDate.of(2026, 12, 15);
    }

    /**
     * @brief Verifica la ricerca delle aule disponibili con fasce occupate, parzialmente sovrapposte e adiacenti ({@code TC-PRE-01}).
     *
     * Controlla che un'aula prenotata in {@code [09:00, 11:00)} sia esclusa per
     * richieste sovrapposte, ma risulti disponibile per la fascia immediatamente
     * adiacente {@code [11:00, 13:00)} ({@code AS-03}), con risultati ordinati per codice aula.
     *
     * @throws Exception se si verificano errori inattesi durante la preparazione del test.
     */
    @Test
    void testCercaAuleDisponibiliLibereOccupateEAdiacenti() throws Exception {
        service.inserisciPrenotazione("F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Ingegneria del Software", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);

        List<Aula> libereStessoOrario = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), null);
        assertEquals(1, libereStessoOrario.size());
        assertEquals("A1", libereStessoOrario.get(0).getCodice());

        List<Aula> libereParziale = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(10, 30), LocalTime.of(12, 0), "");
        assertEquals(1, libereParziale.size());
        assertEquals("A1", libereParziale.get(0).getCodice());

        // Fascia adiacente [11:00, 13:00): sia A1 sia F3 sono disponibili e ordinate per codice (AS-03)
        List<Aula> libereAdiacenti = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(11, 0), LocalTime.of(13, 0), null);
        assertEquals(2, libereAdiacenti.size());
        assertEquals("A1", libereAdiacenti.get(0).getCodice());
        assertEquals("F3", libereAdiacenti.get(1).getCodice());
    }

    /**
     * @brief Verifica il filtro per capienza minima, il caso di nessun risultato e la validazione della data ({@code TC-PRE-02}).
     *
     * @throws Exception se si verificano errori inattesi durante la ricerca.
     */
    @Test
    void testCercaAuleDisponibiliConCapienzaMinimaENessunRisultato() throws Exception {
        List<Aula> capienza200 = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), "200");
        assertEquals(1, capienza200.size());
        assertEquals("F3", capienza200.get(0).getCodice());

        List<Aula> capienza500 = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), "500");
        assertTrue(capienza500.isEmpty());

        assertThrows(ValidazioneException.class, () -> service.cercaAuleDisponibili(
                null, LocalTime.of(9, 0), LocalTime.of(11, 0), null));
    }

    /**
     * @brief Verifica l'inserimento di prenotazioni singole valide per tutti i valori di {@link TipoAttivita} ({@code TC-PRE-03}).
     *
     * Controlla inoltre la normalizzazione delle chiavi e la rimozione degli spazi
     * iniziali e finali dalla denominazione ({@code RF-DAT-01}), nonché il salvataggio
     * immediato ad ogni inserimento ({@code RF-PER-01}).
     *
     * @throws Exception se si verificano errori inattesi durante l'inserimento.
     */
    @Test
    void testInserisciPrenotazioneSingolaConTuttiITipiDiAttivita() throws Exception {
        int giornoOffset = 0;
        for (TipoAttivita tipo : TipoAttivita.values()) {
            Prenotazione p = service.inserisciPrenotazione(
                    " f3 ", " M.ROSSI@unisa.it ", tipo, "  Attività " + tipo + "  ",
                    dataFutura.plusDays(giornoOffset), LocalTime.of(9, 0), LocalTime.of(10, 0), adesso);

            assertNotNull(p.getId());
            assertEquals("F3", p.getCodiceAula());
            assertEquals("m.rossi@unisa.it", p.getEmailDocente());
            assertEquals(tipo, p.getTipoAttivita());
            assertEquals("Attività " + tipo, p.getDenominazione());
            assertFalse(p.faParteDiSerie());
            giornoOffset++;
        }

        assertEquals(TipoAttivita.values().length, service.elencaPrenotazioni(null, null).size());
        assertEquals(TipoAttivita.values().length, repository.numeroSalvataggi);
    }

    /**
     * @brief Verifica la generazione delle occorrenze settimanali di una serie ricorrente ({@code TC-PRE-04}).
     *
     * Controlla che tutte le occorrenze condividano lo stesso {@code idSerie} e la
     * stessa {@code dataTermine}, siano distanziate di 7 giorni, comportino un unico
     * salvataggio atomico sul repository e gestiscano anche il caso con una sola occorrenza.
     *
     * @throws Exception se si verificano errori inattesi durante l'inserimento della serie.
     */
    @Test
    void testInserisciSerieSettimanaleESerieDaUnaOccorrenza() throws Exception {
        LocalDate termine = dataFutura.plusWeeks(2);
        List<Prenotazione> serie = service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Ingegneria del Software",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), termine, adesso);

        assertEquals(3, serie.size());
        String idSerie = serie.get(0).getIdSerie();
        assertNotNull(idSerie);
        assertEquals(dataFutura, serie.get(0).getData());
        assertEquals(dataFutura.plusDays(7), serie.get(1).getData());
        assertEquals(dataFutura.plusDays(14), serie.get(2).getData());

        for (Prenotazione occ : serie) {
            assertEquals(idSerie, occ.getIdSerie());
            assertEquals(termine, occ.getDataTermine());
        }
        assertEquals(1, repository.numeroSalvataggi);

        // Serie con data di termine a meno di 7 giorni dalla data iniziale -> 1 sola occorrenza
        List<Prenotazione> serieSingola = service.inserisciSerie(
                "A1", "l.bianchi@unisa.it", TipoAttivita.SEMINARIO, "Cloud",
                dataFutura, LocalTime.of(15, 0), LocalTime.of(16, 0), dataFutura.plusDays(3), adesso);
        assertEquals(1, serieSingola.size());
        assertTrue(serieSingola.get(0).faParteDiSerie());
    }

    /**
     * @brief Verifica il rispetto del limite massimo di 53 occorrenze per una serie ricorrente ({@code TC-PRE-05}).
     *
     * Controlla che una serie da 54 occorrenze sollevi {@link ValidazioneException}
     * sul campo {@code dataTermine} lasciando invariato l'archivio, mentre una serie
     * da 53 occorrenze sia accettata.
     *
     * @throws Exception se si verificano errori inattesi nel caso valido a 53 occorrenze.
     */
    @Test
    void testInserisciSerieLimite53Occorrenze() throws Exception {
        ValidazioneException errore = assertThrows(ValidazioneException.class, () -> service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), dataFutura.plusWeeks(53), adesso));
        assertEquals("dataTermine", errore.getCampo());
        assertTrue(service.elencaPrenotazioni(null, null).isEmpty());

        List<Prenotazione> serie53 = service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Analisi",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), dataFutura.plusWeeks(52), adesso);
        assertEquals(53, serie53.size());
    }

    /**
     * @brief Verifica il rifiuto di prenotazioni con sovrapposizione di aula o di docente ({@code TC-PRE-06}, {@code TC-PRE-07}).
     *
     * Controlla che l'eccezione {@link SovrapposizioneException} distingua i conflitti
     * sull'aula da quelli sul docente impegnato in un'altra aula, e consenta invece
     * prenotazioni simultanee con aula e docente entrambi diversi.
     *
     * @throws Exception se si verificano errori inattesi nei casi validi.
     */
    @Test
    void testSovrapposizioneAulaEDocente() throws Exception {
        service.inserisciPrenotazione("F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                "Corso 1", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);

        // Stessa aula F3 con altro docente e fascia sovrapposta -> rifiutata
        SovrapposizioneException conflittoAula = assertThrows(SovrapposizioneException.class, () ->
                service.inserisciPrenotazione("F3", "l.bianchi@unisa.it", TipoAttivita.ESAME,
                        "Corso 2", dataFutura, LocalTime.of(10, 0), LocalTime.of(12, 0), adesso));
        assertEquals(1, conflittoAula.getConflittiAula().size());
        assertTrue(conflittoAula.getConflittiDocente().isEmpty());

        // Altra aula A1 ma stesso docente Rossi nella stessa fascia -> rifiutata
        SovrapposizioneException conflittoDocente = assertThrows(SovrapposizioneException.class, () ->
                service.inserisciPrenotazione("A1", "m.rossi@unisa.it", TipoAttivita.ESAME,
                        "Corso 3", dataFutura, LocalTime.of(9, 30), LocalTime.of(10, 30), adesso));
        assertTrue(conflittoDocente.getConflittiAula().isEmpty());
        assertEquals(1, conflittoDocente.getConflittiDocente().size());

        // Altra aula A1 e altro docente Bianchi nella stessa fascia -> ammessa
        Prenotazione valida = service.inserisciPrenotazione("A1", "l.bianchi@unisa.it",
                TipoAttivita.LEZIONE, "Corso 4", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);
        assertNotNull(valida);
    }

    /**
     * @brief Verifica l'atomicità dell'inserimento di una serie in presenza di conflitto su una singola data ({@code TC-PRE-08}).
     *
     * Controlla che, se anche una sola occorrenza della serie si sovrappone a una
     * prenotazione esistente, nessuna occorrenza venga aggiunta all'archivio né salvata.
     *
     * @throws Exception se si verificano errori inattesi nella preparazione del conflitto.
     */
    @Test
    void testInserisciSerieAtomicaInCasoDiConflitto() throws Exception {
        service.inserisciPrenotazione("F3", "l.bianchi@unisa.it", TipoAttivita.ESAME,
                "Esame singolo", dataFutura.plusWeeks(1), LocalTime.of(10, 0), LocalTime.of(12, 0), adesso);
        int salvataggiPrima = repository.numeroSalvataggi;

        SovrapposizioneException ex = assertThrows(SovrapposizioneException.class, () ->
                service.inserisciSerie("F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE,
                        "Ciclo lezioni", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0),
                        dataFutura.plusWeeks(2), adesso));

        assertEquals(1, ex.getConflittiAula().size());
        assertEquals(1, service.elencaPrenotazioni(null, null).size());
        assertEquals(salvataggiPrima, repository.numeroSalvataggi);
    }

    /**
     * @brief Verifica le regole temporali, i campi obbligatori e l'esistenza di aula e docente ({@code TC-PRE-09a..09d}, {@code TC-DAT-01}, {@code TC-DAT-05}).
     *
     * Controlla il rifiuto di date o orari nel passato, intervalli con fine non
     * successiva all'inizio, minuti non multipli di 15, {@code dataTermine} precedente
     * alla data iniziale, campi vuoti o nulli e chiavi di aula o docente inesistenti.
     */
    @Test
    void testRegoleTemporaliEValidazioneCampi() {
        // TC-PRE-09a: prenotazione nel passato rifiutata
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 9), LocalTime.of(9, 0), LocalTime.of(11, 0), adesso));
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                LocalDate.of(2026, 12, 10), LocalTime.of(8, 0), LocalTime.of(10, 0), adesso));

        // TC-PRE-09b: ora di fine uguale o precedente all'inizio
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(11, 0), LocalTime.of(11, 0), adesso));
        assertThrows(ValidazioneException.class, () -> service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(12, 0), LocalTime.of(10, 0), null));

        // TC-PRE-09c: minuti non multipli di 15
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 10), LocalTime.of(10, 30), adesso));
        assertThrows(ValidazioneException.class, () -> service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(9, 0), LocalTime.of(10, 25), null));

        // TC-PRE-09d: data di termine precedente alla data iniziale
        assertThrows(ValidazioneException.class, () -> service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), dataFutura.minusDays(1), adesso));

        // TC-DAT-01 e TC-DAT-05: campi vuoti/nulli e aula o docente inesistenti
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "   ", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso));
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso));
        assertThrows(ValidazioneException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), null));

        assertThrows(ElementoNonTrovatoException.class, () -> service.inserisciPrenotazione(
                "Z99", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso));
        assertThrows(ElementoNonTrovatoException.class, () -> service.inserisciPrenotazione(
                "F3", "inesistente@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso));
    }

    /**
     * @brief Verifica l'ordinamento e i filtri combinati di {@link PrenotazioneService#elencaPrenotazioni(String, String)} ({@code TC-PRE-10}, {@code TC-PRE-11}).
     *
     * Controlla l'elenco completo ordinato, il filtro per sola aula, il filtro per
     * solo docente e la combinazione in AND di entrambi i filtri.
     *
     * @throws Exception se si verificano errori inattesi durante l'inserimento dei dati di prova.
     */
    @Test
    void testElencaPrenotazioniOrdinamentoEFiltri() throws Exception {
        Prenotazione pGiorno2 = service.inserisciPrenotazione("F3", "m.rossi@unisa.it",
                TipoAttivita.LEZIONE, "Lezione 2", dataFutura.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);
        Prenotazione pGiorno1F3 = service.inserisciPrenotazione("F3", "l.bianchi@unisa.it",
                TipoAttivita.ESAME, "Esame 1", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);
        Prenotazione pGiorno1A1 = service.inserisciPrenotazione("A1", "m.rossi@unisa.it",
                TipoAttivita.RIUNIONE, "Riunione 1", dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), adesso);

        List<Prenotazione> tutte = service.elencaPrenotazioni(null, null);
        assertEquals(3, tutte.size());
        assertEquals(pGiorno1A1, tutte.get(0));
        assertEquals(pGiorno1F3, tutte.get(1));
        assertEquals(pGiorno2, tutte.get(2));

        assertEquals(2, service.elencaPrenotazioni("F3", null).size());
        assertEquals(2, service.elencaPrenotazioni(null, "m.rossi@unisa.it").size());

        List<Prenotazione> filtroCombinato = service.elencaPrenotazioni("F3", "m.rossi@unisa.it");
        assertEquals(1, filtroCombinato.size());
        assertEquals(pGiorno2, filtroCombinato.get(0));
    }

    /**
     * @brief Verifica la cancellazione di una singola prenotazione e la liberazione immediata dell'aula ({@code TC-PRE-13}, {@code TC-PRE-15}).
     *
     * Controlla che la cancellazione rimuova soltanto l'occorrenza indicata (anche se
     * parte di una serie), renda subito disponibile l'aula nella fascia liberata e
     * sollevi {@link ElementoNonTrovatoException} per identificativi inesistenti o vuoti.
     *
     * @throws Exception se si verificano errori inattesi durante l'inserimento o la cancellazione.
     */
    @Test
    void testCancellaPrenotazioneSingolaELiberaAula() throws Exception {
        List<Prenotazione> serie = service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), dataFutura.plusWeeks(1), adesso);
        assertEquals(2, serie.size());

        service.cancellaPrenotazione(serie.get(0).getId());

        List<Prenotazione> rimaste = service.elencaPrenotazioni(null, null);
        assertEquals(1, rimaste.size());
        assertEquals(serie.get(1).getId(), rimaste.get(0).getId());

        // Nella data cancellata F3 torna subito disponibile
        List<Aula> disponibili = service.cercaAuleDisponibili(
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), null);
        assertEquals(2, disponibili.size());

        assertThrows(ElementoNonTrovatoException.class, () -> service.cancellaPrenotazione("ID_INESISTENTE"));
        assertThrows(ElementoNonTrovatoException.class, () -> service.cancellaPrenotazione(""));
    }

    /**
     * @brief Verifica la cancellazione delle sole occorrenze future di una serie e i casi senza modifiche ({@code TC-PRE-14}, {@code TC-PRE-16}).
     *
     * Controlla che le occorrenze già iniziate o concluse vengano preservate mantenendo
     * la {@code dataTermine} originaria ({@code AS-11}), e che nessun salvataggio venga
     * eseguito quando non ci sono occorrenze future o la prenotazione è singola.
     *
     * @throws Exception se si verificano errori inattesi durante le operazioni valide.
     */
    @Test
    void testCancellaOccorrenzeFutureECasiSenzaModifica() throws Exception {
        LocalDate termineOriginario = dataFutura.plusWeeks(3);
        List<Prenotazione> serie = service.inserisciSerie(
                "F3", "m.rossi@unisa.it", TipoAttivita.LEZIONE, "Corso",
                dataFutura, LocalTime.of(9, 0), LocalTime.of(11, 0), termineOriginario, adesso);
        assertEquals(4, serie.size());

        // Istante tra la 2a e la 3a occorrenza -> 2 passate e 2 future
        LocalDateTime istanteIntermedio = LocalDateTime.of(dataFutura.plusWeeks(1), LocalTime.of(12, 0));
        List<Prenotazione> future = service.occorrenzeFuture(serie.get(0).getId(), istanteIntermedio);
        assertEquals(2, future.size());

        int rimosse = service.cancellaOccorrenzeFuture(serie.get(0).getId(), istanteIntermedio);
        assertEquals(2, rimosse);
        assertEquals(2, service.elencaPrenotazioni(null, null).size());
        assertEquals(termineOriginario, archivio.trovaPrenotazione(serie.get(0).getId()).getDataTermine());

        // TC-PRE-16: serie ormai priva di occorrenze future o prenotazione singola -> nessuna modifica e nessun salvataggio
        Prenotazione singola = service.inserisciPrenotazione("A1", "l.bianchi@unisa.it",
                TipoAttivita.ALTRO, "Singola", dataFutura.plusDays(2), LocalTime.of(14, 0), LocalTime.of(15, 0), adesso);
        int salvataggiPrima = repository.numeroSalvataggi;

        assertEquals(0, service.cancellaOccorrenzeFuture(serie.get(0).getId(), istanteIntermedio));
        assertTrue(service.occorrenzeFuture(singola.getId(), adesso).isEmpty());
        assertEquals(0, service.cancellaOccorrenzeFuture(singola.getId(), adesso));
        assertEquals(salvataggiPrima, repository.numeroSalvataggi);

        assertThrows(ElementoNonTrovatoException.class, () -> service.occorrenzeFuture("INESISTENTE", adesso));
    }

    /**
     * @brief Verifica che in caso di errore di persistenza la modifica resti comunque in memoria ({@code TC-PER-05}, {@code RF-PER-05}).
     *
     * Simula il fallimento di {@code repository.salva(archivio)} e controlla che
     * venga propagata {@link PersistenzaException} senza perdere la prenotazione
     * appena registrata nell'archivio in memoria.
     */
    @Test
    void testErroreDiSalvataggioMantieneModificaInMemoria() {
        repository.fallisciSalvataggio = true;

        assertThrows(PersistenzaException.class, () -> service.inserisciPrenotazione(
                "F3", "m.rossi@unisa.it", TipoAttivita.RIUNIONE, "Consiglio",
                dataFutura, LocalTime.of(15, 0), LocalTime.of(17, 0), adesso));

        assertEquals(1, service.elencaPrenotazioni("F3", "m.rossi@unisa.it").size());
    }

}
    