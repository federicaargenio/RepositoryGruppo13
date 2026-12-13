/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.persistence;

import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file FileArchivioRepositoryTest.java
 * @class FileArchivioRepositoryTest
 * @brief Suite di test unitari JUnit per {@link FileArchivioRepository}.
 *
 * Verifica caricamento, salvataggio atomico su file, creazione del file al primo avvio,
 * gestione di file corrotti o con sovrapposizioni tramite {@link PersistenzaException} e
 * recupero del percorso del file (RF-PER-01 - RF-PER-05, UC-17, UC-18,
 * TC-PER-01 - TC-PER-05).
 *
 * @see it.unisa.uniroom.persistence.FileArchivioRepository
 * @see it.unisa.uniroom.persistence.ArchivioRepository
 *
 * @author Federica Argenio
 */
public class FileArchivioRepositoryTest {

    /**
     * @brief TC-PER-01 - Verifica che carica() crei e restituisca un {@link Archivio}
     *        vuoto quando il file di persistenza non esiste ancora.
     *
     * @pre il file associato al repository non esiste.
     * @post viene creato il file e restituito un {@link Archivio} vuoto.
     */
    @Test
    public void testCaricaCreaArchivioVuotoSeFileNonEsiste() throws PersistenzaException, IOException {
        File tempFile = Files.createTempFile("uniroom_vuoto_", ".dat").toFile();
        assertTrue(tempFile.delete());
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            assertFalse(tempFile.exists());

            Archivio caricato = repository.carica();

            assertNotNull(caricato);
            assertTrue(caricato.getAule().isEmpty());
            assertTrue(caricato.getDocenti().isEmpty());
            assertTrue(caricato.getPrenotazioni().isEmpty());
            assertTrue(tempFile.exists());
        } finally {
            Files.deleteIfExists(tempFile.toPath());
        }
    }

    /**
     * @brief TC-PER-02 - Verifica il salvataggio su file e il successivo caricamento coerente
     *        di aule, docenti e prenotazioni.
     *
     * @pre {@link Archivio} valido popolato con dati coerenti.
     * @post il file contiene i dati serializzati e carica() li ripristina correttamente.
     */
    @Test
    public void testSalvaPoiCaricaArchivioValido() throws PersistenzaException, IOException {
        File tempFile = Files.createTempFile("uniroom_valido_", ".dat").toFile();
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            Archivio archivio = new Archivio();
            archivio.aggiungiAula(new Aula("F3", "Aula F3", "Edificio F", 1, 120));
            archivio.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));
            Prenotazione p = new Prenotazione(
                    "P1", "F3", "m.rossi@unisa.it",
                    TipoAttivita.LEZIONE, "Analisi 1",
                    LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(10, 0)
            );
            archivio.aggiungiPrenotazioni(Arrays.asList(p));

            repository.salva(archivio);
            assertTrue(tempFile.exists());

            Archivio caricato = repository.carica();
            assertNotNull(caricato);
            assertNotNull(caricato.trovaAula("F3"));
            assertEquals("Aula F3", caricato.trovaAula("F3").getNome());
            assertNotNull(caricato.trovaDocente("m.rossi@unisa.it"));
            assertEquals("Rossi", caricato.trovaDocente("m.rossi@unisa.it").getCognome());
            assertEquals(1, caricato.getPrenotazioni().size());
            assertNotNull(caricato.trovaPrenotazione("P1"));
        } finally {
            Files.deleteIfExists(tempFile.toPath());
        }
    }

    /**
     * @brief Verifica che salva(null) sollevi {@link IllegalArgumentException}.
     *
     * @pre repository inizializzato.
     * @post viene sollevata {@link IllegalArgumentException}.
     */
    @Test
    public void testSalvaArchivioNullLanciaEccezione() throws IOException {
        File tempFile = Files.createTempFile("uniroom_null_", ".dat").toFile();
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            assertThrows(IllegalArgumentException.class, () -> repository.salva(null));
        } finally {
            Files.deleteIfExists(tempFile.toPath());
        }
    }

    /**
     * @brief Verifica che un file corrotto o non deserializzabile sollevi {@link PersistenzaException}
     *        senza sovrascrivere il contenuto originale.
     *
     * @pre il file contiene dati non validi.
     * @post viene sollevata {@link PersistenzaException} e i byte del file restano invariati.
     */
    @Test
    public void testCaricaFileCorrottoLanciaPersistenzaException() throws IOException {
        File tempFile = Files.createTempFile("uniroom_corrotto_", ".dat").toFile();
        tempFile.deleteOnExit();
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            byte[] datiCorrotti = "contenuto non valido non serializzato".getBytes();
            Files.write(tempFile.toPath(), datiCorrotti);

            assertThrows(PersistenzaException.class, () -> repository.carica());
            assertArrayEquals(datiCorrotti, Files.readAllBytes(tempFile.toPath()));
        } finally {
            try {
                Files.deleteIfExists(tempFile.toPath());
            } catch (IOException ignored) {
                tempFile.deleteOnExit();
            }
        }
    }

    /**
     * @brief Verifica che un archivio serializzato contenente prenotazioni sovrapposte nella stessa
     *        aula e fascia oraria sollevi {@link PersistenzaException} in carica().
     *
     * @pre il file contiene un {@link Archivio} con due prenotazioni sovrapposte nella stessa aula.
     * @post viene sollevata {@link PersistenzaException}.
     */
    @Test
    public void testCaricaArchivioConSovrapposizioniLanciaPersistenzaException() throws IOException {
        File tempFile = Files.createTempFile("uniroom_sovrapp_", ".dat").toFile();
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            Archivio archivioNonValido = new Archivio();
            archivioNonValido.aggiungiAula(new Aula("A1", "Aula A1", "Edificio A", 0, 80));
            archivioNonValido.aggiungiDocente(new Docente("m.rossi@unisa.it", "Mario", "Rossi"));

            LocalDate giorno = LocalDate.of(2026, 12, 16);
            Prenotazione p1 = new Prenotazione(
                    "P1", "A1", "m.rossi@unisa.it",
                    TipoAttivita.LEZIONE, "Lezione 1",
                    giorno, LocalTime.of(10, 0), LocalTime.of(12, 0)
            );
            Prenotazione p2 = new Prenotazione(
                    "P2", "A1", "m.rossi@unisa.it",
                    TipoAttivita.LEZIONE, "Lezione 2",
                    giorno, LocalTime.of(11, 0), LocalTime.of(13, 0)
            );

            archivioNonValido.aggiungiPrenotazioni(Arrays.asList(p1, p2));

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
                oos.writeObject(archivioNonValido);
            }

            assertThrows(PersistenzaException.class, () -> repository.carica());
        } finally {
            Files.deleteIfExists(tempFile.toPath());
        }
    }

    /**
     * @brief Verifica che getPercorsoFile() restituisca il file configurato.
     *
     * @pre repository inizializzato con tempFile.
     * @post getPercorsoFile() coincide con tempFile.
     */
    @Test
    public void testGetPercorsoFile() throws IOException {
        File tempFile = Files.createTempFile("uniroom_percorso_", ".dat").toFile();
        FileArchivioRepository repository = new FileArchivioRepository(tempFile);

        try {
            assertEquals(tempFile, repository.getPercorsoFile());
        } finally {
            Files.deleteIfExists(tempFile.toPath());
        }
    }
    
    /**
     * @brief Verifica che il costruttore di default punti ad archivio.dat
     *        all'interno della cartella UniRoom nella home utente.
     *
     * @pre user.home definito nel sistema.
     * @post getPercorsoFile() corrisponde a user.home/UniRoom/archivio.dat.
     */
    @Test
    public void testCostruttoreDefaultUsaCartellaInHomeUtente() {
        FileArchivioRepository repository = new FileArchivioRepository();
        File atteso = new File(new File(System.getProperty("user.home"), "UniRoom"), "archivio.dat");

        assertEquals(atteso, repository.getPercorsoFile());
        assertTrue(atteso.getParentFile().exists());
    }

    /**
     * @brief Verifica che un errore in salva() rimuova l'eventuale file .tmp
     *        e riporti il percorso del file dell'archivio nella PersistenzaException.
     *
     * @pre destinazione non scrivibile come file (es. directory esistente con lo stesso nome).
     * @post viene sollevata PersistenzaException riferita al file di archivio e non resta il .tmp.
     */
    @Test
    public void testSalvaFallitoRimuoveTempERiportaPercorsoArchivio() throws IOException {
        File dirDestinazione = Files.createTempDirectory("uniroom_dir_blocco_").toFile();
        FileArchivioRepository repository = new FileArchivioRepository(dirDestinazione);
        File fileTemp = new File(dirDestinazione.getParentFile(), dirDestinazione.getName() + ".tmp");

        try {
            PersistenzaException ex = assertThrows(
                    PersistenzaException.class,
                    () -> repository.salva(new Archivio())
            );
            assertEquals(dirDestinazione, ex.getPercorsoFile());
            assertFalse(fileTemp.exists());
        } finally {
            Files.deleteIfExists(fileTemp.toPath());
            Files.deleteIfExists(dirDestinazione.toPath());
        }
    }
}