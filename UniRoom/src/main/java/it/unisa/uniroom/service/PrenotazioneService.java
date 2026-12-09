package it.unisa.uniroom.service;

import it.unisa.uniroom.exception.ElementoNonTrovatoException;
import it.unisa.uniroom.exception.PersistenzaException;
import it.unisa.uniroom.exception.SovrapposizioneException;
import it.unisa.uniroom.exception.ValidazioneException;
import it.unisa.uniroom.model.Archivio;
import it.unisa.uniroom.model.Aula;
import it.unisa.uniroom.model.Docente;
import it.unisa.uniroom.model.Prenotazione;
import it.unisa.uniroom.model.TipoAttivita;
import it.unisa.uniroom.persistence.ArchivioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @brief Gestisce la logica applicativa relativa alle prenotazioni e alla disponibilità delle aule.
 *
 * Coordina la validazione dei dati, la verifica dell'esistenza di aule e docenti,
 * il controllo dei conflitti tramite {@link ControlloSovrapposizioni}, l'aggiornamento
 * dell'{@link Archivio} e il salvataggio tramite {@link ArchivioRepository}.
 * Non importa classi JavaFX.
 *
 * @invariant archivio != null && repository != null && controllo != null
 * @invariant Ogni prenotazione dell'archivio si riferisce a un'aula e a un docente esistenti
 *            (RF-DAT-03) e non esistono prenotazioni sovrapposte per aula o docente (RF-DAT-04).
 *
 * @see Validatore
 * @see ControlloSovrapposizioni
 * @see Archivio
 * @see ArchivioRepository
 *
 * @author Giovanni Carillo
 */
public class PrenotazioneService {

    /** @brief Archivio in memoria condiviso con gli altri service. */
    private final Archivio archivio;

    /** @brief Repository usato per salvare l'archivio dopo ogni modifica. */
    private final ArchivioRepository repository;

    /** @brief Componente usato per verificare i conflitti di aula e di docente. */
    private final ControlloSovrapposizioni controllo;

    /**
     * @brief Costruisce il servizio prenotazioni con archivio, repository e controllore dei conflitti.
     *
     * @param archivio contenitore dei dati condiviso dell'applicazione.
     * @param repository interfaccia di persistenza su cui salvare dopo ogni modifica.
     * @param controllo componente incaricato della verifica delle sovrapposizioni.
     * @pre {@code archivio != null && repository != null && controllo != null}.
     * @post È creata un'istanza di {@code PrenotazioneService} pronta per le operazioni.
     */
    public PrenotazioneService(Archivio archivio, ArchivioRepository repository, ControlloSovrapposizioni controllo) {
        this.archivio = archivio;
        this.repository = repository;
        this.controllo = controllo;
    }

    /**
     * @brief Restituisce le aule libere nella data e fascia oraria indicate, con eventuale capienza minima.
     *
     * @param data giorno per cui verificare la disponibilità.
     * @param inizio ora di inizio della fascia richiesta.
     * @param fine ora di fine della fascia richiesta.
     * @param capienzaMinima stringa rappresentante la capienza minima facoltativa (vuota o null se assente).
     * @return elenco delle aule disponibili ordinate per codice crescente.
     * @throws ValidazioneException se gli orari o la capienza minima non rispettano le regole dell'SRS.
     * @pre Nessuna precondizione.
     * @post L'archivio non viene modificato ({@code query}).
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime inizio, LocalTime fine, String capienzaMinima)
            throws ValidazioneException {
        if (data == null) {
            throw new ValidazioneException("data", "Campo obbligatorio");
        }
        Validatore.validaFascia(inizio, fine);
        Integer minCapienza = Validatore.validaCapienzaMinima(capienzaMinima);

        List<Aula> disponibili = new ArrayList<>();
        for (Aula a : archivio.getAule()) {
            boolean capienzaOk = (minCapienza == null) || (a.getCapienza() >= minCapienza);
            if (capienzaOk && controllo.conflittiAula(a.getCodice(), data, inizio, fine).isEmpty()) {
                disponibili.add(a);
            }
        }

        Collections.sort(disponibili);
        return disponibili;
    }

    /**
     * @brief Inserisce una nuova prenotazione singola nell'archivio e salva su repository.
     *
     * @param codiceAula codice identificativo dell'aula da prenotare.
     * @param emailDocente e-mail istituzionale del docente titolare.
     * @param tipo tipo di attività prevista.
     * @param denominazione denominazione dell'attività.
     * @param data giorno della prenotazione.
     * @param inizio ora di inizio della prenotazione.
     * @param fine ora di fine della prenotazione.
     * @param adesso istante corrente utilizzato per verificare che la prenotazione sia futura.
     * @return la {@link Prenotazione} creata e inserita nell'archivio.
     * @throws ValidazioneException se uno o più dati non rispettano i vincoli di validazione.
     * @throws ElementoNonTrovatoException se l'aula o il docente indicati non esistono nell'archivio.
     * @throws SovrapposizioneException se aula o docente risultano già occupati nella fascia oraria.
     * @throws PersistenzaException se il salvataggio su file fallisce (la modifica resta in memoria).
     * @pre L'archivio contiene almeno un'aula e almeno un docente.
     * @post Se non vengono sollevate eccezioni, la prenotazione è aggiunta all'archivio e salvata.
     */
    public Prenotazione inserisciPrenotazione(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime inizio, LocalTime fine, LocalDateTime adesso)
            throws ValidazioneException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        controllaCampiComuni(codiceAula, emailDocente, tipo, denominazione, data, inizio, fine, adesso);

        Aula aula = archivio.trovaAula(Validatore.normalizza(codiceAula));
        Docente docente = archivio.trovaDocente(Validatore.normalizza(emailDocente));
        String denominazioneNorm = Validatore.normalizza(denominazione);

        List<Prenotazione> conflittiAula = controllo.conflittiAula(aula.getCodice(), data, inizio, fine);
        List<Prenotazione> conflittiDocente = controllo.conflittiDocente(docente.getEmail(), data, inizio, fine);
        if (!conflittiAula.isEmpty() || !conflittiDocente.isEmpty()) {
            throw new SovrapposizioneException(conflittiAula, conflittiDocente);
        }

        Prenotazione nuova = new Prenotazione(archivio.generaIdPrenotazione(),
                aula.getCodice(), docente.getEmail(), tipo, denominazioneNorm, data, inizio, fine);

        List<Prenotazione> nuove = new ArrayList<>();
        nuove.add(nuova);
        archivio.aggiungiPrenotazioni(nuove);
        repository.salva(archivio);

        return nuova;
    }

    /**
     * @brief Inserisce atomicamente una serie ricorrente settimanale fino alla data di termine inclusa.
     *
     * Verifica preventivamente tutte le occorrenze (al massimo 53) e tutti i possibili conflitti:
     * in caso di almeno una sovrapposizione non aggiunge alcuna occorrenza all'archivio.
     *
     * @param codiceAula codice identificativo dell'aula da prenotare.
     * @param emailDocente e-mail istituzionale del docente titolare.
     * @param tipo tipo di attività prevista.
     * @param denominazione denominazione dell'attività.
     * @param data data della prima occorrenza della serie.
     * @param inizio ora di inizio di ciascuna occorrenza.
     * @param fine ora di fine di ciascuna occorrenza.
     * @param dataTermine data di termine inclusa della serie settimanale.
     * @param adesso istante corrente utilizzato per i controlli temporali.
     * @return elenco di tutte le occorrenze {@link Prenotazione} create per la serie.
     * @throws ValidazioneException se i dati, la data di termine o il numero di occorrenze non sono validi.
     * @throws ElementoNonTrovatoException se l'aula o il docente indicati non esistono nell'archivio.
     * @throws SovrapposizioneException se una o più occorrenze risultano in conflitto per aula o docente.
     * @throws PersistenzaException se il salvataggio su file fallisce (le occorrenze restano in memoria).
     * @pre L'archivio contiene almeno un'aula e almeno un docente.
     * @post Se non vengono sollevate eccezioni, tutte le occorrenze sono aggiunte e salvate con un'unica operazione.
     */
    public List<Prenotazione> inserisciSerie(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime inizio, LocalTime fine,
            LocalDate dataTermine, LocalDateTime adesso)
            throws ValidazioneException, ElementoNonTrovatoException, SovrapposizioneException, PersistenzaException {
        controllaCampiComuni(codiceAula, emailDocente, tipo, denominazione, data, inizio, fine, adesso);
        Validatore.validaDataTermine(data, dataTermine);

        List<LocalDate> date = calcolaDate(data, dataTermine);
        Validatore.validaNumeroOccorrenze(date.size());

        Aula aula = archivio.trovaAula(Validatore.normalizza(codiceAula));
        Docente docente = archivio.trovaDocente(Validatore.normalizza(emailDocente));

        List<Prenotazione> conflittiAula = new ArrayList<>();
        List<Prenotazione> conflittiDocente = new ArrayList<>();
        for (LocalDate giorno : date) {
            conflittiAula.addAll(controllo.conflittiAula(aula.getCodice(), giorno, inizio, fine));
            conflittiDocente.addAll(controllo.conflittiDocente(docente.getEmail(), giorno, inizio, fine));
        }
        if (!conflittiAula.isEmpty() || !conflittiDocente.isEmpty()) {
            throw new SovrapposizioneException(conflittiAula, conflittiDocente);
        }

        String denominazioneNorm = Validatore.normalizza(denominazione);
        String idSerie = archivio.generaIdSerie();
        List<Prenotazione> occorrenze = new ArrayList<>();

        for (LocalDate giorno : date) {
            Prenotazione p = new Prenotazione(archivio.generaIdPrenotazione(),
                    aula.getCodice(), docente.getEmail(), tipo, denominazioneNorm,
                    giorno, inizio, fine, idSerie, dataTermine);
            occorrenze.add(p);
        }

        archivio.aggiungiPrenotazioni(occorrenze);
        repository.salva(archivio);
        return occorrenze;
    }

    /**
     * @brief Restituisce l'elenco delle prenotazioni ordinate per data, ora di inizio e codice aula.
     *
     * I criteri compilati vengono combinati in AND; un parametro {@code null} indica nessun filtro.
     *
     * @param codiceAula codice dell'aula su cui filtrare, oppure {@code null} per tutte le aule.
     * @param emailDocente e-mail del docente su cui filtrare, oppure {@code null} per tutti i docenti.
     * @return lista ordinata delle prenotazioni corrispondenti ai filtri.
     * @pre Nessuna precondizione.
     * @post L'archivio non viene modificato ({@code query}).
     */
    public List<Prenotazione> elencaPrenotazioni(String codiceAula, String emailDocente) {
        codiceAula = Validatore.normalizza(codiceAula);
        emailDocente = Validatore.normalizza(emailDocente);

        boolean senzaAula = (codiceAula == null || codiceAula.isEmpty());
        boolean senzaDocente = (emailDocente == null || emailDocente.isEmpty());

        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : archivio.getPrenotazioni()) {
            boolean okAula = senzaAula || p.getCodiceAula().equalsIgnoreCase(codiceAula);
            boolean okDocente = senzaDocente || p.getEmailDocente().equalsIgnoreCase(emailDocente);

            if (okAula && okDocente) {
                risultati.add(p);
            }
        }

        Collections.sort(risultati);
        return risultati;
    }

    /**
     * @brief Cancella una singola prenotazione dall'archivio (lasciando intatte eventuali altre occorrenze della serie).
     *
     * @param id identificativo univoco della prenotazione da eliminare.
     * @throws ElementoNonTrovatoException se non esiste alcuna prenotazione con l'identificativo indicato.
     * @throws PersistenzaException se il salvataggio su file fallisce (la rimozione resta in memoria).
     * @pre Esiste almeno una prenotazione nell'archivio.
     * @post Se l'operazione riesce, la prenotazione è rimossa dall'archivio e il file è aggiornato.
     */
    public void cancellaPrenotazione(String id)
            throws ElementoNonTrovatoException, PersistenzaException {
        id = Validatore.normalizza(id);
        if (id == null || id.isEmpty() || archivio.trovaPrenotazione(id) == null) {
            throw new ElementoNonTrovatoException(id);
        }

        archivio.rimuoviPrenotazione(id);
        repository.salva(archivio);
    }

    /**
     * @brief Restituisce senza rimuoverle le occorrenze della serie che iniziano dopo l'istante indicato.
     *
     * @param id identificativo di una prenotazione appartenente alla serie.
     * @param adesso istante di riferimento per individuare le occorrenze future.
     * @return lista delle occorrenze future della serie, ordinate per data.
     * @throws ElementoNonTrovatoException se la prenotazione indicata non esiste nell'archivio.
     * @pre {@code adesso != null}.
     * @post L'archivio non viene modificato ({@code query}).
     */
    public List<Prenotazione> occorrenzeFuture(String id, LocalDateTime adesso)
            throws ElementoNonTrovatoException {
        id = Validatore.normalizza(id);
        Prenotazione p = archivio.trovaPrenotazione(id);
        if (p == null) {
            throw new ElementoNonTrovatoException(id);
        }

        List<Prenotazione> future = new ArrayList<>();
        if (!p.faParteDiSerie()) {
            return future;
        }

        for (Prenotazione occ : archivio.getPrenotazioniSerie(p.getIdSerie())) {
            if (occ.isFutura(adesso)) {
                future.add(occ);
            }
        }

        Collections.sort(future);
        return future;
    }

    /**
     * @brief Cancella tutte le occorrenze di una serie che iniziano dopo l'istante indicato.
     *
     * @param id identificativo di una prenotazione appartenente alla serie.
     * @param adesso istante di riferimento usato per selezionare le occorrenze future da rimuovere.
     * @return numero effettivo di occorrenze future rimosse.
     * @throws ElementoNonTrovatoException se la prenotazione indicata non esiste nell'archivio.
     * @throws PersistenzaException se il salvataggio su file fallisce (le modifiche restano in memoria).
     * @pre {@code adesso != null}.
     * @post Le occorrenze passate restano nell'archivio; quelle future sono rimosse e il file è salvato una sola volta.
     */
    public int cancellaOccorrenzeFuture(String id, LocalDateTime adesso)
            throws ElementoNonTrovatoException, PersistenzaException {
        List<Prenotazione> future = occorrenzeFuture(id, adesso);
        if (future.isEmpty()) {
            return 0;
        }

        for (Prenotazione occ : future) {
            archivio.rimuoviPrenotazione(occ.getId());
        }

        repository.salva(archivio);
        return future.size();
    }

    /**
     * @brief Controlla i campi obbligatori comuni a prenotazione singola e serie ricorrente,
     *        inclusa l'esistenza dell'aula e del docente nell'archivio.
     *   
     * Questo metodo privato di supporto evita di duplicare gli stessi controlli sia in
     * {@link #inserisciPrenotazione} sia in {@link #inserisciSerie}, mantenendo bassa la
     * complessità e contenendo ogni metodo ben al di sotto del limite di 50 righe (NFR-MAN-05).
     *
     * @param codiceAula codice dell'aula da verificare.
     * @param emailDocente e-mail del docente da verificare.
     * @param tipo tipo di attività.
     * @param denominazione denominazione dell'attività.
     * @param data data iniziale della prenotazione.
     * @param inizio ora di inizio.
     * @param fine ora di fine.
     * @param adesso istante corrente di riferimento.
     * @throws ValidazioneException se un campo obbligatorio manca o non rispetta le regole temporali.
     * @throws ElementoNonTrovatoException se l'aula o il docente non esistono nell'archivio.
     * @pre Nessuna precondizione sui parametri (sono validati dal metodo).
     * @post L'archivio non viene modificato.
     */
     
    private void controllaCampiComuni(String codiceAula, String emailDocente,
            TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime inizio, LocalTime fine, LocalDateTime adesso)
            throws ValidazioneException, ElementoNonTrovatoException {
        codiceAula = Validatore.normalizza(codiceAula);
        if (codiceAula == null || codiceAula.isEmpty()) {
            throw new ValidazioneException("aula", "Campo obbligatorio");
        }

        emailDocente = Validatore.normalizza(emailDocente);
        if (emailDocente == null || emailDocente.isEmpty()) {
            throw new ValidazioneException("docente", "Campo obbligatorio");
        }

        if (adesso == null) {
            throw new ValidazioneException("data", "Istante corrente mancante");
        }

        Validatore.validaPrenotazione(tipo, denominazione, data, inizio, fine, adesso);

        if (archivio.trovaAula(codiceAula) == null) {
            throw new ElementoNonTrovatoException(codiceAula);
        }
        if (archivio.trovaDocente(emailDocente) == null) {
            throw new ElementoNonTrovatoException(emailDocente);
        }
    }

    /**
     * @brief Calcola la sequenza settimanale delle date dalla data iniziale fino alla data di termine inclusa.
     *
     * @param dataInizio data della prima occorrenza.
     * @param dataTermine data limite inclusa della serie.
     * @return elenco delle date calcolate a passo di 7 giorni.
     * @pre {@code dataInizio != null && dataTermine != null && !dataTermine.isBefore(dataInizio)}.
     * @post L'archivio non viene modificato.
     */
    private List<LocalDate> calcolaDate(LocalDate dataInizio, LocalDate dataTermine) {
        List<LocalDate> date = new ArrayList<>();
        LocalDate corrente = dataInizio;
        while (!corrente.isAfter(dataTermine)) {
            date.add(corrente);
            corrente = corrente.plusDays(7);
        }
        return date;
    }

}
