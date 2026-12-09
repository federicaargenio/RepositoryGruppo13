/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.service.AulaService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file AulaFormTest.java
 * @class AulaFormTest
 * @brief Suite di test unitari per il componente grafico {@link AulaForm}.
 *
 * Verifica la corretta inizializzazione del form modale sul thread JavaFX e il controllo
 * delle precondizioni sui parametri passati al costruttore e ai metodi di apertura.
 *
 * @see it.unisa.uniroom.ui.AulaForm
 * @see it.unisa.uniroom.service.AulaService
 *
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaFormTest {

    /** Service delle aule passato al form. */
    private AulaService service;

    /**
     * @brief Avvia il toolkit JavaFX prima dell'esecuzione dei test UI.
     *
     * @pre nessuna.
     * @post Il JavaFX Application Thread è inizializzato e pronto.
     */
    @BeforeAll
    public static void initJavaFX() {
        new JFXPanel();
    }

    /**
     * @brief Predispone un'istanza pulita di {@link AulaService} prima di ogni test.
     *
     * @pre nessuna.
     * @post Il service è inizializzato su un archivio in memoria vuoto.
     */
    @BeforeEach
    public void setUp() {
        Archivio archivio = new Archivio();
        ArchivioRepository repo = new ArchivioRepository() {
            @Override
            public Archivio carica() {
                return new Archivio();
            }

            @Override
            public void salva(Archivio archivio) {
                // Stub in memoria: nessuna scrittura su file durante i test
            }
        };
        service = new AulaService(archivio, repo);
    }

    /**
     * @brief Esegue in modo sincrono un'azione sul thread grafico JavaFX.
     *
     * @param azione L'operazione da eseguire sul JavaFX Application Thread.
     * @throws Exception Se l'azione solleva un'eccezione o scade il timeout di 5 secondi.
     *
     * @pre Il toolkit JavaFX è stato avviato.
     * @post L'azione è completata sul thread grafico oppure viene propagata l'eccezione riscontrata.
     */
    private void eseguiSuFX(Runnable azione) throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> errore = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                azione.run();
            } catch (Throwable t) {
                errore.set(t);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(5, TimeUnit.SECONDS), "Timeout esecuzione su JavaFX Thread");
        if (errore.get() != null) {
            throw new RuntimeException(errore.get());
        }
    }

    /**
     * @brief Verifica che la costruzione di {@link AulaForm} con un service valido vada a buon fine.
     *
     * @throws Exception Se si verifica un errore sul thread JavaFX.
     *
     * @pre nessuna.
     * @post L'istanza di AulaForm viene creata senza errori.
     */
    @Test
    public void testCostruttoreValido() throws Exception {
        eseguiSuFX(() -> {
            AulaForm form = new AulaForm(service);
            assertNotNull(form);
        });
    }

    /**
     * @brief Verifica che passare un service nullo al costruttore sollevi {@link NullPointerException}.
     *
     * @pre nessuna.
     * @post Viene sollevata NullPointerException.
     */
    @Test
    public void testCostruttoreConServiceNull() {
        try {
            new AulaForm(null);
            fail("Attesa NullPointerException con service null");
        } catch (NullPointerException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica che {@code mostraModifica} con aula nulla sollevi {@link NullPointerException}.
     *
     * @throws Exception Se si verifica un errore sul thread JavaFX.
     *
     * @pre nessuna.
     * @post Viene sollevata NullPointerException.
     */
    @Test
    public void testMostraModificaConAulaNull() throws Exception {
        eseguiSuFX(() -> {
            AulaForm form = new AulaForm(service);
            try {
                form.mostraModifica(null, null);
                fail("Attesa NullPointerException con aula null");
            } catch (NullPointerException expected) {
                // Comportamento atteso
            }
        });
    }
}
