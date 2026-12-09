/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @file AulaTest.java
 * @class AulaTest
 * @brief Suite di test unitari JUnit per la classe entity {@link Aula}.
 * 
 * Verifica la corretta inizializzazione tramite costruttore, il funzionamento dei metodi
 * getter e setter, l'uguaglianza case-insensitive ({@code equals} e {@code hashCode}),
 * l'ordinamento tramite {@code compareTo} e la rappresentazione testuale {@code toString}.
 *
 * @see it.unisa.uniroom.model.Aula
 *
 * @author Samira Castellano
 * @version 1.0
 */
public class AulaTest {
    
    /**
     * @brief Verifica che il costruttore imposti correttamente tutti gli attributi dell'aula.
     *
     * @pre nessuna.
     * @post Tutti i metodi getter restituiscono i valori passati al costruttore.
     */
    @Test
    public void testCostruttoreEGetters() {
        Aula a = new Aula("F3", "Aula Magna", "Edificio F", 0, 250);
        assertEquals("F3", a.getCodice());
        assertEquals("Aula Magna", a.getNome());
        assertEquals("Edificio F", a.getEdificio());
        assertEquals(0, a.getPiano());
        assertEquals(250, a.getCapienza());
    }

    /**
     * @brief Verifica l'aggiornamento degli attributi modificabili tramite i metodi setter.
     *
     * @pre nessuna.
     * @post Gli attributi nome, edificio, piano e capienza riflettono i nuovi valori impostati.
     */
    @Test
    public void testSetters() {
        Aula a = new Aula("F3", "Vecchio Nome", "Edificio F", 0, 100);
        a.setNome("Nuovo Nome");
        a.setEdificio("Edificio E");
        a.setPiano(2);
        a.setCapienza(180);

        assertEquals("Nuovo Nome", a.getNome());
        assertEquals("Edificio E", a.getEdificio());
        assertEquals(2, a.getPiano());
        assertEquals(180, a.getCapienza());
    }

    /**
     * @brief Verifica l'uguaglianza tra aule basata sul codice senza distinzione tra maiuscole e minuscole.
     *
     * @pre nessuna.
     * @post Due aule con lo stesso codice (anche con case diverso) risultano uguali e producono
     *       lo stesso hashCode; aule con codice diverso, null o oggetti di altro tipo risultano diversi.
     */
    @Test
    public void testEqualsEHashCodeCaseInsensitive() {
        Aula a1 = new Aula("f3", "Aula Magna", "Edificio F", 0, 250);
        Aula a2 = new Aula("F3", "Altro Nome", "Altro Edificio", 1, 50);
        Aula a3 = new Aula("P1", "Aula P1", "Edificio F", 1, 80);

        assertEquals(a1, a1);
        assertEquals(a1, a2);
        assertEquals(a1.hashCode(), a2.hashCode());
        assertNotEquals(a1, a3);
        assertNotEquals(a1, null);
        assertNotEquals(a1, "F3");
    }

    /**
     * @brief Verifica il confronto lessicografico crescente (case-insensitive) implementato da {@code compareTo}.
     *
     * @pre nessuna.
     * @post Il confronto restituisce 0 per codici uguali, valore negativo/positivo secondo l'ordine
     *       alfabetico e solleva {@link NullPointerException} se l'argomento è nullo.
     */
    @Test
    @SuppressWarnings("ThrowableResultIgnored")
    public void testCompareTo() {
        Aula a1 = new Aula("A1", "Aula A1", "Edificio A", 0, 50);
        Aula a2 = new Aula("a1", "Aula A1 bis", "Edificio A", 0, 60);
        Aula b1 = new Aula("B1", "Aula B1", "Edificio B", 1, 70);

        assertEquals(0, a1.compareTo(a2));
        assertTrue(a1.compareTo(b1) < 0);
        assertTrue(b1.compareTo(a1) > 0);
        assertThrows(NullPointerException.class, () -> a1.compareTo(null));
    }


    /**
     * @brief Verifica che la rappresentazione testuale rispetti il formato {@code "Codice - Nome"}.
     *
     * @pre nessuna.
     * @post {@code toString()} restituisce la stringa formattata {@code "F3 - Aula Magna"}.
     */
    @Test
    public void testToString() {
        Aula a = new Aula("F3", "Aula Magna", "Edificio F", 0, 250);
        assertEquals("F3 - Aula Magna", a.toString());
    }
    
}
