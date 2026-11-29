//Giovanni
package it.unisa.uniroom.model;

import java.time.LocalDate;
import java.time.LocalTime;


/**
 * @brief Rappresenta una singola prenotazione d'aula o una lezione appartenente a una serie settimanale.
 *
 * Mantiene riferimenti unidirezionali verso {@link Aula} e {@link Docente} per ridurre l'accoppiamento.
 * Tutti i suoi campi sono immutabili ({@code final}), inclusi gli eventuali {@code idSerie} e
 * {@code dataTermineSerie} che restano invariati anche dopo cancellazioni parziali ({@code AS-11}).
 *
 * 
 */
public class Prenotazione {
    
   //Definizione costanti
    /** @brief Numero massimo di occorrenze ammesse per una serie ricorrente ({@code RF-PRE-05}). */
    public static final int MAX_OCCORRENZE_SERIE = 53;

    /** @brief Lunghezza massima della denominazione dell'attività ({@code RF-DAT-07}). */
    public static final int MAX_LEN_DENOMINAZIONE = 100;

    /** @brief Passo in minuti richiesto per gli orari di inizio e fine ({@code AS-05}, {@code RF-PRE-09c}). */
    public static final int PASSO_MINUTI = 15;
    
    
    //definizione attributi e costruttore
    private final String id;
    private final LocalDate data;
    private final LocalTime oraInizio;
    private final LocalTime oraFine;
    private final TipoAttivita tipoAttivita; 
    private final String denominazione; 
    private final String idSerie;
    private final LocalDate dataTermineSerie;
    
    /**
     * @brief Costruisce una prenotazione singola ({@code idSerie == null}) o un'occorrenza di serie
     * 
     * @param id identificativo della prenotazione
     * @param aula aula prenotata
     * @param docente docente responsabile della prenotazione
     * @param data giorno della prenotazione 
     * @param oraInizio ora di inizio della prenotazione(incluso nell'insieme, sempre multiplo di 15 minuti)
     * @param oraFine ora di fine della prenotazione(escluso dall'insieme, sempre multiplo di 15 minuti)
     * @param tipo tipo di attività legato alla prenotazione fatta
     * @param denominazione nome del corso o dell'evento (max 100 caratteri)
     * @param idSerie identificativo della serie di prenotazioni, altrimenti {@code null}
     * @param dataTermineSerie data di termine originaria della serie se ricorrente, altrimenti {@code null}
     * @pre Tutti i parametri obbligatori sono non {@code null} e rispettano {@code RF-DAT-07}
     * @post È creata un'istanza immutabile di {@code Prenotazione}
     */
    public Prenotazione(String id, Aula aula, Docente docente, LocalDate data, LocalTime oraInizio, LocalTime oraFine, TipoAttivita tipo,
            String denominazione, String idSerie, LocalDate dataTermineSerie){
        this.id = id;
        this.aula = aula;
        this.docente = docente;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.idSerie = idSerie;
        this.dataTermineSerie = dataTermineSerie;
    }
    
    //metodi
    
    /**
     * @brief Restituisce l'identificativo univoco della prenotazione
     * 
     * @return stringa non {@code null} contenente l'ID
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public String getId(){
        return this.id;
    }
    
    
    
    /**
     * @brief Restituisce l'aula prenotata
     * 
     * @return istanza non {@code null} di {@link Aula}
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public Aula getAula(){
        return this.aula;
    }
    
    
    
    /**
     * @brief Restituisce il nome del docente che ha prenotato l'aula
     * 
     * @return istanza non {@code null} di {@link Docente}
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public Docente getDocente(){
        return this.docente;
    }
    
    
    
    /**
     * @brief Restituisce il giorno in cui avverrà la prenotazione
     * 
     * @return un LocalDate non {@code null} che contiene il giorno della prenotazione
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public LocalDate getData(){
        return this.data;
    }
    
    
    
    /**
     * @brief Restituisce l'orario di inizio della prenotazione
     * 
     * @return un LocalTime non {@code null} con l'inizio della prenotazione in multipli da 15 minuti
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public LocalTime getOraInizio(){
        return this.oraInizio;
    }
    
    
    
    /**
     * @brief Restituisce l'orario di fine della prenotazione
     * 
     * @return  un LocalTime non {@code null} con la fine della prenotazione in multipli da 15 minuti
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public LocalTime getOraFine(){
        return this.oraFine;
    }
    
    
    
    /**
     * @brief Restituisce il tipo di attività associato alla prenotazione
     * 
     * @return oggetto {@link TipoAttivita} non nullo contenente il tipo di attività
     *@pre nessuna precondizone
     * @post lo stato non cambia {@code query}
     */
    public TipoAttivita getTipoAttivita(){
        return this.tipoAttivita;
    }
    
  
    
    /**
     * @brief Restituisce la descrizione della prenotazione
     * 
     * @return {@code String} non {@code null} contentente la descrizione
     * @pre nessuna precondizone
     * @post lo stato non cambia {@code query}
     */
    public String getDenominazione(){
        return this.denominazione;
    }
    
    
    
    /**
     * @brief Restituisce l'identificativo della serie ricorrente
     * 
     * @return {@code String} con {@code idSerie}, altrimenti {@code null} se è una prenotazione singola
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public String getIdSerie(){
        return this.idSerie;
    }
    
    
    
    /**
     * @brief Restituisce il giorno in cui termina la serie ricorrente
     * 
     * @return {@code LocalDate} con {@code dataTermineSerie} oppure {@code null} se è una prenotazione singola
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public LocalDate getDataTermineSerie(){
        return this.dataTermineSerie;
    }
    
    
    /**
     * @brief Indica se la prenotazione è appartenente a una serie ricorrente settimanale 
     * 
     * @return {@code true} se {@code idSerie != null}; {@code false} se è una prenotazione singola
     * @pre nessuna precondizione
     * @post lo stato non cambia {@code query}
     */
    public boolean isRicorrente(){
        throw new UnsupportedOperationException("Da implementare");
    }
    
    
    /**
     * @brief  Verifica se questa prenotazione si sovrappone all'intervallo semiaperto {@code [inizio, fine)} nella data indicata
     * 
     * @param data giorno in cui avverrà la prenotazione
     * @param inizio ora e minuto(in multipli di 15 minuti)di inizio della prenotazione
     * @param fine ora e minuto(in multipli di 15 minuti) di fine della prenotazione
     * @return {@code true} se nella stessa data vale {@code oraInizio < fine && oraFine > inizio}; {@code false} altrimenti
     * @pre {@code data != null && inizio != null && fine !=null && inizio.isBefore(fine)}
     * @post lo stato non cambia {@code query}; fasce consecutive restituiscono {@code false}
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine){
        throw new UnsupportedOperationException("Da implementare");
    }
    
    
    //override
    
    
    
    
    /**
     * @brief Confronta due prenotazioni in base al loro identificativo univoco {@code id}.
     *
     * @param obj oggetto da confrontare.
     * @return {@code true} se {@code obj} è una {@code Prenotazione} con lo stesso {@code id}.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    @Override 
    public boolean equals(Object obj){
        throw new UnsupportedOperationException("Da implementare");
    }
    
    
}
