package it.unisa.uniroom.service;

import it.unisa.uniroom.exception.ElementoDuplicatoException;
import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.exception.VincoloIntegritaException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.persistence.ArchivioRepository;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * @brief Logica di gestione dei docenti dell'archivio.
 *
 * Il service:
 * - inserisce un docente solo se i dati sono validi e l'e-mail non è già presente;
 * - modifica nome e cognome, mentre l'e-mail resta immutabile;
 * - indica quante prenotazioni sono collegate a un docente, così l'interfaccia
 *   può rifiutare la cancellazione prima di chiedere la conferma;
 * - cancella un docente solo se non ha prenotazioni collegate, ripetendo
 *   comunque il controllo;
 * - restituisce l'elenco ordinato per cognome e, a parità, per nome;
 * - cerca per cognome (sottostringa) e per e-mail (corrispondenza esatta).
 *
 * I docenti non sono in una collezione propria del service ma nell'Archivio.
 * I metodi che modificano l'archivio, dopo la modifica, chiamano
 * repository.salva(archivio); se il salvataggio fallisce la modifica resta in
 * memoria e il service rilancia la PersistenzaException (RF-PER-05).
 *
 * I dati in input non sono precondizioni: sono controllati dal service, che
 * solleva un'eccezione se non sono validi. Se un controllo di validazione o di
 * integrità fallisce, l'archivio resta invariato (PO-01).
 *
 * Conosce solo l'interfaccia ArchivioRepository e non la classe che scrive il
 * file. Non importa classi JavaFX ed è usato da VistaDocenti, DocenteForm e
 * PrenotazioneForm.
 *
 *
 * @invariant archivio != null && repository != null
 * @invariant Dopo ogni operazione le e-mail dei docenti sono univoche senza
 *            distinguere maiuscole e minuscole (RF-DAT-02) e non esistono
 *            prenotazioni che si riferiscono a un docente inesistente
 *            (RF-DAT-03, NFR-AFF-04).
 * @invariant Ogni docente dell'archivio rispetta i limiti di RF-DAT-06.
 *
 * @see Validatore
 * @see Archivio
 * @see ArchivioRepository
 *
 * @author StefaniaFriello
 */
public class DocenteService {

    /** @brief Archivio in memoria condiviso con gli altri service, ricevuto nel costruttore. */
    private Archivio archivio;

    /** @brief Repository usato per salvare l'archivio dopo ogni modifica. */
    private ArchivioRepository repository;

    /**
     * @brief Ordinamento dei docenti: per cognome e, a parità, per nome,
     *        senza considerare maiuscole e accenti.
     */
    private static final Comparator<Docente> ORDINE_DOCENTI = creaOrdine();

    /**
     * @brief Costruisce il comparatore usato per ORDINE_DOCENTI.
     *
     * Usa un Collator italiano con forza PRIMARY, che ignora maiuscole e accenti.
     *
     * @return il comparatore per cognome e poi per nome.
     */
    private static Comparator<Docente> creaOrdine(){

        Collator c = Collator.getInstance(Locale.ITALIAN);
        c.setStrength(Collator.PRIMARY);
        return Comparator.comparing(Docente::getCognome,c).thenComparing(Docente::getNome,c);

    }

    /**
     * @brief Crea il service dei docenti.
     *
     * @param archivio   archivio in memoria, lo stesso passato agli altri service.
     * @param repository repository usato per salvare l'archivio.
     *
     * @pre archivio != null && repository != null
     * @pre archivio rispetta RF-DAT-02, RF-DAT-03 e RF-DAT-04 (è stato caricato
     *      e verificato da ArchivioRepository.carica()).
     * @post Il service lavora sull'archivio e sul repository ricevuti.
     */
    public DocenteService(Archivio archivio, ArchivioRepository repository){

        this.archivio = archivio;
        this.repository = repository;

    }

    /**
     * @brief Inserisce un nuovo docente nell'archivio e salva.
     *
     * Elimina gli spazi iniziali e finali, controlla i campi con
     * Validatore.validaDocente(), verifica che l'e-mail non sia già presente,
     * crea il docente, lo aggiunge all'archivio e salva (UC-17).
     *
     * @param email   e-mail istituzionale (chiave del docente, max 100 caratteri).
     * @param nome    nome del docente (max 50 caratteri).
     * @param cognome cognome del docente (max 50 caratteri).
     * @return il docente inserito.
     *
     * @throws ValidazioneException       se un campo è vuoto, troppo lungo o
     *                                    l'e-mail non ha un formato valido.
     * @throws ElementoDuplicatoException se esiste già un docente con la stessa
     *                                    e-mail (senza distinguere maiuscole e minuscole).
     * @throws PersistenzaException       se il salvataggio fallisce; il docente
     *                                    resta comunque in memoria.
     *
     * @pre nessuna sui parametri (possono essere anche null o vuoti: sono
     *      controllati dal metodo).
     * @post In caso di successo: trovaDocente(email) restituisce il docente
     *       inserito, con i campi senza spazi iniziali e finali; il numero di
     *       docenti è aumentato di 1 e l'archivio è salvato su file.
     * @post In caso di ValidazioneException o ElementoDuplicatoException
     *       l'archivio è invariato (PO-01).
     */
    public Docente inserisciDocente(String email, String nome, String cognome) throws ValidazioneException, ElementoDuplicatoException, PersistenzaException{

        Validatore.validaDocente(email,nome,cognome);
        
        email = Validatore.normalizza(email);
        nome = Validatore.normalizza(nome);
        cognome = Validatore.normalizza(cognome);
        
        if (trovaDocente(email) != null) throw new ElementoDuplicatoException(email);
        
        Docente d = new Docente(email,nome,cognome);
        archivio.aggiungiDocente(d);
        repository.salva(archivio);
        return d;

    }

    /**
     * @brief Modifica nome e cognome di un docente esistente e salva.
     *
     * Valida prima i nuovi valori e solo dopo recupera il docente e chiama i
     * metodi set: così una modifica non valida non lascia il docente
     * modificato a metà. L'e-mail non cambia.
     *
     * @param email   e-mail del docente da modificare.
     * @param nome    nuovo nome.
     * @param cognome nuovo cognome.
     * @return il docente aggiornato.
     *
     * @throws ValidazioneException         se nome o cognome non sono validi.
     * @throws ElementoNonTrovatoException  se non esiste un docente con quell'e-mail
     *                                      (controllo difensivo: dall'interfaccia il
     *                                      docente è scelto dalla tabella).
     * @throws PersistenzaException         se il salvataggio fallisce; la modifica
     *                                      resta in memoria.
     *
     * @pre nessuna sui parametri (sono controllati dal metodo).
     * @post In caso di successo: il docente ha nome e cognome nuovi (senza spazi
     *       iniziali e finali), l'e-mail è invariata, le prenotazioni collegate
     *       non cambiano e l'archivio è salvato su file.
     * @post In caso di ValidazioneException o ElementoNonTrovatoException
     *       l'archivio è invariato (PO-01).
     */
    public Docente modificaDocente(String email, String nome, String cognome) throws ValidazioneException, ElementoNonTrovatoException, PersistenzaException{

        nome = Validatore.validaTesto(nome, "nome", Validatore.MAX_NOME);
        cognome = Validatore.validaTesto(cognome, "cognome", Validatore.MAX_NOME);
        
        Docente d = trovaDocente(email);
        
        if(email == null || d == null) throw new ElementoNonTrovatoException(email);
        
        d.setNome(nome);
        d.setCognome(cognome);
        
        repository.salva(archivio);
        return d;

    }

    /**
     * @brief Cancella un docente senza prenotazioni collegate e salva.
     *
     * Ripete il controllo sulle prenotazioni collegate anche se l'interfaccia
     * lo ha già fatto, così RF-DAT-03 è garantito anche quando il metodo è
     * chiamato da altre parti (per esempio dai test).
     *
     * @param email e-mail del docente da cancellare.
     *
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'e-mail.
     * @throws VincoloIntegritaException   se il docente ha prenotazioni collegate
     *                                     (passate o future, AS-07); contiene il
     *                                     loro numero.
     * @throws PersistenzaException        se il salvataggio fallisce; la
     *                                     cancellazione resta in memoria.
     *
     * @pre nessuna sul parametro (è controllato dal metodo).
     * @post In caso di successo: trovaDocente(email) == null, il numero di
     *       docenti è diminuito di 1, non esistono prenotazioni con riferimenti
     *       pendenti (RF-DAT-03) e l'archivio è salvato su file.
     * @post In caso di ElementoNonTrovatoException o VincoloIntegritaException
     *       l'archivio è invariato (PO-01).
     */
    public void cancellaDocente(String email) throws ElementoNonTrovatoException, VincoloIntegritaException, PersistenzaException{

        Docente d;
        d = trovaDocente(email);
        
        if(d == null) throw new ElementoNonTrovatoException(email);
        
        int numero = archivio.contaPrenotazioniDocente(email.trim());
        if(numero > 0) throw new VincoloIntegritaException(email,numero);
        
        archivio.rimuoviDocente(email.trim());
        repository.salva(archivio);
        
    }

    /**
     * @brief Conta le prenotazioni (passate e future) collegate a un docente.
     *
     * È usato da VistaDocenti prima di aprire la finestra di conferma della
     * cancellazione. Usa Archivio.contaPrenotazioniDocente().
     *
     * @param email e-mail del docente.
     * @return il numero di prenotazioni collegate (0 se non ce ne sono).
     *
     * @throws ElementoNonTrovatoException se non esiste un docente con quell'e-mail.
     *
     * @pre nessuna sul parametro (è controllato dal metodo).
     * @post Il valore restituito è >= 0; l'archivio non viene modificato.
     */
    public int contaPrenotazioniCollegate(String email) throws ElementoNonTrovatoException{

        if (trovaDocente(email) == null) throw new ElementoNonTrovatoException(email);
        return archivio.contaPrenotazioniDocente(email.trim());
        
    }

    /**
     * @brief Restituisce il docente con l'e-mail indicata.
     *
     * È usato da VistaPrenotazioni per mostrare cognome e nome del docente in
     * ogni riga dell'elenco.
     *
     * @param email e-mail del docente (senza distinguere maiuscole e minuscole).
     * @return il docente trovato, oppure null se non esiste.
     *
     * @pre nessuna.
     * @post L'archivio non viene modificato.
     */
    public Docente trovaDocente(String email){

        if(email == null || email.trim().isEmpty()) return null;
        else return archivio.trovaDocente(email.trim());

    }

    /**
     * @brief Restituisce tutti i docenti dell'archivio, ordinati con ORDINE_DOCENTI.
     *
     * @return una copia dell'elenco dei docenti, ordinata per cognome e, a
     *         parità, per nome; lista vuota se non ci sono docenti.
     *
     * @pre nessuna.
     * @post Il risultato != null, contiene tutti e soli i docenti dell'archivio
     *       ed è ordinato con ORDINE_DOCENTI.
     * @post L'archivio non viene modificato; modificare la lista restituita non
     *       modifica l'archivio.
     */
    public List<Docente> elencaDocenti(){

        List<Docente> doc = archivio.getDocenti();
        doc.sort(ORDINE_DOCENTI);
        return doc;
    }

    /**
     * @brief Cerca i docenti per cognome e/o e-mail.
     *
     * Il cognome deve contenere il testo cercato (sottostringa), l'e-mail deve
     * essere uguale; in entrambi i casi senza distinguere maiuscole e minuscole.
     * Se sono compilati entrambi i criteri si combinano in AND; se sono vuoti
     * entrambi restituisce l'elenco completo.
     *
     * @param cognome cognome o parte del cognome (null o vuoto = nessun filtro).
     * @param email   e-mail esatta (null o vuota = nessun filtro).
     * @return l'elenco dei docenti trovati, ordinato con ORDINE_DOCENTI;
     *         lista vuota se nessun docente corrisponde.
     *
     * @pre nessuna.
     * @post Il risultato != null, contiene tutti e soli i docenti che
     *       soddisfano i criteri compilati ed è ordinato con ORDINE_DOCENTI.
     * @post Se entrambi i criteri sono vuoti il risultato è uguale a
     *       elencaDocenti().
     * @post L'archivio non viene modificato.
     */
        public List<Docente> cercaDocenti(String cognome, String email){

        cognome = Validatore.normalizza(cognome);
        email = Validatore.normalizza(email);

        boolean senzaCognome = (cognome == null || cognome.isEmpty());
        boolean senzaEmail = (email == null || email.isEmpty());

        if (senzaCognome && senzaEmail) return elencaDocenti();

        if (!senzaCognome) cognome = cognome.toLowerCase(Locale.ROOT);

        List<Docente> doc = new ArrayList<>();

        for (Docente d : archivio.getDocenti()){

            boolean okCognome = senzaCognome || d.getCognome().toLowerCase(Locale.ROOT).contains(cognome);
            boolean okEmail = senzaEmail || d.getEmail().equalsIgnoreCase(email);

            if (okCognome && okEmail) doc.add(d);
        }

        doc.sort(ORDINE_DOCENTI);
        return doc;

    }

}
