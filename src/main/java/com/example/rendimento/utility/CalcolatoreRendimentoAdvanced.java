package com.example.rendimento.utility;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.rendimento.constants.RendimentoConstants;
import com.example.rendimento.dto.RendimentiPerProfiloDTO;
import com.example.rendimento.dto.RisultatoRendimentoAdvancedDTO;
import com.example.rendimento.dto.ValoriFinaliPerProfiloDTO;
import com.example.rendimento.model.ProfiloCalcolo;
import com.example.rendimento.model.Titolo;

/**
 * Classe utility per il calcolo avanzato dei rendimenti di un titolo.
 * Questa classe centralizza la logica di calcolo dei rendimenti avanzati,
 * precedentemente contenuta nel metodo calcolaRendimentoAdvanced di
 * SimulazioneServiceImpl.
 */
public class CalcolatoreRendimentoAdvanced {

        private static final Logger log = LoggerFactory.getLogger(CalcolatoreRendimentoAdvanced.class);

        /**
         * Calcola i rendimenti avanzati per un titolo, considerando diversi profili di
         * calcolo.
         * 
         * @param titolo                    il titolo per cui calcolare i rendimenti
         * @param prezzoAcquistoPercentuale il prezzo di acquisto in percentuale
         * @param nominale                  l'importo nominale dell'investimento
         * @param dataAcquisto              la data di acquisto
         * @param profili                   la lista dei profili di calcolo da
         *                                  utilizzare
         * @return un oggetto RisultatoRendimentoAdvancedDTO contenente tutti i
         *         risultati del calcolo
         */
        public static RisultatoRendimentoAdvancedDTO calcolaRendimentoAdvanced(
                        Titolo titolo,
                        BigDecimal prezzoAcquistoPercentuale,
                        BigDecimal nominale,
                        LocalDate dataAcquisto,
                        List<ProfiloCalcolo> profili) {


                RisultatoRendimentoAdvancedDTO dto = new RisultatoRendimentoAdvancedDTO();
                log.info("DEBUG: Titolo con ISIN:" + titolo.getCodiceIsin() + " " + titolo.getTipoTitolo());
                if ("IT0005640666".equals(titolo.getCodiceIsin())) {
                        log.info("DEBUG: Titolo con ISIN:" + titolo.getCodiceIsin() + " " + titolo.getTipoTitolo());
                }
                // ===============================
                // 1. TEMPO
                // ===============================
                LocalDate dataScadenza = titolo.getDataScadenza();
                long giorniAllaScadenza = ChronoUnit.DAYS.between(dataAcquisto, dataScadenza);

                if (giorniAllaScadenza <= 0) {
                        throw new IllegalArgumentException(
                                        "La data di scadenza deve essere successiva alla data di acquisto");
                }

                BigDecimal giorni = BigDecimal.valueOf(giorniAllaScadenza);
                BigDecimal fattoreTempo = giorni.divide(new BigDecimal("360"), 10, RoundingMode.HALF_UP);
                BigDecimal fattoreAnnualizzazione = RendimentoConstants.TIME_DAYS_IN_YEAR
                                .divide(giorni, 10, RoundingMode.HALF_UP);

                // Imposta i fattori tempo
                dto.setFattoreTempo(fattoreTempo);
                dto.setFattoreAnnualizzazione(fattoreAnnualizzazione);

                // Calcolo anni durata
                BigDecimal anniDurata = giorni.divide(RendimentoConstants.TIME_DAYS_IN_YEAR, 4, RoundingMode.HALF_UP);
                dto.setAnniDurata(anniDurata);

                // Imposta il valore di rimborso fisso a 100
                dto.setValoreRimborso(BigDecimal.valueOf(100));

                // ===============================
                // 2. CAPITALE INVESTITO
                // ===============================
                BigDecimal capitaleInvestito = nominale
                                .multiply(prezzoAcquistoPercentuale)
                                .divide(RendimentoConstants.PERCENT_100, 8, RoundingMode.HALF_UP);

                dto.setNominale(nominale);
                dto.setPrezzoAcquistoPercentuale(prezzoAcquistoPercentuale);
                dto.setCapitaleInvestito(capitaleInvestito);

                // Imposta il prezzo di riferimento per il bollo (uguale al prezzo di acquisto
                // percentuale)
                dto.setPrezzoRiferimentoBollo(prezzoAcquistoPercentuale);

                // ===============================
                // 3. PLUSVALENZA NETTA
                // ===============================
                // BigDecimal plusvalenzaNetta = nominale
                // .subtract(capitaleInvestito)
                // .multiply(RendimentoConstants.TAX_FACTOR)
                // .setScale(8, RoundingMode.HALF_UP);
                // dto.setPlusvalenzaNetta(plusvalenzaNetta);
                BigDecimal plusvalenzaLorda = nominale.subtract(capitaleInvestito);

                BigDecimal plusvalenzaNetta;
                if (plusvalenzaLorda.signum() > 0) {
                        plusvalenzaNetta = plusvalenzaLorda
                                        .multiply(RendimentoConstants.TAX_FACTOR);
                } else {
                        plusvalenzaNetta = plusvalenzaLorda; // minusvalenza NON tassata
                }

                plusvalenzaNetta = plusvalenzaNetta.setScale(8, RoundingMode.HALF_UP);
                dto.setPlusvalenzaNetta(plusvalenzaNetta);

                // Salviamo la plusvalenza lorda per il calcolo del rendimento con plusvalenza
                // esente
                BigDecimal plusvalenzaEsente = plusvalenzaLorda.setScale(8, RoundingMode.HALF_UP);

                // ===============================
                // 4. INTERESSI NETTI (CEDOLE)
                // ===============================
                BigDecimal tassoCedolare = titolo.getTassoNominale()
                                .divide(RendimentoConstants.PERCENT_100, 10, RoundingMode.HALF_UP);

                // Imposta la cedola annua
                BigDecimal cedolaAnnua = titolo.getTassoNominale();
                dto.setCedolaAnnua(cedolaAnnua);

                BigDecimal cedoleNetteAnnue = nominale
                                .multiply(tassoCedolare)
                                .multiply(RendimentoConstants.TAX_FACTOR)
                                .setScale(8, RoundingMode.HALF_UP);
                dto.setCedoleNetteAnnue(cedoleNetteAnnue);

                BigDecimal interessiNetti = cedoleNetteAnnue.multiply(fattoreTempo)
                                .setScale(8, RoundingMode.HALF_UP);
                dto.setInteressiNetti(interessiNetti);

                // ===============================
                // 6. CALCOLO DEI RENDIMENTI PER OGNI PROFILO
                // ===============================
                // Crea un'istanza del calcolatore di rendimenti per profilo
                CalcolatoreRendimentiPerProfilo calcolatorePerProfilo = new CalcolatoreRendimentiPerProfilo();

                // Per ogni profilo, calcola i rendimenti e i valori finali
                for (ProfiloCalcolo profilo : profili) {
                        // Calcola i rendimenti e i valori finali per il profilo corrente
                        calcolatorePerProfilo.calcolaRendimentiEValoriFinali(
                                titolo,
                                profilo,
                                nominale,
                                capitaleInvestito,
                                plusvalenzaLorda,
                                interessiNetti,
                                giorni,
                                fattoreAnnualizzazione,
                                dataAcquisto);
                }

                // Ottieni le liste complete di rendimenti e valori finali
                List<RendimentiPerProfiloDTO> rendimentiPerProfili = calcolatorePerProfilo.getRendimentiPerProfili();
                List<ValoriFinaliPerProfiloDTO> valoriFinaliPerProfili = calcolatorePerProfilo.getValoriFinaliPerProfili();

                // Aggiungi i rendimenti e i valori finali alle liste nel DTO risultato
                for (int i = 0; i < rendimentiPerProfili.size(); i++) {
                        dto.addRendimentiPerProfilo(rendimentiPerProfili.get(i));
                        dto.addValoriFinaliPerProfilo(valoriFinaliPerProfili.get(i));
                }



                // ===============================
                // 8. CAMPI DI COMPATIBILITÀ / RIEPILOGO
                // ===============================
                dto.setGuadagnoTotale(BigDecimal.ZERO); // Placeholder, da calcolare se necessario
                dto.setPlusvalenzaNetta(plusvalenzaNetta);

                return dto;
        }
}