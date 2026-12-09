//Giovanni
package it.unisa.uniroom.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * @brief Rappresenta una singola prenotazione d'aula o un'occorrenza di una serie settimanale.
 *
 * Per ridurre l'accoppiamento, mantiene solo le chiavi dell'aula ({@code codiceAula})
 * e del docente ({@code emailDocente}) anziché i riferimenti agli oggetti completi.
 * Tutti i campi sono immutabili ({@code final}), inclusi gli eventuali {@code idSerie} e
 * {@code dataTermine} che restano invariati anche dopo cancellazioni parziali ({@code AS-11}).
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private final String codiceAula;
    private final String emailDocente;
    private final TipoAttivita tipoAttivita;
    private final String denominazione;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final String idSerie;
    private final LocalDate dataTermine;

    /**
     * @brief Costruisce una prenotazione singola ({@code idSerie == null}, {@code dataTermine == null}).
     *
     * @param id identificativo univoco della prenotazione, generato dall'archivio.
     * @param codiceAula codice identificativo dell'aula prenotata.
     * @param emailDocente e-mail istituzionale del docente responsabile.
     * @param tipoAttivita tipo di attivita'� associato alla prenotazione.
     * @param denominazione nome del corso o dell'evento.
     * @param data giorno della prenotazione.
     * @param oraInizio ora di inizio della prenotazione (intervallo semiaperto {@code [oraInizio, oraFine)}).
     * @param oraFine ora di fine della prenotazione.
     * @pre Tutti i parametri sono non {@code null} e validati secondo le regole dell'SRS.
     * @post Viene creata un'istanza immutabile di {@code Prenotazione} singola.
     */
    public Prenotazione(String id, String codiceAula, String emailDocente,
            TipoAttivita tipoAttivita, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this(id, codiceAula, emailDocente, tipoAttivita, denominazione, data, oraInizio, oraFine, null, null);
    }

    /**
     * @brief Costruisce un'occorrenza di una prenotazione ricorrente settimanale.
     *
     * @param id identificativo univoco dell'occorrenza, generato dall'archivio.
     * @param codiceAula codice identificativo dell'aula prenotata.
     * @param emailDocente e-mail istituzionale del docente responsabile.
     * @param tipoAttivita tipo di attività associato alla prenotazione.
     * @param denominazione nome del corso o dell'evento.
     * @param data giorno specifico di questa occorrenza.
     * @param oraInizio ora di inizio della prenotazione (intervallo semiaperto {@code [oraInizio, oraFine)}).
     * @param oraFine ora di fine della prenotazione.
     * @param idSerie identificativo comune della serie ricorrente, oppure {@code null} se singola.
     * @param dataTermine data di termine originaria della serie, oppure {@code null} se singola.
     * @pre Tutti i parametri obbligatori sono non {@code null} e validati secondo le regole dell'SRS.
     * @post Viene creata un'istanza immutabile di {@code Prenotazione}.
     */
    public Prenotazione(String id, String codiceAula, String emailDocente,
            TipoAttivita tipoAttivita, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine,
            String idSerie, LocalDate dataTermine) {
        this.id = id;
        this.codiceAula = codiceAula;
        this.emailDocente = emailDocente;
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = idSerie;
        this.dataTermine = dataTermine;
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     *
     * @return stringa contenente l'ID della prenotazione.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getId() {
        return this.id;
    }

    /**
     * @brief Restituisce il codice dell'aula prenotata.
     *
     * @return codice univoco dell'aula.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getCodiceAula() {
        return this.codiceAula;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente titolare della prenotazione.
     *
     * @return e-mail del docente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getEmailDocente() {
        return this.emailDocente;
    }

    /**
     * @brief Restituisce il tipo di attività associato alla prenotazione.
     *
     * @return valore dell'enumerazione {@link TipoAttivita}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public TipoAttivita getTipoAttivita() {
        return this.tipoAttivita;
    }

    /**
     * @brief Restituisce la denominazione dell'attività prenotata.
     *
     * @return stringa contenente la denominazione.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getDenominazione() {
        return this.denominazione;
    }

    /**
     * @brief Restituisce la data della prenotazione.
     *
     * @return {@link LocalDate} del giorno della prenotazione.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public LocalDate getData() {
        return this.data;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     *
     * @return {@link LocalTime} di inizio.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public LocalTime getOraInizio() {
        return this.oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     *
     * @return {@link LocalTime} di fine.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public LocalTime getOraFine() {
        return this.oraFine;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente di appartenenza.
     *
     * @return {@code idSerie} se appartiene a una serie, altrimenti {@code null}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getIdSerie() {
        return this.idSerie;
    }

    /**
     * @brief Restituisce la data di termine della serie ricorrente.
     *
     * @return {@link LocalDate} di fine serie, oppure {@code null} se prenotazione singola.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public LocalDate getDataTermine() {
        return this.dataTermine;
    }

    /**
     * @brief Restituisce data e ora di inizio combinate in un {@link LocalDateTime}.
     *
     * @return {@link LocalDateTime} risultante da {@code data} e {@code oraInizio}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public LocalDateTime getInizio() {
        return LocalDateTime.of(this.data, this.oraInizio);
    }

    /**
     * @brief Verifica se la prenotazione inizia dopo l'istante indicato ({@code AS-06}).
     *
     * @param adesso istante di riferimento con cui confrontare l'inizio della prenotazione.
     * @return {@code true} se l'inizio è strettamente successivo ad {@code adesso}; {@code false} altrimenti.
     * @pre {@code adesso != null}.
     * @post Lo stato non cambia ({@code query}).
     */
    public boolean isFutura(LocalDateTime adesso) {
         if (adesso == null) {
            return false;
        }
        return this.getInizio().isAfter(adesso);
    }

    /**
     * @brief Indica se la prenotazione appartiene a una serie ricorrente settimanale.
     *
     * @return {@code true} se {@code idSerie != null}; {@code false} se è una prenotazione singola.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public boolean faParteDiSerie() {
        return this.idSerie != null;
    }

    /**
     * @brief Ordina le prenotazioni per data, ora di inizio e codice aula crescente ({@code RF-PRE-10}).
     *
     * @param p altra prenotazione con cui effettuare il confronto.
     * @return valore negativo, zero o positivo secondo l'ordinamento naturale previsto.
     * @pre {@code p != null}.
     * @post Lo stato non cambia ({@code query}).
     */
    @Override
    public int compareTo(Prenotazione p) {
          int risultato = this.data.compareTo(p.getData());
        if (risultato != 0) {
            return risultato;
        }

        risultato = this.oraInizio.compareTo(p.getOraInizio());
        if (risultato != 0) {
            return risultato;
        }

        return this.codiceAula.compareToIgnoreCase(p.getCodiceAula());
    }

    /**
     * @brief Confronta due prenotazioni in base al loro identificativo univoco {@code id}.
     *
     * @param obj oggetto da confrontare.
     * @return {@code true} se {@code obj} è una {@code Prenotazione} con lo stesso {@code id}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    @Override
    public boolean equals(Object obj) {
       if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof Prenotazione)) {
            return false;
        }

        Prenotazione altra = (Prenotazione) obj;
        if (this.id == null) {
            return altra.id == null;
        }
        return this.id.equals(altra.id);
    }

    /**
     * @brief Calcola il codice hash della prenotazione coerentemente con {@link #equals(Object)}.
     *
     * @return valore hash calcolato sull'identificativo {@code id}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    @Override
    public int hashCode() {
        if (this.id == null) {
            return 0;
        }
        return this.id.hashCode();
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     *
     * @return stringa descrittiva della prenotazione.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    @Override
    public String toString() {
         DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/uuuu");
        DateTimeFormatter formatoOra = DateTimeFormatter.ofPattern("HH:mm");

        String testo = this.data.format(formatoData) + " "
                + this.oraInizio.format(formatoOra) + "-" + this.oraFine.format(formatoOra)
                + " - Aula: " + this.codiceAula
                + " - Docente: " + this.emailDocente
                + " - " + this.denominazione + " (" + this.tipoAttivita + ")";

        if (faParteDiSerie() && this.dataTermine != null) {
            testo = testo + " [Termine serie: " + this.dataTermine.format(formatoData) + "]";
        }

        return testo;
    }

}
