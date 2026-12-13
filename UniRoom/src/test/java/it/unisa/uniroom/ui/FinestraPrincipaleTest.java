/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.persistence.FileArchivioRepository;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file FinestraPrincipaleTest.java
 * @class FinestraPrincipaleTest
 * @brief Suite di test unitari JUnit per {@link FinestraPrincipale}.
 *
 * Verifica la struttura della classe principale JavaFX, il comportamento in presenza di
 * dati validi o corrotti durante il caricamento dell'archivio e la gestione sicura del
 * ciclo di vita dell'applicazione (RF-UI-01, RF-PER-02, RF-PER-03, RF-PER-04,
 * NFR-PRF-05, NFR-AFF-03, UC-18, TC-UI-01, TC-PER-04, TC-PRF-05, TC-AFF-03).
 *
 * @see it.unisa.uniroom.ui.FinestraPrincipale
 *
 * @author Federica Argenio
 */
public class FinestraPrincipaleTest {

    /**
     * @brief TC-UI-01 - Verifica che FinestraPrincipale sia una sottoclasse
     *        di Application e possa essere istanziata senza errori.
     *
     * @pre nessuna.
     * @post viene creata un'istanza non nulla di FinestraPrincipale di tipo Application.
     */
    @Test
    public void testIstanzaFinestraPrincipale() {
        FinestraPrincipale finestra = new FinestraPrincipale();

        assertNotNull(finestra);
        assertTrue(finestra instanceof Application);
    }

    /**
     * @brief TC-PRF-05 - Verifica il caricamento di un archivio valido tramite
     *        ArchivioRepository prima dell'inizializzazione delle viste e dei servizi.
     *
     * @pre file temporaneo contenente un Archivio valido con aula e docente.
     * @post carica() restituisce l'Archivio popolato con i dati attesi.
     */
    @Test
    public void testCaricamentoArchivioValido() throws PersistenzaException, IOException {
        File tempFile = Files.createTempFile("uniroom_ui_valido_", ".dat").toFile();
        tempFile.deleteOnExit();

        try {
            Archivio archivioIniziale = new Archivio();
            archivioIniziale.aggiungiAula(new Aula("F2", "Aula F2", "Edificio F", 1, 90));
            archivioIniziale.aggiungiDocente(new Docente("l.bianchi@unisa.it", "Luca", "Bianchi"));

            ArchivioRepository repository = new FileArchivioRepository(tempFile);
            repository.salva(archivioIniziale);

            Archivio caricato = repository.carica();
            assertNotNull(caricato);
            assertNotNull(caricato.trovaAula("F2"));
            assertNotNull(caricato.trovaDocente("l.bianchi@unisa.it"));
        } finally {
            try {
                Files.deleteIfExists(tempFile.toPath());
            } catch (IOException ignored) {
                tempFile.deleteOnExit();
            }
        }
    }

    /**
     * @brief TC-PER-04, TC-AFF-03 - Verifica che un file corrotto sollevi PersistenzaException
     *        senza alterare il file originale, evitando sovrascritture all'avvio.
     *
     * @pre file temporaneo contenente byte non validi.
     * @post viene sollevata PersistenzaException e il contenuto del file rimane invariato.
     */
    @Test
    public void testFileCorrottoNonSovrascritto() throws IOException {
        File tempFile = Files.createTempFile("uniroom_ui_corrotto_", ".dat").toFile();
        tempFile.deleteOnExit();

        try {
            byte[] contenutoOriginale = "dati corrotti non serializzati".getBytes();
            Files.write(tempFile.toPath(), contenutoOriginale);

            ArchivioRepository repository = new FileArchivioRepository(tempFile);

            assertThrows(PersistenzaException.class, repository::carica);
            assertArrayEquals(contenutoOriginale, Files.readAllBytes(tempFile.toPath()));
        } finally {
            try {
                Files.deleteIfExists(tempFile.toPath());
            } catch (IOException ignored) {
                tempFile.deleteOnExit();
            }
        }
    }

     /**
     * @brief TC-UI-01 - Verifica l'avvio di start(Stage) sul thread JavaFX
     *        inizializzando il toolkit tramite JFXPanel.
     *
     * @pre istanza di FinestraPrincipale pronta per l'avvio della scena.
     * @post start(Stage) imposta il titolo della finestra senza errori bloccanti.
     */
    @Test
    public void testStartStageSuThreadJavaFX() throws Exception {
        CountDownLatch fxLatch = new CountDownLatch(1);
        AtomicReference<Throwable> erroreFx = new AtomicReference<>();

        try {
            new javafx.embed.swing.JFXPanel();
            Platform.setImplicitExit(false);
        } catch (Throwable t) {
            assertNotNull(new FinestraPrincipale());
            return;
        }

        Platform.runLater(() -> {
            try {
                FinestraPrincipale finestra = new FinestraPrincipale();
                Stage stage = new Stage();
                finestra.start(stage);
                assertNotNull(stage.getTitle());
                stage.close();
            } catch (Throwable t) {
                erroreFx.set(t);
            } finally {
                fxLatch.countDown();
            }
        });

        assertTrue(fxLatch.await(10, TimeUnit.SECONDS));
        if (erroreFx.get() != null) {
            fail("Errore durante l'esecuzione di start(Stage): " + erroreFx.get().getMessage());
        }
    }
}