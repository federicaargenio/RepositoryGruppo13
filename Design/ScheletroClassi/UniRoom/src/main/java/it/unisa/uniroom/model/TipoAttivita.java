
package it.unisa.uniroom.model;

/**
 * @brief Enumerazione dei tipi di attività ammessi per una prenotazione ({@code RF-DAT-07}).
 *
 * @invariant Ogni valore dell'enumerazione possiede un'etichetta non vuota in italiano.
 */
public enum TipoAttivita {
    
    /**@brief Lezione frontale o di laboratorio */
    LEZIONE("Lezione"), 
    
    /**@brief Appello o prova d'esame*/
    ESAME("Esame"),
   
    /**@brief Seminario didattico o scientifico*/
    SEMINARIO("Seminario"),

    /**@brief Seduta di laurea*/
    LAUREA("Laurea"),
    
    /**@brief Riunione dipartimentale o di commissione*/
    RIUNIONE("Riunione"),
    
    /**@brief Altra attività autorizzata*/
    ALTRO("Altro");
    
    private final String etichetta;
    
    private TipoAttivita(String etichetta){
        this.etichetta = etichetta;
    }
    
    /**
     * @brief Restituisce il nome leggibile in italiano del tipo di attività.
     *
     * @return stringa non vuota da mostrare nell'interfaccia utente.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public String getEtichetta(){
        return this.etichetta;
    }
    
}
