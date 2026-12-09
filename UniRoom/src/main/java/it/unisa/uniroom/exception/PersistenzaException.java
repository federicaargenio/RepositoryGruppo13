package it.unisa.uniroom.exception;

import java.io.File;

/**
 * @brief Segnala un errore durante il salvataggio o il caricamento dell'archivio su file system.
 * Utilizza la libreria File per salvare il percorso del file che riporta errore.
 * Conserva il percorso del file coinvolto e la causa originale dell'errore (ad esempio {@code IOException}).
 */
public class PersistenzaException extends UniRoomException {

    
    
    private final File percorsoFile;

    /**
     * @brief Costruisce l'eccezione indicando il file coinvolto e la causa originale.
     *
     * @param percorsoFile file dell'archivio interessato dall'operazione fallita.
     * @param causa eccezione originale verificatasi durante l'operazione di I/O o validazione.
     * @pre Nessuna precondizione.
     * @post Viene creata un'istanza di {@code PersistenzaException} con percorso e causa memorizzati.
     */
    public PersistenzaException(File percorsoFile, Throwable causa) {
        super(percorsoFile != null ? percorsoFile.getPath() : null, causa);
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Restituisce il percorso del file dell'archivio su cui si è verificato l'errore.
     *
     * @return oggetto {@link File} relativo al file dell'archivio.
     * @pre Nessuna precondizione.
     * @post Lo stato non cambia ({@code query}).
     */
    public File getPercorsoFile() {
        return this.percorsoFile;
    }

}
