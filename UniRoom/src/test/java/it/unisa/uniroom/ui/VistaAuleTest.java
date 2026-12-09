/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.persistence.ArchivioRepository;
import it.unisa.uniroom.service.AulaService;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file VistaAuleTest.java
 * @class VistaAuleTest
 * @brief Suite di test unitari per il pannello grafico {@link VistaAule}.
 *
 * Verifica la creazione del nodo radice, il caricamento iniziale delle aule
 * nella tabella e l'aggiornamento dinamico tramite il metodo {@code aggiorna()}.
 *
 * @see it.unisa.uniroom.ui.VistaAule
 * @see it.unisa.uniroom.service.AulaService
 *
 * @author Samira Castellano
 * @version 1.0
 */
public class VistaAuleTest {

    /** Service delle aule passato alla vista. */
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
     * @brief Recupera la {@link TableView} contenuta nel nodo radice della vista.
     *
     * @param radice Il nodo {@link Parent} restituito da {@code getNodo()}.
     * @return La tabella delle aule trovata, oppure {@code null} se assente.
     *
     * @pre Il parametro radice non è nullo.
     * @post Restituisce il riferimento alla TableView della vista senza modificarne lo stato.
     */
    @SuppressWarnings("unchecked")
    private TableView<Aula> trovaTabella(Parent radice) {
        for (Node n : radice.getChildrenUnmodifiable()) {
            if (n instanceof TableView) {
                return (TableView<Aula>) n;
            }
        }
        return null;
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
            new VistaAule(null);
            fail("Attesa NullPointerException con service null");
        } catch (NullPointerException expected) {
            // Comportamento atteso
        }
    }

    /**
     * @brief Verifica il popolamento iniziale della tabella e il suo aggiornamento tramite {@code aggiorna()}.
     *
     * @throws Exception Se si verifica un errore durante l'inserimento o sul thread JavaFX.
     *
     * @pre nessuna.
     * @post La tabella riflette correttamente le aule presenti in archivio sia all'avvio sia dopo {@code aggiorna()}.
     */
    @Test
    public void testInizializzazioneEAggiornaTabella() throws Exception {
        service.inserisciAula("F3", "Aula Magna", "Edificio F", "0", "250");
        service.inserisciAula("P1", "Aula P1", "Edificio F", "1", "80");

        eseguiSuFX(() -> {
            VistaAule vista = new VistaAule(service);
            Parent nodo = vista.getNodo();
            assertNotNull(nodo);

            TableView<Aula> tabella = trovaTabella(nodo);
            assertNotNull(tabella);
            assertEquals(2, tabella.getItems().size());
            assertEquals("F3", tabella.getItems().get(0).getCodice());
            assertEquals("P1", tabella.getItems().get(1).getCodice());

            try {
                service.inserisciAula("A1", "Aula A1", "Edificio A", "0", "50");
            } catch (Exception e) {
                fail(e);
            }
            vista.aggiorna();
            assertEquals(3, tabella.getItems().size());
            assertEquals("A1", tabella.getItems().get(0).getCodice());
        });
    }
}
