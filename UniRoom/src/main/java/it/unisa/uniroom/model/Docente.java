package it.unisa.uniroom.model;

import java.io.Serializable;
import java.util.Locale;

/**
 * @brief Docente dell'archivio, identificato dall'e-mail istituzionale.
 *
 * Tiene solo i dati (e-mail, nome e cognome) e non contiene logica applicativa:
 * i limiti sui campi sono controllati dal Validatore.
 * L'e-mail è la chiave del docente e non si può modificare dopo l'inserimento
 * (AS-08), per questo non ha un metodo setter.
 * Implementa Serializable, così può essere salvato su file insieme all'archivio.
 * È contenuto nell'Archivio; Prenotazione non tiene un riferimento all'oggetto
 * Docente ma solo la sua e-mail.
 *
 *
 * @invariant email != null e non cambia dopo la creazione (AS-08).
 * @invariant Per i docenti contenuti nell'Archivio: e-mail in formato
 *            «parte-locale\@dominio» di al massimo 100 caratteri, nome e
 *            cognome di 1–50 caratteri senza spazi iniziali e finali (RF-DAT-06).
 * @invariant equals() e hashCode() dipendono solo dall'e-mail, senza
 *            distinguere maiuscole e minuscole.
 *
 * @see Archivio
 *
 * @author StefaniaFriello
 */
public class Docente implements Serializable{

    /** @brief Versione della classe per la serializzazione dell'archivio. */
    private static final long serialVersionUID = 1L;

    /** @brief E-mail istituzionale, chiave del docente (immutabile). */
    private final String email;

    /** @brief Nome del docente. */
    private String nome;

    /** @brief Cognome del docente. */
    private String cognome;

    /**
     * @brief Crea un docente.
     *
     * @param email   e-mail istituzionale.
     * @param nome    nome.
     * @param cognome cognome.
     *
     * @pre email != null
     * @pre I dati sono già stati controllati e normalizzati dal Validatore
     *      (Validatore.validaDocente()).
     * @post getEmail().equals(email) && getNome().equals(nome)
     *       && getCognome().equals(cognome)
     */
    public Docente(String email, String nome, String cognome){

        this.email = email;
        this.nome = nome;
        this.cognome = cognome;

    }

    /**
     * @brief Restituisce l'e-mail del docente.
     *
     * @return l'e-mail istituzionale.
     *
     * @pre nessuna.
     * @post Restituisce un valore != null; lo stato del docente non cambia.
     */
    public String getEmail(){

        return this.email;

    }

    /**
     * @brief Restituisce il nome del docente.
     *
     * @return il nome.
     *
     * @pre nessuna.
     * @post Lo stato del docente non cambia.
     */
    public String getNome(){

        return this.nome;

    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return il cognome.
     *
     * @pre nessuna.
     * @post Lo stato del docente non cambia.
     */
    public String getCognome(){

        return this.cognome;

    }

    /**
     * @brief Imposta il nome; usato dalla modifica del docente.
     *
     * @param nome nuovo nome.
     *
     * @pre nome è già stato controllato e normalizzato dal Validatore.
     * @post getNome().equals(nome); e-mail e cognome non cambiano.
     */
    public void setNome(String nome){

        this.nome = nome;

    }

    /**
     * @brief Imposta il cognome; usato dalla modifica del docente.
     *
     * @param cognome nuovo cognome.
     *
     * @pre cognome è già stato controllato e normalizzato dal Validatore.
     * @post getCognome().equals(cognome); e-mail e nome non cambiano.
     */
    public void setCognome(String cognome){

        this.cognome = cognome;

    }

    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail, senza
     *        distinguere maiuscole e minuscole.
     *
     * @param o oggetto da confrontare (può essere null).
     * @return true se o è un Docente con la stessa e-mail.
     *
     * @pre nessuna.
     * @post Restituisce false se o è null o non è un Docente;
     *       nessuno dei due oggetti viene modificato.
     */
    @Override
    public boolean equals(Object o){

        if (this == o) return true;
        if (!(o instanceof Docente)) return false;
        return email.equalsIgnoreCase(((Docente) o).email);

    }

    /**
     * @brief Codice hash coerente con equals(): calcolato sull'e-mail in minuscolo.
     *
     * @return il codice hash.
     *
     * @pre nessuna.
     * @post Se d1.equals(d2) allora d1.hashCode() == d2.hashCode().
     */
    @Override
    public int hashCode(){

        return email.toLowerCase(Locale.ROOT).hashCode();

    }

}
