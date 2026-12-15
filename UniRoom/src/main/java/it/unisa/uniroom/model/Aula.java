/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * @file Aula.java
 * @class Aula
 * @brief Rappresenta un'aula universitaria all'interno del sistema UniRoom.
 * 
 * Contiene esclusivamente i dati identificativi e strutturali dell'aula (codice, nome
 * edificio, piano, capienza) senza logica di validazione. Implementa {@link Comparable}
 * per l'ordinamento crescente per codice e {@link Serializable} per la persistenza su file.
 * 
 * @invariant Il codice, il nome e l'edificio non sono nulli n� vuoti; il piano � compreso 
 *            tra - 5 e 30; la capienza � compresa tra 1 e 1000.
 * 
 * @see it.unisa.uniroom.model.Archivio
 * @see it.unisa.uniroom.service.AulaService
 * @see it.unisa.uniroom.service.Validatore
 * 
 * @author Samira Castellano
 * @version 1.0
 */
public class Aula implements Comparable<Aula>, Serializable{

    /** Identificativo univoco dell'aula (codice immutabile dopo la creazione). */
    private final String codice;
    
    /** Nome descrittivo dell'aula (es. "Aula Magna") */
    private String nome;
    
    /** Edificio in cui � ubicata l'aula. */
    private String edificio;
    
    /** Piano dell'edificio in cui si trova l'aula. */
    private int piano;
    
    /** Numero massimo di posti disponibili nell'aula. */
    private int capienza;
    
    /** @brief Versione della classe per la serializzazione dell'archivio. */
    private static final long serialVersionUID = 1L;

        
    /**
     * @brief Costruttore di una nuova istanza di Aula.
     * 
     * @param codice    Codice identificativo univoco dell'aula.
     * @param nome      Nome dell'aula.
     * @param edificio  Edificio di appartenenza.
     * @param piano     Piano dell'edificio.
     * @param capienza  Capienza massima dell'aula.
     * 
     * @pre I parametri codice, nome ed edificio non sono nulli n� vuoti;
     *      piano � compreso tra - 5 e 30; capienza � compreso tra 1 e 1000.
     * @post Viene creata una nuova istanza di Aula con gli attributi 
     *       impostati ai valori passati come parametri.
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
     * 
     * @pre nessuna.
     * @post Restituisce il codice dell'aula senza modificarne lo stato.
     */
    public String getCodice() {
        return codice;
    }
    
    /**
     * @brief Restituisce il nome dell'aula.
     * @return Il nome dell'aula.
     * 
     * @pre nessuna.
     * @post Restituisce il nome dell'aula senza modificarne lo stato.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return L'edificio in cui si trova l'aula.
     * 
     * @pre nessuna.
     * @post Restituisce l'edificio dell'aula senza modificarne lo stato.
     */
    public String getEdificio() {
        return edificio;
    }
    
    /**
     * @brief Restituisce il piano dell'aula.
     * @return Il piano dell'aula.
     * 
     * @pre nessuna.
     * @post Restituisce il piano dell'aula senza modificarne lo stato.
     */
    public int getPiano(){
        return piano;
    }
    
    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return La capienza massima dell'aula.
     * 
     * @pre nessuna.
     * @post Restituisce la capienza dell'aula senza modificarne lo stato.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta un nuovo nome per l'aula.
     * @param nome  Il nuovo nome per l'aula.
     * 
     * @pre Il parametro nome non � nullo n� vuoto.
     * @post Il nome dell'aula viene aggiornato al valore specificato.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Imposta un nuovo edificio per l'aula.
     * @param edificio  Il nuovo edificio per l'aula.
     * 
     * @pre Il parametro edificio non � nullo n� vuoto.
     * @post L'edificio dell'aula viene aggiornato al valore specificato.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Imposta un nuovo piano per l'aula.
     * @param piano  Il nuovo piano per l'aula.
     * 
     * @pre Il parametro piano � compreso tra -5 e 30.
     * @post Il piano dell'aula viene aggiornato al valore specificato.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Imposta una nuova capienza per l'aula.
     * @param capienza  La nuova capienza per l'aula.
     * 
     * @pre Il parametro capienza � compreso tra 1 e 1000.
     * @post La capienza dell'aula viene aggiornata al valore specificato.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }
    
    
    /**
     * @brief Confronta due aule in base al codice in ordine lessicografico crescente (case-insensitive).
     * 
     * @param a  L'aula da confrontare con l'istanza corrente.
     * @return Un valore negativo, zero o positivo se questa aula � minore, uguale o maggiore di {@code a}.
     * 
     * @pre L'aula a passata come parametro non � nulla.
     * @post Restituisce l'esito del confronto lessicografico tra i codici senza modificare gli oggetti.
     */
    @Override
    public int compareTo(Aula a){
        Objects.requireNonNull(a, "L'aula da confrontare non pu� essere null");
        return this.codice.compareToIgnoreCase(a.getCodice());
    }
    
    
    /**
     * @brief Verifica l'uguaglianza tra due aule confrontando il codice in minuscolo
     * 
     * @param o   L'oggetto da confrontare.
     * @return {@code true} se gli oggetti rappresentano la stessa aula, {@code false} altrimenti.
     *
     * @pre nessuna.
     * @post Restituisce true se o � un'istanza di aula con lo stesso codice (ignorando le maiuscole),
     *       false altrimenti.
     */
    @Override
    public boolean equals(Object o){
        if(this == o)   return true;
        if(!(o instanceof Aula))    return false;
        
        Aula other = (Aula) o;
        if(this.codice == null)     return other.codice == null;
        
        return this.codice.equalsIgnoreCase(other.codice);
    }

    
    /**
     * @brief Calcola l'hash code dell'aula basato sul codice in minuscolo.
     * @return Il valore di hash.
     * 
     * @pre nessuna.
     * @post Restituisce il codice hash calcolato sul codice dell'aula in minuscolo.
     */
    @Override
    public int hashCode(){
        return Objects.hash(codice != null ? codice.toLowerCase() : null);
    }
    
    
    /**
     * @brief Restituisce una rappresentazione testuale dell'aula.
     * @return Stringa formattata con codice e nome dell'aula.
     * 
     * @pre nessuna.
     * @post Restituisce una stringa non nulla contenente codice e nome dell'Aula.
     */
    @Override
    public String toString(){
        // DA FARE: Restituire formato testuale.
        return codice + " - " + nome;
    }


}