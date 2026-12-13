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
import it.unisa.uniroom.service.ControlloSovrapposizioni;
import it.unisa.uniroom.service.DocenteService;
import it.unisa.uniroom.service.PrenotazioneService;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file VistaDisponibilitaTest.java
 * @class VistaDisponibilitaTest
 * @brief Suite di test unitari per il pannello grafico {@link VistaDisponibilita}.
 *
 * Verifica la convalida dei parametri del costruttore, la corretta inizializzazione
 * del nodo radice e della tabella delle aule disponibili, nonché l'intervallo orario
 * completo (00:00-23:30 per l'inizio, 00:15-23:45 per la fine a passi di 15 minuti).
 *
 * @see it.unisa.uniroom.ui.VistaDisponibilita
 * @see it.unisa.uniroom.service.PrenotazioneService
 * @see it.unisa.uniroom.ui.PrenotazioneForm
 *
 * @author Samira Castellano
 * @version 1.1
 */
public class VistaDisponibilitaTest {

    /** Service delle prenotazioni passato alla vista. */
    private PrenotazioneService service;
    /** Service delle aule passato al form di prenotazione. */
    private AulaService aulaService;
    /** Service dei docenti passato al form di prenotazione. */
    private DocenteService docenteService;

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
     * @brief Predispone i service necessari prima di ogni test.
     *
     * @pre nessuna.
     * @post I riferimenti ai service sono inizializzati su un archivio in memoria vuoto.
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

        ControlloSovrapposizioni controllo = new ControlloSovrapposizioni(archivio);
        aulaService = new AulaService(archivio, repo);
        docenteService = new DocenteService(archivio, repo);
        service = new PrenotazioneService(archivio, repo, controllo);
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
     * @brief Raccoglie ricorsivamente tutte le {@link ListView} di orari presenti nel nodo radice.
     *
     * @param radice Il nodo {@link Parent} da ispezionare.
     * @param risultato Lista in cui accumulare le {@link ListView} trovate.
     *
     * @pre I parametri radice e risultato non sono nulli.
     * @post La lista risultato contiene tutte le ListView discendenti dal nodo radice.
     */
    @SuppressWarnings("unchecked")
    private void raccogliListView(Parent radice, List<ListView<LocalTime>> risultato) {
        for (Node n : radice.getChildrenUnmodifiable()) {
            if (n instanceof ListView) {
                risultato.add((ListView<LocalTime>) n);
            } else if (n instanceof Parent) {
                raccogliListView((Parent) n, risultato);
            }
        }
    }

    /**
     * @brief Verifica che passare parametri nulli al costruttore sollevi {@link NullPointerException}.
     *
     * @throws Exception Se si verifica un errore sul thread JavaFX.
     *
     * @pre nessuna.
     * @post Viene sollevata NullPointerException sia con service nullo sia con form nullo.
     */
    @Test
    public void testCostruttoreConParametriNull() throws Exception {
        eseguiSuFX(() -> {
            PrenotazioneForm form = new PrenotazioneForm(service, aulaService, docenteService);

            try {
                new VistaDisponibilita(null, form);
                fail("Attesa NullPointerException con service null");
            } catch (NullPointerException expected) {
                // Comportamento atteso
            }

            try {
                new VistaDisponibilita(service, null);
                fail("Attesa NullPointerException con form null");
            } catch (NullPointerException expected) {
                // Comportamento atteso
            }
        });
    }

    /**
     * @brief Verifica l'inizializzazione del nodo grafico, della tabella e delle fasce orarie 00:00-23:45.
     *
     * @throws Exception Se si verifica un errore sul thread JavaFX.
     *
     * @pre nessuna.
     * @post Il nodo radice non è nullo, la tabella è inizialmente vuota e le due liste orarie
     *       coprono rispettivamente 00:00-23:30 e 00:15-23:45 a passi di 15 minuti (95 slot ciascuna).
     */
    @Test
    public void testInizializzazioneNodoETabella() throws Exception {
        eseguiSuFX(() -> {
            PrenotazioneForm form = new PrenotazioneForm(service, aulaService, docenteService);
            VistaDisponibilita vista = new VistaDisponibilita(service, form);
            Parent nodo = vista.getNodo();
            assertNotNull(nodo);

            TableView<Aula> tabella = trovaTabella(nodo);
            assertNotNull(tabella);
            assertTrue(tabella.getItems().isEmpty());

            List<ListView<LocalTime>> listeOrari = new ArrayList<>();
            raccogliListView(nodo, listeOrari);
            assertEquals(2, listeOrari.size());

            ListView<LocalTime> listaInizio = listeOrari.get(0);
            ListView<LocalTime> listaFine = listeOrari.get(1);

            assertEquals(95, listaInizio.getItems().size());
            assertEquals(LocalTime.of(0, 0), listaInizio.getItems().get(0));
            assertEquals(LocalTime.of(23, 30), listaInizio.getItems().get(94));

            assertEquals(95, listaFine.getItems().size());
            assertEquals(LocalTime.of(0, 15), listaFine.getItems().get(0));
            assertEquals(LocalTime.of(23, 45), listaFine.getItems().get(94));
        });
    }
}
