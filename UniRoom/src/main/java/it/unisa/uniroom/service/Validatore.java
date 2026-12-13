package it.unisa.uniroom.service;

import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * @brief Controlli sui dati di aule, docenti e prenotazioni.
 *
 * Verifica che i dati rispettino i limiti e le regole dell'SRS (tabelle del
 * paragrafo 2.3). Se una regola è violata solleva una ValidazioneException che
 * indica il campo e la regola, così l'interfaccia può mostrare l'errore accanto
 * al campo giusto. Non modifica i dati e non accede al file.
 *
 * Il controllo dei duplicati e delle sovrapposizioni non è qui ma nei service
 * e in ControlloSovrapposizioni, perché richiede di guardare l'archivio.
 *
 * Tutte le regole sui dati sono scritte qui in un solo punto, così
 * l'inserimento da interfaccia e il caricamento da file controllano le stesse
 * cose. L'istante corrente arriva come parametro e non viene letto qui: così
 * nei test si può usare un orario fisso.
 *
 * I valori da controllare non sono precondizioni: possono essere qualsiasi
 * cosa, anche null, e se non sono validi il metodo solleva l'eccezione.
 *
 *
 * @invariant La classe non ha stato e non può essere istanziata: tutti i
 *            metodi sono static e il costruttore è privato.
 * @invariant Nessun metodo modifica i dati che riceve.
 * @invariant I limiti sono costanti con nome (NFR-MAN-04):
 *            PIANO_MIN <= PIANO_MAX, CAPIENZA_MIN <= CAPIENZA_MAX,
 *            ORA_MIN < ORA_MAX.
 *
 * @see ValidazioneException
 * @see ControlloSovrapposizioni
 *
 * @author StefaniaFriello
 */
public final class Validatore {

    /** @brief Lunghezza massima del codice di un'aula. */
    public static final int MAX_CODICE_AULA = 10;

    /** @brief Numero massimo di occorrenze di una serie ricorrente. */
    public static final int MAX_OCCORRENZE = 53;

    /** @brief Piano minimo ammesso per un'aula. */
    public static final int PIANO_MIN = -5;

    /** @brief Piano massimo ammesso per un'aula. */
    public static final int PIANO_MAX = 30;

    /** @brief Capienza minima ammessa per un'aula (e per il criterio di ricerca). */
    public static final int CAPIENZA_MIN = 1;

    /** @brief Capienza massima ammessa per un'aula (e per il criterio di ricerca). */
    public static final int CAPIENZA_MAX = 1000;

    /** @brief Lunghezza massima di nomi e cognomi (aula, edificio, docente). */
    public static final int MAX_NOME = 50;

    /** @brief Lunghezza massima dell'e-mail di un docente. */
    public static final int MAX_EMAIL = 100;

    /** @brief Lunghezza massima della denominazione di una prenotazione. */
    public static final int MAX_DENOMINAZIONE = 100;

    /** @brief Gli orari devono essere multipli di questo numero di minuti. */
    public static final int PASSO_MINUTI = 15;

    /** @brief Primo orario ammesso (00:00). */
    public static final LocalTime ORA_MIN = LocalTime.of(0, 0);

    /** @brief Ultimo orario ammesso (23:45). */
    public static final LocalTime ORA_MAX = LocalTime.of(23, 45);

    /** @brief Formato delle date scritte come testo (gg/mm/aaaa). */
    public static final String FORMATO_DATA = "dd/MM/uuuu";

    /**
     * @brief Costruttore privato: la classe contiene solo metodi static.
     */
    private Validatore(){}

    /**
     * @brief Elimina gli spazi iniziali e finali di un testo (RF-DAT-01).
     *
     * @param testo testo da normalizzare (può essere null).
     * @return il testo senza spazi iniziali e finali.
     *
     * @pre nessuna.
     * @post Se testo != null il risultato è uguale a testo.trim().
     */
    public static String normalizza(String testo){

        if (testo== null){
            
            return null;
            
        } else {
            
            return testo.trim();
            
        }

    }

    /**
     * @brief Controlla un campo di testo obbligatorio.
     *
     * @param testo        valore inserito.
     * @param campo        nome del campo, riportato nell'eccezione.
     * @param maxLunghezza numero massimo di caratteri ammessi.
     * @return il testo normalizzato.
     *
     * @throws ValidazioneException se il campo è null, vuoto (anche dopo la
     *                              normalizzazione) o supera maxLunghezza.
     *
     * @pre campo != null && maxLunghezza > 0
     * @post Il risultato è normalizzato e
     *       1 <= risultato.length() <= maxLunghezza.
     */
    public static String validaTesto(String testo, String campo, int maxLunghezza) throws ValidazioneException{

        String txt = normalizza(testo);
        
        if (txt == null || txt.isEmpty()){
            
            throw new ValidazioneException(campo, "Campo obbligatorio");
            
        } else if (txt.length() > maxLunghezza){
            
            throw new ValidazioneException(campo, "Massimo " + maxLunghezza + " caratteri");
            
        } else return txt;
        
    }

    /**
     * @brief Converte un testo in un intero compreso in un intervallo.
     *
     * @param testo valore inserito.
     * @param campo nome del campo, riportato nell'eccezione.
     * @param min   valore minimo ammesso (incluso).
     * @param max   valore massimo ammesso (incluso).
     * @return il valore intero.
     *
     * @throws ValidazioneException se il testo è vuoto, non è un intero o è
     *                              fuori dall'intervallo [min, max].
     *
     * @pre campo != null && min <= max
     * @post min <= risultato <= max
     */
    public static int validaIntero(String testo, String campo, int min, int max) throws ValidazioneException{

        String txt = normalizza(testo);
        
        if (txt == null || txt.isEmpty()){
            
            throw new ValidazioneException(campo, "Campo obbligatorio");
            
        } 
        
        int t = 0;
        
        try{
            
            t = Integer.parseInt(txt);
            
        } catch (NumberFormatException e) {
            
            throw new ValidazioneException(campo, "Deve essere un numero intero");
            
        }
        
        if(t<min || t>max){
            
            throw new ValidazioneException(campo, "Deve essere tra " + min + " e " + max);
            
        }
        
        return t;

    }

    /**
     * @brief Controlla il codice di un'aula.
     *
     * Il codice deve avere da 1 a MAX_CODICE_AULA caratteri tra lettere, cifre
     * e trattino.
     *
     * @param codice codice inserito.
     * @return il codice normalizzato.
     *
     * @throws ValidazioneException se il codice è vuoto, troppo lungo o contiene
     *                              caratteri non ammessi.
     *
     * @pre nessuna.
     * @post Il risultato contiene da 1 a MAX_CODICE_AULA caratteri, tutti
     *       lettere, cifre o trattini.
     */
    public static String validaCodiceAula(String codice) throws ValidazioneException{

        String t = validaTesto(codice,"codice", MAX_CODICE_AULA);
        
        for(int i=0; i<t.length(); i++){
            if(!Character.isDigit(t.charAt(i)) && !Character.isLetter(t.charAt(i)) && t.charAt(i) != '-'){
                
                throw new ValidazioneException("codice","Solo lettere, cifre e trattino");
                
            }
        }
        
        return t;

    }

    /**
     * @brief Controlla tutti i campi di un'aula (RF-DAT-05).
     *
     * Codice come in validaCodiceAula(), nome ed edificio obbligatori (max
     * MAX_NOME), piano da PIANO_MIN a PIANO_MAX, capienza da CAPIENZA_MIN a
     * CAPIENZA_MAX. Piano e capienza arrivano come testo, così si può indicare
     * il campo sbagliato se non sono interi.
     *
     * @param codice   codice dell'aula.
     * @param nome     nome dell'aula.
     * @param edificio edificio.
     * @param piano    piano, come testo.
     * @param capienza capienza, come testo.
     *
     * @throws ValidazioneException al primo campo non valido, con il nome del
     *                              campo e la regola violata.
     *
     * @pre nessuna.
     * @post Se il metodo termina senza eccezioni, tutti i campi rispettano i
     *       limiti della tabella «Aula» dell'SRS.
     */
    public static void validaAula(String codice, String nome, String edificio, String piano, String capienza) throws ValidazioneException{

        validaCodiceAula(codice);
        
        validaTesto(nome,"nome",MAX_NOME);
        
        validaTesto(edificio,"edificio",MAX_NOME);
        
        validaIntero(piano,"piano", PIANO_MIN, PIANO_MAX);
        
        validaIntero(capienza,"capienza", CAPIENZA_MIN, CAPIENZA_MAX);
        
    }

    /**
     * @brief Controlla il criterio facoltativo "capienza minima" delle ricerche.
     *
     * È usato dalla ricerca delle aule (UC-05) e da quella delle aule
     * disponibili (UC-11).
     *
     * @param testo valore inserito.
     * @return null se il campo è vuoto, altrimenti un intero da CAPIENZA_MIN a
     *         CAPIENZA_MAX.
     *
     * @throws ValidazioneException se il valore non è intero o è fuori intervallo.
     *
     * @pre nessuna.
     * @post risultato == null oppure CAPIENZA_MIN <= risultato <= CAPIENZA_MAX.
     */
    public static Integer validaCapienzaMinima(String testo) throws ValidazioneException{

        String txt = normalizza(testo);
        
        if(txt == null || txt.isEmpty()){
            
            return null;
            
        } else {
            
            return validaIntero(txt,"capienzaMinima",CAPIENZA_MIN,CAPIENZA_MAX);
            
        }

    }

    /**
     * @brief Controlla l'e-mail di un docente.
     *
     * Formato "partelocale@dominio", massimo MAX_EMAIL caratteri.
     *
     * @param email e-mail inserita.
     * @return l'e-mail normalizzata.
     *
     * @throws ValidazioneException se l'e-mail è vuota, troppo lunga o non ha un
     *                              formato valido.
     *
     * @pre nessuna.
     * @post Il risultato è normalizzato, ha al massimo MAX_EMAIL caratteri ed è
     *       nel formato «parte-locale\@dominio».
     */
    public static String validaEmail(String email) throws ValidazioneException{

        String txt = validaTesto(email, "email", MAX_EMAIL);
        
        int i = txt.indexOf('@');
        int f = txt.lastIndexOf('@');
        
        if(i == -1 || i!=f || i==0 || i == txt.length()-1) throw new ValidazioneException("email", "Formato non valido, atteso nome@dominio");

        else return txt;
    }

    /**
     * @brief Controlla tutti i campi di un docente (RF-DAT-06).
     *
     * E-mail come in validaEmail(), nome e cognome obbligatori (max MAX_NOME).
     *
     * @param email   e-mail istituzionale.
     * @param nome    nome.
     * @param cognome cognome.
     *
     * @throws ValidazioneException al primo campo non valido, con il nome del
     *                              campo e la regola violata.
     *
     * @pre nessuna.
     * @post Se il metodo termina senza eccezioni, tutti i campi rispettano i
     *       limiti della tabella «Docente» dell'SRS.
     */
    public static void validaDocente(String email,String nome,String cognome) throws ValidazioneException{

        validaEmail(email);
        validaTesto(nome, "nome", MAX_NOME);
        validaTesto(cognome, "cognome", MAX_NOME);
        
    }

    /**
     * @brief Converte una data scritta nel formato FORMATO_DATA (gg/mm/aaaa).
     *
     * Serve se la data si scrive in un campo di testo.
     *
     * @param testo data come testo.
     * @return la data convertita.
     *
     * @throws ValidazioneException se il formato è sbagliato o la data non esiste
     *                              (per esempio 31/02/2027).
     *
     * @pre nessuna.
     * @post Il risultato != null ed è una data esistente.
     */
    public static LocalDate validaData(String testo) throws ValidazioneException{

        String txt = normalizza(testo);
        
        if(txt==null || txt.isEmpty()) throw new ValidazioneException("data", "Campo obbligatorio");
        
        DateTimeFormatter formattatore = DateTimeFormatter.ofPattern(FORMATO_DATA).withResolverStyle(ResolverStyle.STRICT);
        
        LocalDate data = null;
        
        try{
            
            data = LocalDate.parse(txt,formattatore);
            
        }catch(DateTimeParseException e){
            
            throw new ValidazioneException("data","Data non valida, formato gg/mm/aaaa");
            
        }

        return data;
        
    }

    /**
     * @brief Controlla una fascia oraria.
     *
     * Gli orari devono essere presenti, multipli di PASSO_MINUTI (AS-05),
     * compresi tra ORA_MIN e ORA_MAX nello stesso giorno (AS-02), e la fine
     * deve essere dopo l'inizio. Quindi l'inizio va da 00:00 a 23:30 e la fine
     * da 00:15 a 23:45.
     *
     * @param inizio ora di inizio.
     * @param fine   ora di fine.
     *
     * @throws ValidazioneException se una delle regole non è rispettata.
     *
     * @pre nessuna.
     * @post Se il metodo termina senza eccezioni:
     *       ORA_MIN <= inizio < fine <= ORA_MAX e i minuti di inizio e fine
     *       sono multipli di PASSO_MINUTI.
     */
    public static void validaFascia(LocalTime inizio, LocalTime fine) throws ValidazioneException{

        if(inizio == null) throw new ValidazioneException("oraInizio", "Campo obbligatorio");
        
        if(fine == null) throw new ValidazioneException("oraFine", "Campo obbligatorio");
        
        if(inizio.isBefore(ORA_MIN) || inizio.isAfter(ORA_MAX)) throw new ValidazioneException("oraInizio", "Inizio non valido");
        
        if(fine.isBefore(ORA_MIN) || fine.isAfter(ORA_MAX)) throw new ValidazioneException("oraFine", "Fine non valido");
        
        if(inizio.getMinute() % PASSO_MINUTI != 0) throw new ValidazioneException("oraInizio", "Orario inizio non valido");
        if(inizio.getSecond() != 0 || inizio.getNano() != 0) throw new ValidazioneException("oraInizio", "Orario inizio non valido");
        
        if(fine.getMinute() % PASSO_MINUTI != 0) throw new ValidazioneException("oraFine", "Orario fine non valido");
        if(fine.getSecond() != 0 || fine.getNano() != 0) throw new ValidazioneException("oraFine", "Orario fine non valido");
        
        if(!fine.isAfter(inizio)) throw new ValidazioneException("oraFine", "Deve essere successiva all'ora di inizio");
        
    }

    /**
     * @brief Controlla tutti i campi di una prenotazione (RF-DAT-07).
     *
     * Tipo di attività obbligatorio, denominazione obbligatoria (max
     * MAX_DENOMINAZIONE), data presente, fascia valida come in validaFascia() e
     * inizio non precedente all'istante corrente (AS-10, RF-PRE-09a).
     *
     * @param tipo          tipo di attività.
     * @param denominazione denominazione dell'attività.
     * @param data          data della prenotazione.
     * @param inizio        ora di inizio.
     * @param fine          ora di fine.
     * @param adesso        istante corrente, passato dal chiamante.
     *
     * @throws ValidazioneException al primo campo non valido, con il nome del
     *                              campo e la regola violata.
     *
     * @pre adesso != null
     * @post Se il metodo termina senza eccezioni, tutti i campi rispettano i
     *       limiti della tabella «Prenotazione» dell'SRS e
     *       data + inizio non è precedente ad adesso.
     */
    public static void validaPrenotazione(TipoAttivita tipo, String denominazione, LocalDate data, LocalTime inizio, LocalTime fine, LocalDateTime adesso) throws ValidazioneException{

        if (tipo == null) throw new ValidazioneException("tipoAttivita", "Campo obbligatorio");
        
        validaTesto(denominazione,"denominazione", MAX_DENOMINAZIONE);
        
        if(data == null) throw new ValidazioneException("data", "Campo obbligatorio");
        
        validaFascia(inizio,fine);
        
        if(LocalDateTime.of(data, inizio).isBefore(adesso)) throw new ValidazioneException("data", "Non si può prenotare nel passato");
        
        
    }

    /**
     * @brief Controlla la data di termine di una serie ricorrente.
     *
     * @param dataInizio  data della prima occorrenza.
     * @param dataTermine data di termine della serie.
     *
     * @throws ValidazioneException se la data di termine manca o è precedente
     *                              alla data iniziale.
     *
     * @pre dataInizio != null (già controllata da validaPrenotazione()).
     * @post Se il metodo termina senza eccezioni:
     *       dataTermine != null && !dataTermine.isBefore(dataInizio).
     */
    public static void validaDataTermine(LocalDate dataInizio, LocalDate dataTermine) throws ValidazioneException{

        if(dataTermine == null) throw new ValidazioneException("dataTermine", "Campo obbligatorio per una serie");
        else if (dataTermine.isBefore(dataInizio)) throw new ValidazioneException("dataTermine", "Non può essere precedente alla data iniziale");
        
    }

    /**
     * @brief Controlla il numero di occorrenze calcolate per una serie (RF-PRE-05).
     *
     * @param numero numero di occorrenze.
     *
     * @throws ValidazioneException (campo "dataTermine") se le occorrenze sono
     *                              più di MAX_OCCORRENZE.
     *
     * @pre numero >= 1
     * @post Se il metodo termina senza eccezioni: numero <= MAX_OCCORRENZE.
     */
    public static void validaNumeroOccorrenze(int numero)throws ValidazioneException{

        if(numero > MAX_OCCORRENZE) throw new ValidazioneException("dataTermine", "Massimo numero di occorrenze: " + MAX_OCCORRENZE);
        
    }

    /**
     * @brief Controlla tutti i dati di un archivio letto dal file.
     *
     * Verifica i campi di aule, docenti e prenotazioni, l'unicità delle chiavi
     * e che ogni prenotazione si riferisca ad aule e docenti esistenti. Le
     * sovrapposizioni sono controllate a parte da ControlloSovrapposizioni.
     * È usato da FileArchivioRepository.carica() (UC-18, RF-PER-04).
     *
     * @param archivio archivio da controllare.
     *
     * @throws ValidazioneException se un dato non rispetta le regole.
     *
     * @pre archivio != null
     * @post Se il metodo termina senza eccezioni, tutte le entità rispettano
     *       RF-DAT-05, RF-DAT-06 e RF-DAT-07 e l'archivio soddisfa RF-DAT-02 e
     *       RF-DAT-03.
     * @post L'archivio non viene modificato.
     */
    public static void validaArchivio(Archivio archivio) throws ValidazioneException{

        Set<String> codici = new HashSet<>();
        
        for(Aula a : archivio.getAule()){
            
            validaAula(a.getCodice(),a.getNome(),a.getEdificio(),String.valueOf(a.getPiano()),String.valueOf(a.getCapienza()));
            
            if (!codici.add(a.getCodice().toLowerCase(Locale.ROOT))) throw new ValidazioneException("codice", "Codice duplicato: " + a.getCodice());
            
        }
        
        Set<String> email = new HashSet<>();
        
        for(Docente d : archivio.getDocenti()){
            
            validaDocente(d.getEmail(),d.getNome(),d.getCognome());
            
            if (!email.add(d.getEmail().toLowerCase(Locale.ROOT))) throw new ValidazioneException("email", "Email duplicata: " + d.getEmail());
            
        }
        
        for(Prenotazione p : archivio.getPrenotazioni()){
            
            if(p.getTipoAttivita() == null ) throw new ValidazioneException("tipoAttivita", "Tipo Attività non valida");
            
            validaTesto(p.getDenominazione(),"denominazione", MAX_DENOMINAZIONE);
            
            if(p.getData() == null) throw new ValidazioneException("data", "Data non valida");
            
            validaFascia(p.getOraInizio(),p.getOraFine());
            
            if(p.getCodiceAula() == null || !codici.contains(p.getCodiceAula().toLowerCase(Locale.ROOT))) throw new ValidazioneException("aula", "Aula inesistente");
            
            if(p.getEmailDocente() == null || !email.contains(p.getEmailDocente().toLowerCase(Locale.ROOT))) throw new ValidazioneException("docente", "Docente inesistente");
            
            if(p.getIdSerie() != null) validaDataTermine(p.getData(),p.getDataTermine());
            
        }
    }

}
