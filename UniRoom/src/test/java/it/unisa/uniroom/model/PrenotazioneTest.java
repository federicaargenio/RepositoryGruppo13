        package it.unisa.uniroom.model;

        import java.time.LocalDate;
        import java.time.LocalDateTime;
        import java.time.LocalTime;
        import org.junit.jupiter.api.Test;
        import static org.junit.jupiter.api.Assertions.*;

        /**
         * Test unitari per la classe {@link Prenotazione}.
         */
        public class PrenotazioneTest {

        @Test
        void testCostruttorePrenotazioneSingolaEGetter() {
                LocalDate data = LocalDate.of(2026, 12, 15);
                LocalTime inizio = LocalTime.of(9, 0);
                LocalTime fine = LocalTime.of(11, 0);

                Prenotazione p = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Ingegneria del Software", data, inizio, fine);

                assertEquals("P1", p.getId());
                assertEquals("F3", p.getCodiceAula());
                assertEquals("m.rossi@unisa.it", p.getEmailDocente());
                assertEquals(TipoAttivita.LEZIONE, p.getTipoAttivita());
                assertEquals("Ingegneria del Software", p.getDenominazione());
                assertEquals(data, p.getData());
                assertEquals(inizio, p.getOraInizio());
                assertEquals(fine, p.getOraFine());
                assertNull(p.getIdSerie());
                assertNull(p.getDataTermine());
                assertFalse(p.faParteDiSerie());
        }

        @Test
        void testCostruttorePrenotazioneSerieEGetter() {
                LocalDate data = LocalDate.of(2026, 12, 15);
                LocalDate termine = LocalDate.of(2027, 1, 12);
                LocalTime inizio = LocalTime.of(14, 30);
                LocalTime fine = LocalTime.of(16, 30);

                Prenotazione p = new Prenotazione("P2", "A1", "l.bianchi@unisa.it",
                        TipoAttivita.SEMINARIO, "Sicurezza Cloud", data, inizio, fine, "S1", termine);

                assertEquals("P2", p.getId());
                assertEquals("S1", p.getIdSerie());
                assertEquals(termine, p.getDataTermine());
                assertTrue(p.faParteDiSerie());
        }

        @Test
        void testGetInizioEIsFutura() {
                Prenotazione p = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                        TipoAttivita.ESAME, "Programmazione",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

                assertEquals(LocalDateTime.of(2026, 12, 15, 9, 0), p.getInizio());

                // Istante precedente all'inizio -> futura (AS-06)
                assertTrue(p.isFutura(LocalDateTime.of(2026, 12, 15, 8, 59)));

                // Istante esattamente uguale all'inizio -> non futura (AS-06)
                assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 15, 9, 0)));

                // Istante successivo all'inizio -> passata
                assertFalse(p.isFutura(LocalDateTime.of(2026, 12, 15, 10, 0)));

                // Caso difensivo con parametro null
                assertFalse(p.isFutura(null));
        }

        @Test
        void testCompareToOrdinaPerDataOraECodiceAula() {
                // TC-PRE-10: ordinamento per data, ora di inizio e codice aula crescente
                Prenotazione giorno1Ora9AulaA = new Prenotazione("P1", "A1", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso 1",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
                Prenotazione giorno1Ora9AulaF = new Prenotazione("P2", "f3", "l.bianchi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso 2",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
                Prenotazione giorno1Ora11 = new Prenotazione("P3", "A1", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso 3",
                        LocalDate.of(2026, 12, 15), LocalTime.of(11, 0), LocalTime.of(13, 0));
                Prenotazione giorno2Ora9 = new Prenotazione("P4", "A1", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso 4",
                        LocalDate.of(2026, 12, 16), LocalTime.of(9, 0), LocalTime.of(11, 0));

                assertTrue(giorno1Ora9AulaA.compareTo(giorno2Ora9) < 0);
                assertTrue(giorno2Ora9.compareTo(giorno1Ora9AulaA) > 0);
                assertTrue(giorno1Ora9AulaA.compareTo(giorno1Ora11) < 0);
                assertTrue(giorno1Ora9AulaA.compareTo(giorno1Ora9AulaF) < 0);
                assertEquals(0, giorno1Ora9AulaA.compareTo(giorno1Ora9AulaA));
        }

        @Test
        void testEqualsEHashCode() {
                Prenotazione p1 = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso A",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
                Prenotazione p1StessoId = new Prenotazione("P1", "A1", "l.bianchi@unisa.it",
                        TipoAttivita.ESAME, "Corso B",
                        LocalDate.of(2026, 12, 20), LocalTime.of(14, 0), LocalTime.of(16, 0));
                Prenotazione p2 = new Prenotazione("P2", "F3", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Corso A",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));

                assertEquals(p1, p1);
                assertEquals(p1, p1StessoId);
                assertEquals(p1.hashCode(), p1StessoId.hashCode());
                assertNotEquals(p1, p2);
                assertFalse(p1.equals(null));
                assertFalse(p1.equals("non una prenotazione"));

                // Caso difensivo con id null
                Prenotazione idNull1 = new Prenotazione(null, "F3", "m.rossi@unisa.it",
                        TipoAttivita.ALTRO, "Test",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(10, 0));
                Prenotazione idNull2 = new Prenotazione(null, "A1", "m.rossi@unisa.it",
                        TipoAttivita.ALTRO, "Test",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(10, 0));
                assertEquals(idNull1, idNull2);
                assertNotEquals(idNull1, p1);
                assertEquals(0, idNull1.hashCode());
        }

        @Test
        void testToStringSingolaESerie() {
                Prenotazione singola = new Prenotazione("P1", "F3", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Ingegneria del Software",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0));
                String testoSingola = singola.toString();

                assertTrue(testoSingola.contains("15/12/2026"));
                assertTrue(testoSingola.contains("09:00-11:00"));
                assertTrue(testoSingola.contains("F3"));
                assertFalse(testoSingola.contains("Termine serie"));

                Prenotazione serie = new Prenotazione("P2", "F3", "m.rossi@unisa.it",
                        TipoAttivita.LEZIONE, "Ingegneria del Software",
                        LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0),
                        "S1", LocalDate.of(2026, 12, 29));
                String testoSerie = serie.toString();

                assertTrue(testoSerie.contains("Termine serie: 29/12/2026"));
        }

        }
