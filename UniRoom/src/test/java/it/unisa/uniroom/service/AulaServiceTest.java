/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.persistence.ArchivioRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file AulaServiceTest.java
 * @class AulaServiceTest
 * @brief Suite di test unitari JUnit per la classe {@link AulaService}.
 *
 * Verifica tutte le operazioni CRUD sulle aule (inserimento, modifica, cancellazione),
 * la gestione delle eccezioni di validazione, duplicazione e assenza elemento,
 * nonché l'ordinamento e la ricerca multi-criterio in AND.
 *
 * @see it.unisa.uniroom.service.AulaService
 * @see it.unisa.uniroom.model.Aula
 *
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaServiceTest {

    /** Archivio in memoria utilizzato nei test. */
    private Archivio archivio;
    /** Stub di repository in memoria utilizzato nei test. */
    private ArchivioRepository repository;
    /** Istanza del service sotto test. */
    private AulaService service;

    /**
     * @brief Inizializza un archivio vuoto e uno stub di repository prima di ogni test.
     *
     * @pre nessuna.
     * @post Vengono create nuove istanze pulite di {@link Archivio}, {@link ArchivioRepository} e {@link AulaService}.
     */
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        repository = new ArchivioRepository() {
            @Override
            public Archivio carica() {
                return new Archivio();
            }

            @Override
            public void salva(Archivio archivio) {
                // Stub in memoria: nessuna scrittura su file durante i test
            }
        };
        service = new AulaService(archivio, repository);
    }

    /**
     * @brief Verifica il corretto inserimento di un'aula valida con normalizzazione dei testi.
     *
     * @throws Exception Se si verifica un errore inatteso durante il test.
     *
     * @pre nessuna.
     * @post L'aula viene salvata in archivio con spazi superflui rimossi ed è recuperabile tramite {@code trovaAula}.
     */
    @Test
    public void testInserisciETrovaAula() throws Exception {
        Aula inserita = service.inserisciAula(" F3 ", " Aula Magna ", " Edificio F ", "0", "250");
        assertNotNull(inserita);
        assertEquals("F3", inserita.getCodice());
        assertEquals("Aula Magna", inserita.getNome());
        assertEquals(250, inserita.getCapienza());

        Aula trovata = service.trovaAula("f3");
        assertNotNull(trovata);
        assertEquals("Aula Magna", trovata.getNome());
    }

    /**
     * @brief Verifica che l'inserimento di un'aula con codice già esistente sollevi {@link ElementoDuplicatoException}.
     *
     * @throws Exception Se si verifica un errore durante il primo inserimento.
     *
     * @pre nessuna.
     * @post Il secondo inserimento con lo stesso codice (anche con case diverso) solleva {@link ElementoDuplicatoException}.
     */
    @Test
    public void testInserisciAulaDuplicata() throws Exception {
        service.inserisciAula("F3", "Aula Magna", "Edificio F", "0", "250");
        try {
            service.inserisciAula("f3", "Altra Aula", "Edificio E", "1", "100");
            fail("Attesa ElementoDuplicatoException per codice aula duplicato");
        } catch (ElementoDuplicatoException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica che input non validi sollevino {@link ValidazioneException} in fase di inserimento.
     *
     * @throws Exception Se si verifica un errore diverso da {@link ValidazioneException}.
     *
     * @pre nessuna.
     * @post Codice vuoto, piano fuori range (-5..30) o capienza fuori range (1..1000) sollevano {@link ValidazioneException}.
     */
    @Test
    public void testInserisciAulaDatiNonValidi() throws Exception {
        try {
            service.inserisciAula("", "Aula Magna", "Edificio F", "0", "250");
            fail("Attesa ValidazioneException con codice vuoto");
        } catch (ValidazioneException expected) {
            // Comportamento atteso
        }

        try {
            service.inserisciAula("F3", "Aula Magna", "Edificio F", "99", "250");
            fail("Attesa ValidazioneException con piano fuori range");
        } catch (ValidazioneException expected) {
            // Comportamento atteso
        }

        try {
            service.inserisciAula("F3", "Aula Magna", "Edificio F", "0", "0");
            fail("Attesa ValidazioneException con capienza fuori range");
        } catch (ValidazioneException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica l'aggiornamento corretto dei campi modificabili di un'aula esistente.
     *
     * @throws Exception Se si verifica un errore inatteso durante il test.
     *
     * @pre nessuna.
     * @post Gli attributi nome, edificio, piano e capienza dell'aula risultano aggiornati in archivio.
     */
    @Test
    public void testModificaAula() throws Exception {
        service.inserisciAula("F3", "Aula Magna", "Edificio F", "0", "250");
        Aula modificata = service.modificaAula("F3", "Aula Magna Ristrutturata", "Edificio F2", "1", "300");

        assertEquals("Aula Magna Ristrutturata", modificata.getNome());
        assertEquals("Edificio F2", modificata.getEdificio());
        assertEquals(1, modificata.getPiano());
        assertEquals(300, modificata.getCapienza());
    }

    /**
     * @brief Verifica che la modifica di un'aula inesistente (con codice sintatticamente valido) sollevi {@link ElementoNonTrovatoException}.
     *
     * @throws Exception Se si verifica un errore diverso da ElementoNonTrovatoException.
     *
     * @pre nessuna.
     * @post Viene sollevata {@link ElementoNonTrovatoException} senza modificare l'archivio.
     */
    @Test
    public void testModificaAulaNonTrovata() throws Exception {
        try {
            service.modificaAula("F99", "Nome", "Edificio", "0", "50");
            fail("Attesa ElementoNonTrovatoException per aula inesistente");
        } catch (ElementoNonTrovatoException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica la cancellazione di un'aula priva di prenotazioni collegate.
     *
     * @throws Exception Se si verifica un errore inatteso durante il test.
     *
     * @pre nessuna.
     * @post L'aula viene rimossa dall'archivio e non è più reperibile.
     */
    @Test
    public void testCancellaAula() throws Exception {
        service.inserisciAula("F3", "Aula Magna", "Edificio F", "0", "250");
        assertEquals(0, service.contaPrenotazioniCollegate("F3"));

        service.cancellaAula("F3");
        assertNull(service.trovaAula("F3"));
        assertTrue(service.elencaAule().isEmpty());
    }

    /**
     * @brief Verifica che la cancellazione di un'aula inesistente sollevi {@link ElementoNonTrovatoException}.
     *
     * @throws Exception Se si verifica un errore diverso da ElementoNonTrovatoException.
     *
     * @pre nessuna.
     * @post Viene sollevata {@link ElementoNonTrovatoException}.
     */
    @Test
    public void testCancellaAulaNonTrovata() throws Exception {
        try {
            service.cancellaAula("F99");
            fail("Attesa ElementoNonTrovatoException per cancellazione aula inesistente");
        } catch (ElementoNonTrovatoException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica l'ordinamento crescente per codice e il filtraggio combinato in AND di {@code cercaAule}.
     *
     * @throws Exception Se si verifica un errore inatteso durante il test.
     *
     * @pre nessuna.
     * @post {@code elencaAule()} restituisce le aule ordinate per codice; {@code cercaAule()} filtra
     *       in AND sui criteri compilati e solleva {@link ValidazioneException} per capienza minima non valida.
     */
    @Test
    public void testElencaECercaAule() throws Exception {
        service.inserisciAula("B1", "Laboratorio Informatica", "Edificio B", "1", "40");
        service.inserisciAula("A1", "Aula Magna", "Edificio A", "0", "250");
        service.inserisciAula("C1", "Laboratorio Fisica", "Edificio C", "2", "80");

        List<Aula> tutte = service.elencaAule();
        assertEquals(3, tutte.size());
        assertEquals("A1", tutte.get(0).getCodice());
        assertEquals("B1", tutte.get(1).getCodice());
        assertEquals("C1", tutte.get(2).getCodice());

        List<Aula> filtrate = service.cercaAule("laboratorio", "", "50");
        assertEquals(1, filtrate.size());
        assertEquals("C1", filtrate.get(0).getCodice());

        try {
            service.cercaAule("", "", "-5");
            fail("Attesa ValidazioneException con capienza minima negativa");
        } catch (ValidazioneException expected) {
            // Comportamento atteso
        }
    }
}
