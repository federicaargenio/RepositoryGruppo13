package it.unisa.uniroom.exception;

public abstract class UniRoomException extends Exception{
    private final String messaggioUtente;
    private final String azioneCorrettiva;
    
    //il costruttore è protected così che sia accessibile solo alle classi di questo package o quelle che lo estendono
    protected UniRoomException(Throwable causa, String messaggioUtente, String azioneCorrettiva) {
        super(causa);
        this.messaggioUtente = messaggioUtente;
        this.azioneCorrettiva = azioneCorrettiva;
    
    }
    
    public String getMessaggioUtente(){
        return this.messaggioUtente;
    }
    
    public String getAzioneCorrettiva(){
        return this.azioneCorrettiva;
    }
    
    public String getMessaggioCompleto(){
        StringBuilder sb = new StringBuilder();
        sb.append("Problema: ").append(getMessaggioUtente());
        sb.append(" - Suggerimento per correggerlo: ").append(getAzioneCorrettiva());
        return sb.toString();
    }

}
