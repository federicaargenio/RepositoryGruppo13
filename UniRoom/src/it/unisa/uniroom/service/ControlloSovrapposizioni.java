/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.service;

import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Prenotazione;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 *
 * @author Federica Argenio (0612710652)
 */
public class ControlloSovrapposizioni {
    private Archivio archivio;
    
    public ControlloSovrapposizioni(Archivio archivio){
        this.archivio = archivio;
    }
    
    public List<Prenotazione> conflittiAula (String codiceAula, LocalDate data, LocalTime inizio, LocalTime fine){
        return null;
    }
    
    public List<Prenotazione> conflittiDocente (String emailDocente, LocalDate data, LocalTime inizio, LocalTime fine){
        return null;
    }
    
    public boolean esistonoSovrapposizioni(){
        return false;
    }
    
}
