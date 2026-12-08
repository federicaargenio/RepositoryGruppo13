package it.unisa.uniroom.exception;

import it.unisa.uniroom.model.Prenotazione;
import java.util.List;

/**
 * @brief Segnala un conflitto di orario con una o più  prenotazioni già  presenti nell'archivio.
 *
 * Raccoglie in due strutture separate le prenotazioni in conflitto per aula e in conflitto per docente,
 * dove un conflitto può riguardare l'aula, il docente o entrambi.
 */
public class SovrapposizioneException extends UniRoomException {
    
    

    private final List<Prenotazione> conflittiAula;
    private final List<Prenotazione> conflittiDocente;

    /**
     * @brief Costruisce l'eccezione con gli elenchi delle prenotazioni in conflitto per aula e per docente.
     *
     * @param conflittiAula elenco delle prenotazioni già  presenti che occupano la stessa aula nella fascia richiesta.
     * @param conflittiDocente elenco delle prenotazioni già  presenti che impegnano lo stesso docente nella fascia richiesta.
     * @pre Nessuna precondizione.
     * @post Viene creata un'istanza di {@code SovrapposizioneException} con le liste dei conflitti.
     */
    public SovrapposizioneException(List<Prenotazione> conflittiAula, List<Prenotazione> conflittiDocente) {
        super("Sovrapposizione rilevata");
        this.conflittiAula = conflittiAula;
        this.conflittiDocente = conflittiDocente;
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni in conflitto su un'aula.
     *
     * @return Una collection (lista) delle prenotazioni in conflitto per aula.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public List<Prenotazione> getConflittiAula() {
        return this.conflittiAula;
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni in conflitto sul docente.
     *
     * @return Una collection (lista) delle prenotazioni in conflitto per docente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public List<Prenotazione> getConflittiDocente() {
        return this.conflittiDocente;
    }

}
