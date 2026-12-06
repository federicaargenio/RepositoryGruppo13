/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.uniroom.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * @file Aula.java
 * @class Aula
 * @brief Rappresenta un'aula universitaria all'interno del sistema UniRoom.
 * 
 * Contiene esclusivamente i dati identificativi e strutturali dell'aula (codice, nome
 * edificio, piano, capienza) senza logica di validazione. Implementa {@link COmparable}
 * per l'ordinamento crescente per codice e {@link Serializable} per la persistenza su file.
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class Aula implements Comparable<Aula>, Serializable{

    /** Identificativo univoco dell'aula (codice immutabile dopo la creazione). */
    private final String codice;
    
    /** Nome descrittivo dell'aula (es. "Aula Magna") */
    private String nome;
    
    /** Edificio in cui è ubicata l'aula. */
    private String edificio;
    
    /** Piano dell'edificio in cui si trova l'aula. */
    private int piano;
    
    /** Numero massimo di posti disponibili nell'aula. */
    private int capienza;

        
    /**
     * @brief Costruttore di una nuova istanza di Aula.
     * 
     * @param codice    Codice identificativo univoco dell'aula.
     * @param nome      Nome dell'aula.
     * @param edificio  Edificio di appartenenza.
     * @param piano     Piano dell'edificio.
     * @param capienza  Capienza massima dell'aula.
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce il codice univoco dell'aula.
     * @return Il codice dell'aula.
     */
    public String getCodice() {
        return codice;
    }
    
    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio in cui si trova l'aula.
     */
    public String getEdificio() {
        return edificio;
    }
    
    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano dell'aula.
     */
    public int getPiano(){
        return piano;
    }
    
    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return La capienza massima dell'aula.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta un nuovo nome per l'aula.
     * @param nome  Il nuovo nome per l'aula.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta un nuovo edificio per l'aula.
     * @param edificio  Il nuovo edificio per l'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Imposta un nuovo piano per l'aula.
     * @param piano  Il nuovo piano per l'aula.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Imposta una nuova capienza per l'aula.
     * @param capienza  La nuova capienza per l'aula.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }
    
    
    /**
     * @bried Confronta de aule in base al codice in ordine lessicografico crescente (case-insensitive).
     * 
     * @param a  L'aula da confrontare con l'istanz corrente.
     * @return Un valore negatico, zero o positivo se questa aula è minore, uguale o maggiore di {@code a}.
     */
    @Override
    public int compareTo(Aula a){
        // DA FARE: Implementare il confronto basato sul codice.
        return 0;
    }
    
    
    /**
     * @brief Verifica l'uguaglianza tra due aule confrontando il codice in minuscolo
     * 
     * @param o   L'oggetto da confrontare.
     * @return {@code true} se gli oggetti rappresentano la stessa aula, {@code false} altrimenti.
     */
    @Override
    public boolean equals(Object o){
        // DA FARE: Implementare equals sul codice (case-insensitive).
        return false;
    }

    
    /**
     * @breif Calcola l'hash code dell'aula basato sul codice in minuscolo.
     * @return Il valore di hash.
     */
    @Override
    public int hashCode(){
        // DA FARE: Calcolare hashCode sul codice in minuscolo.
        return Objects.hash(codice != null ? codice.toLowerCase() : null);
    }
    
    
    /**
     * @breif Restituisce una rappresentazione testuale dell'aula.
     * @return Stringa formattata con codice e nome dell'aula.
     */
    @Override
    public String toString(){
        // DA FARE: Restituire formato testuale.
        return codice + "-" + nome;
    }


}