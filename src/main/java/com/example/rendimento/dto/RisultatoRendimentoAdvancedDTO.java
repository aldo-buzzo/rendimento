package com.example.rendimento.dto;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO che contiene i risultati del calcolo del rendimento di un titolo.
 * Questa classe unifica i campi precedentemente divisi tra RisultatoSimulazioneDTO e RisultatoRendimentoAdvancedDTO.
 */
public class RisultatoRendimentoAdvancedDTO {
    
    // Campi originariamente in RisultatoSimulazioneDTO
    private BigDecimal plusvalenzaNetta;
    private BigDecimal interessiNetti;
    private BigDecimal commissioni;
    private BigDecimal guadagnoTotale;

    private BigDecimal impostaBollo;

    private BigDecimal tasso;
    private BigDecimal importoScadenza;
    private BigDecimal rendimentoNettoBollo; // Rendimento netto bollo non annualizzato

    private BigDecimal nominale;
    private BigDecimal prezzoAcquistoPercentuale;
    private BigDecimal cedolaAnnua;
    private BigDecimal anniDurata;
    private BigDecimal commissionRate;
    private BigDecimal prezzoRiferimentoBollo;
    private BigDecimal valoreRimborso;
    private BigDecimal fattoreTempo;
    private BigDecimal fattoreAnnualizzazione;

    private BigDecimal capitaleInvestito;
    private BigDecimal capitaleConCommissioni;
    private BigDecimal cedoleNetteAnnue;


    private BigDecimal bolloTotaleAnnuale;
    private BigDecimal bolloTotaleMensile;

    private BigDecimal rendimentoNetto;
    private BigDecimal rendimentoMenoCommissioni;
    private BigDecimal rendimentoMenoCommissioniEBollo;
    private BigDecimal rendimentoFinalePlusvalenzaEsente;
    
 
    // Liste di rendimenti e valori finali per profilo
    private List<RendimentiPerProfiloDTO> rendimentiPerProfili = new ArrayList<>();
    private List<ValoriFinaliPerProfiloDTO> valoriFinaliPerProfili = new ArrayList<>();

    /**
     * Costruttore predefinito.
     */
    public RisultatoRendimentoAdvancedDTO() {
    }
    
    /**
     * Costruttore con tutti i parametri originariamente in RisultatoSimulazioneDTO.
     */
    public RisultatoRendimentoAdvancedDTO(BigDecimal plusvalenzaNetta, BigDecimal interessiNetti, BigDecimal commissioni,
                                  BigDecimal guadagnoTotale,BigDecimal impostaBollo,
                                 BigDecimal tasso, BigDecimal tassoNettoCommissioni,
                                  BigDecimal tassoNettoBollo, BigDecimal importoScadenza, BigDecimal rendimentoNettoBollo) {
        this.plusvalenzaNetta = plusvalenzaNetta;
        this.interessiNetti = interessiNetti;
        this.commissioni = commissioni;
        this.guadagnoTotale = guadagnoTotale;
        this.impostaBollo = impostaBollo;
        this.tasso = tasso;

        this.importoScadenza = importoScadenza;
        this.rendimentoNettoBollo = rendimentoNettoBollo;
    }

    /**
     * Costruttore che accetta un RisultatoSimulazioneDTO.
     * Questo costruttore è mantenuto per retrocompatibilità durante la transizione.
     */
    public RisultatoRendimentoAdvancedDTO(RisultatoSimulazioneDTO legacy) {
        // Copia i campi dal DTO legacy
        this.plusvalenzaNetta = legacy.getPlusvalenzaNetta();
        this.interessiNetti = legacy.getInteressiNetti();
        this.commissioni = legacy.getCommissioni();
        this.guadagnoTotale = legacy.getGuadagnoTotale();
        this.impostaBollo = legacy.getImpostaBollo();
        this.tasso = legacy.getTasso();
        this.importoScadenza = legacy.getImportoScadenza();
        this.rendimentoNettoBollo = legacy.getRendimentoNettoBollo();
        
        // Mappatura dei campi tra RisultatoSimulazioneDTO e RisultatoRendimentoAdvancedDTO
        this.rendimentoNetto = legacy.getTasso();
        this.rendimentoMenoCommissioni = legacy.getTassoNettoCommissioni();
        this.rendimentoMenoCommissioniEBollo = legacy.getTassoNettoBollo();
        

    }

    // Getter / Setter dei campi nuovi (advanced)
    public BigDecimal getNominale() { return nominale; }
    public void setNominale(BigDecimal nominale) { this.nominale = nominale; }

    public BigDecimal getPrezzoAcquistoPercentuale() { return prezzoAcquistoPercentuale; }
    public void setPrezzoAcquistoPercentuale(BigDecimal prezzoAcquistoPercentuale) { this.prezzoAcquistoPercentuale = prezzoAcquistoPercentuale; }

    public BigDecimal getCedolaAnnua() { return cedolaAnnua; }
    public void setCedolaAnnua(BigDecimal cedolaAnnua) { this.cedolaAnnua = cedolaAnnua; }

    public BigDecimal getAnniDurata() { return anniDurata; }
    public void setAnniDurata(BigDecimal anniDurata) { this.anniDurata = anniDurata; }

    public BigDecimal getCommissionRate() { return commissionRate; }
    public void setCommissionRate(BigDecimal commissionRate) { this.commissionRate = commissionRate; }

    public BigDecimal getPrezzoRiferimentoBollo() { return prezzoRiferimentoBollo; }
    public void setPrezzoRiferimentoBollo(BigDecimal prezzoRiferimentoBollo) { this.prezzoRiferimentoBollo = prezzoRiferimentoBollo; }

    public BigDecimal getCapitaleInvestito() { return capitaleInvestito; }
    public void setCapitaleInvestito(BigDecimal capitaleInvestito) { this.capitaleInvestito = capitaleInvestito; }

    public BigDecimal getCapitaleConCommissioni() { return capitaleConCommissioni; }
    public void setCapitaleConCommissioni(BigDecimal capitaleConCommissioni) { this.capitaleConCommissioni = capitaleConCommissioni; }

    public BigDecimal getCedoleNetteAnnue() { return cedoleNetteAnnue; }
    public void setCedoleNetteAnnue(BigDecimal cedoleNetteAnnue) { this.cedoleNetteAnnue = cedoleNetteAnnue; }


    public BigDecimal getBolloTotaleAnnuale() { return bolloTotaleAnnuale; }
    public void setBolloTotaleAnnuale(BigDecimal bolloTotaleAnnuale) { this.bolloTotaleAnnuale = bolloTotaleAnnuale; }

    public BigDecimal getBolloTotaleMensile() { return bolloTotaleMensile; }
    public void setBolloTotaleMensile(BigDecimal bolloTotaleMensile) { this.bolloTotaleMensile = bolloTotaleMensile; }

    public BigDecimal getRendimentoNetto() { return rendimentoNetto; }
    public void setRendimentoNetto(BigDecimal rendimentoSenzaCosti) { this.rendimentoNetto = rendimentoSenzaCosti; }

    public BigDecimal getRendimentoMenoCommissioni() { return rendimentoMenoCommissioni; }
    public void setRendimentoMenoCommissioni(BigDecimal rendimentoConCommissioni) { this.rendimentoMenoCommissioni = rendimentoConCommissioni; }

    public BigDecimal getRendimentoMenoCommissioniEBollo() { return rendimentoMenoCommissioniEBollo; }
    public void setRendimentoMenoCommissioniEBollo(BigDecimal rendimentoConCommissioniEBolloAnnuale) { this.rendimentoMenoCommissioniEBollo = rendimentoConCommissioniEBolloAnnuale; }
       
    public BigDecimal getRendimentoFinalePlusvalenzaEsente() { return rendimentoFinalePlusvalenzaEsente; }
    public void setRendimentoFinalePlusvalenzaEsente(BigDecimal rendimentoPlusvalenzaEsente) { this.rendimentoFinalePlusvalenzaEsente = rendimentoPlusvalenzaEsente; }
    
    // I getter e setter per i campi valoreBolloAnnualePlusvalenzaNonEsente, valoreBolloAnnualePlusvalenzaEsente,
    // valoreBolloMensilePlusvalenzaNonEsente e valoreBolloMensilePlusvalenzaEsente sono stati rimossi
    // poiché i campi non sono più presenti nella classe.
    
    public List<RendimentiPerProfiloDTO> getRendimentiPerProfili() { return rendimentiPerProfili; }
    public void setRendimentiPerProfili(List<RendimentiPerProfiloDTO> rendimentiPerProfili) { this.rendimentiPerProfili = rendimentiPerProfili; }
    
    public List<ValoriFinaliPerProfiloDTO> getValoriFinaliPerProfili() { return valoriFinaliPerProfili; }
    public void setValoriFinaliPerProfili(List<ValoriFinaliPerProfiloDTO> valoriFinaliPerProfili) { this.valoriFinaliPerProfili = valoriFinaliPerProfili; }
    
    public void addRendimentiPerProfilo(RendimentiPerProfiloDTO rendimentiPerProfilo) {
        this.rendimentiPerProfili.add(rendimentiPerProfilo);
    }
    
    public void addValoriFinaliPerProfilo(ValoriFinaliPerProfiloDTO valoriFinaliPerProfilo) {
        this.valoriFinaliPerProfili.add(valoriFinaliPerProfilo);
    }

    public BigDecimal getValoreRimborso() { return valoreRimborso != null ? valoreRimborso : BigDecimal.valueOf(100); }
    public void setValoreRimborso(BigDecimal valoreRimborso) { this.valoreRimborso = valoreRimborso; }
    
    public BigDecimal getFattoreTempo() { return fattoreTempo; }
    public void setFattoreTempo(BigDecimal fattoreTempo) { this.fattoreTempo = fattoreTempo; }
    
    public BigDecimal getFattoreAnnualizzazione() { return fattoreAnnualizzazione; }
    public void setFattoreAnnualizzazione(BigDecimal fattoreAnnualizzazione) { this.fattoreAnnualizzazione = fattoreAnnualizzazione; }
    
    // Getter e Setter per i campi originariamente in RisultatoSimulazioneDTO
    
    public BigDecimal getPlusvalenzaNetta() {
        return plusvalenzaNetta;
    }
    
    public void setPlusvalenzaNetta(BigDecimal plusvalenzaNetta) {
        this.plusvalenzaNetta = plusvalenzaNetta;
    }
    
    public BigDecimal getInteressiNetti() {
        return interessiNetti;
    }
    
    public void setInteressiNetti(BigDecimal interessiNetti) {
        this.interessiNetti = interessiNetti;
    }
    
    public BigDecimal getCommissioni() {
        return commissioni;
    }
    
    public void setCommissioni(BigDecimal commissioni) {
        this.commissioni = commissioni;
    }
    
    public BigDecimal getGuadagnoTotale() {
        return guadagnoTotale;
    }
    
    public void setGuadagnoTotale(BigDecimal guadagnoTotale) {
        this.guadagnoTotale = guadagnoTotale;
    }

    
    public BigDecimal getImpostaBollo() {
        return impostaBollo;
    }
    
    public void setImpostaBollo(BigDecimal impostaBollo) {
        this.impostaBollo = impostaBollo;
    }
    

    public BigDecimal getTasso() {
        return tasso;
    }
    
    public void setTasso(BigDecimal tasso) {
        this.tasso = tasso;
    }
    

    
    public BigDecimal getImportoScadenza() {
        return importoScadenza;
    }
    
    public void setImportoScadenza(BigDecimal importoScadenza) {
        this.importoScadenza = importoScadenza;
    }
    
    public BigDecimal getRendimentoNettoBollo() {
        return rendimentoNettoBollo;
    }
    
    public void setRendimentoNettoBollo(BigDecimal rendimentoNettoBollo) {
        this.rendimentoNettoBollo = rendimentoNettoBollo;
    }
    
    @Override
    public String toString() {
        return "RisultatoRendimentoAdvancedDTO{" +
                "plusvalenzaNetta=" + plusvalenzaNetta +
                ", interessiNetti=" + interessiNetti +
                ", commissioni=" + commissioni +
                ", guadagnoTotale=" + guadagnoTotale +
                ", impostaBollo=" + impostaBollo +                
                ", tasso=" + tasso +
                ", importoScadenza=" + importoScadenza +
                ", rendimentoNettoBollo=" + rendimentoNettoBollo +
                ", nominale=" + nominale +
                ", prezzoAcquistoPercentuale=" + prezzoAcquistoPercentuale +
                ", cedolaAnnua=" + cedolaAnnua +
                ", anniDurata=" + anniDurata +
                ", commissionRate=" + commissionRate +
                ", prezzoRiferimentoBollo=" + prezzoRiferimentoBollo +
                ", valoreRimborso=" + valoreRimborso +
                ", fattoreTempo=" + fattoreTempo +
                ", fattoreAnnualizzazione=" + fattoreAnnualizzazione +
                ", capitaleInvestito=" + capitaleInvestito +
                ", capitaleConCommissioni=" + capitaleConCommissioni +
                ", cedoleNetteAnnue=" + cedoleNetteAnnue +
                ", bolloTotaleAnnuale=" + bolloTotaleAnnuale +
                ", bolloTotaleMensile=" + bolloTotaleMensile +
                ", rendimentoSenzaCosti=" + rendimentoNetto +
                ", rendimentoConCommissioni=" + rendimentoMenoCommissioni +
                ", rendimentoConCommissioniEBolloAnnuale=" + rendimentoMenoCommissioniEBollo +
                ", rendimentoPlusvalenzaEsente=" + rendimentoFinalePlusvalenzaEsente +
                ", rendimentiPerProfili=" + rendimentiPerProfili +
                ", valoriFinaliPerProfili=" + valoriFinaliPerProfili +
                '}';
    }
}
