package it.unisa.uniroom.exception;

import it.unisa.uniroom.model.Prenotazione;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Segnala un conflitto di orario con una o più prenotazioni già presenti nell'archivio.
 *
 * Raccoglie in due liste immutabili distinte le prenotazioni in conflitto per aula
 * ({@code RF-PRE-06}) e quelle in conflitto per docente ({@code RF-PRE-07}), consentendo
 * a {@code ConflittiDialog} di costruire la tabella riepilogativa dei conflitti ({@code RF-UI-07}).
 *
 * @invariant {@code conflittiAula != null && conflittiDocente != null}; entrambe le liste sono non modificabili.
 *
 * @see UniRoomException
 * @see Prenotazione
 * @author Giovanni Carillo
 */
public class SovrapposizioneException extends UniRoomException {

    /** @brief Identificativo di versione per la serializzazione. */
    private static final long serialVersionUID = 1L;

    /** @brief Messaggio tecnico predefinito associato all'eccezione di sovrapposizione. */
    private static final String MSG_SOVRAPPOSIZIONE = "Sovrapposizione rilevata";

    /** @brief Elenco non modificabile delle prenotazioni in conflitto per la stessa aula. */
    private final List<Prenotazione> conflittiAula;

    /** @brief Elenco non modificabile delle prenotazioni in conflitto per lo stesso docente. */
    private final List<Prenotazione> conflittiDocente;

    /**
     * @brief Costruisce l'eccezione con gli elenchi delle prenotazioni in conflitto per aula e per docente.
     *
     * @param conflittiAula elenco delle prenotazioni già presenti che occupano la stessa aula nella fascia richiesta.
     * @param conflittiDocente elenco delle prenotazioni già presenti che impegnano lo stesso docente nella fascia richiesta.
     * @pre Nessuna precondizione (eventuali riferimenti {@code null} sono convertiti in liste vuote).
     * @post Viene creata un'istanza di {@code SovrapposizioneException} con copie non modificabili delle liste dei conflitti.
     */
    public SovrapposizioneException(List<Prenotazione> conflittiAula, List<Prenotazione> conflittiDocente) {
        super(MSG_SOVRAPPOSIZIONE);
        this.conflittiAula = conflittiAula != null
                ? Collections.unmodifiableList(new ArrayList<>(conflittiAula))
                : Collections.emptyList();
        this.conflittiDocente = conflittiDocente != null
                ? Collections.unmodifiableList(new ArrayList<>(conflittiDocente))
                : Collections.emptyList();
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni in conflitto sull'aula.
     *
     * @return lista non modificabile delle prenotazioni in conflitto per aula (mai {@code null}).
     * @pre Nessuna precondizione.
     * @post Lo stato dell'eccezione non cambia ({@code query}).
     */
    public List<Prenotazione> getConflittiAula() {
        return this.conflittiAula;
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni in conflitto sul docente.
     *
     * @return lista non modificabile delle prenotazioni in conflitto per docente (mai {@code null}).
     * @pre Nessuna precondizione.
     * @post Lo stato dell'eccezione non cambia ({@code query}).
     */
    public List<Prenotazione> getConflittiDocente() {
        return this.conflittiDocente;
    }

}
