/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.uniroom.ui;

import javafx.application.Application;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 *
 * @author Federica Argenio (0612710652)
 */
public class FinestraPrincipale extends Application {
    private TabPane schede;
    private VistaAule vistaAule;
    private VistaDocenti vistaDocenti;
    private VistaPrenotazioni vistaPrenotazioni;
    private VistaDisponibilita vistaDisponibilita;
    private PrenotazioneForm form;
    
    @Override
    public void start(Stage primaryStage) throws Exception {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
    
    public static void main (String[] args){
        
    }
    
}
