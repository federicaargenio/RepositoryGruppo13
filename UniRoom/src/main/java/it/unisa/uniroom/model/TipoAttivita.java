package it.unisa.uniroom.model;

/**
 * @brief Enumerazione dei tipi di attività ammessi per una prenotazione ({@code RF-DAT-07}).
 *
 * I testi leggibili in italiano mostrati nell'interfaccia utente sono gestiti
 * dalla classe {@code Messaggi} del package {@code it.unisa.uniroom.ui}.
 */
public enum TipoAttivita {

    /** @brief Lezione frontale o di laboratorio. */
    LEZIONE,

    /** @brief Appello o prova d'esame. */
    ESAME,

    /** @brief Seminario didattico o scientifico. */
    SEMINARIO,

    /** @brief Seduta di laurea. */
    LAUREA,

    /** @brief Riunione dipartimentale o di commissione. */
    RIUNIONE,

    /** @brief Altra attività autorizzata. */
    ALTRO;

}
