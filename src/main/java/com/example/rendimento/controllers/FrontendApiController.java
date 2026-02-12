package com.example.rendimento.controllers;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.rendimento.dto.AppMetadataDTO;
import com.example.rendimento.dto.SimulazioneDTO;
import com.example.rendimento.dto.UtenteResponseDTO;
import com.example.rendimento.enums.PeriodicitaBollo;
import com.example.rendimento.enums.PeriodicitaCedole;
import com.example.rendimento.enums.TipoTitolo;
import com.example.rendimento.service.AppMetadataService;
import com.example.rendimento.service.SimulazioneService;
import com.example.rendimento.service.UtenteService;

/**
 * Controller REST che fornisce API per il frontend dell'applicazione.
 */
@RestController
@RequestMapping("/api/frontend")
public class FrontendApiController {
    
    private static final Logger log = LoggerFactory.getLogger(FrontendApiController.class);

    @Autowired
    private AppMetadataService appMetadataService;
    

    
    @Autowired
    private SimulazioneService simulazioneService;
    
    @Autowired
    private UtenteService utenteService;

    /**
     * Restituisce le informazioni sull'applicazione.
     * 
     * @return DTO contenente i metadati dell'applicazione
     */
    @GetMapping("/app-info")
    public AppMetadataDTO getAppInfo() {
        log.info("Ricevuta richiesta GET /api/frontend/app-info");
        AppMetadataDTO result = appMetadataService.getAppMetadataByName("Rendimento");
        log.info("Risposta per GET /api/frontend/app-info: {}", result);
        return result;
    }
    
    // I metodi relativi ai titoli sono stati spostati nel TitoloController
    
    /**
     * Restituisce i valori dell'enum PeriodicitaCedole.
     * 
     * @return mappa con i valori dell'enum
     */
    @GetMapping("/enum/periodicita-cedole")
    public Map<String, String> getPeriodicitaCedoleValues() {
        log.info("Ricevuta richiesta GET /api/frontend/enum/periodicita-cedole");
        Map<String, String> values = new LinkedHashMap<>();
        for (PeriodicitaCedole periodicita : PeriodicitaCedole.values()) {
            values.put(periodicita.name(), periodicita.getDescrizione());
        }
        log.info("Risposta per GET /api/frontend/enum/periodicita-cedole: {}", values);
        return values;
    }

    /**
     * Restituisce i valori dell'enum PeriodicitaBollo.
     * 
     * @return mappa con i valori dell'enum
     */
    @GetMapping("/enum/periodicita-bollo")
    public Map<String, String> getPeriodicitaBolloValues() {
        log.info("Ricevuta richiesta GET /api/frontend/enum/periodicita-bollo");
        Map<String, String> values = new LinkedHashMap<>();
        for (PeriodicitaBollo periodicita : PeriodicitaBollo.values()) {
            values.put(periodicita.name(), periodicita.getDescrizione());
        }
        log.info("Risposta per GET /api/frontend/enum/periodicita-bollo: {}", values);
        return values;
    }
    
    /**
     * Restituisce i valori dell'enum TipoTitolo.
     * 
     * @return mappa con i valori dell'enum
     */
    @GetMapping("/enum/tipo-titolo")
    public Map<String, String> getTipoTitoloValues() {
        log.info("Ricevuta richiesta GET /api/frontend/enum/tipo-titolo");
        Map<String, String> values = new LinkedHashMap<>();
        for (TipoTitolo tipo : TipoTitolo.values()) {
            values.put(tipo.name(), tipo.getDescrizione());
        }
        log.info("Risposta per GET /api/frontend/enum/tipo-titolo: {}", values);
        return values;
    }
    
    /**
     * Recupera l'ultima simulazione per ogni titolo.
     * 
     * @return lista delle ultime simulazioni per ogni titolo
     */
    @GetMapping("/simulazioni/latest")
    public List<SimulazioneDTO> getLatestSimulazioniPerTitolo() {
        log.info("Ricevuta richiesta GET /api/frontend/simulazioni/latest");
        
        // Inizia il conteggio del tempo
        long startTime = System.currentTimeMillis();
        
        // Ottieni l'utente corrente
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // Ottieni l'ID dell'utente corrente
        Integer utenteId = utenteService.findByUsername(username)
                .map(UtenteResponseDTO::getIdUtente)
                .orElseThrow(() -> new IllegalStateException("Utente non autenticato"));
        
        // Usa il metodo ottimizzato che filtra direttamente nel database e ordina per data di scadenza crescente
        List<SimulazioneDTO> simulazioni = simulazioneService.getSimulazioniByUtenteIdOrderByScadenzaAsc(utenteId, true);
        
        // Elimina i duplicati mantenendo solo la simulazione più recente per ogni titolo
        Map<Integer, SimulazioneDTO> simulazioniPerTitolo = new LinkedHashMap<>();
        for (SimulazioneDTO simulazione : simulazioni) {
            Integer titoloId = simulazione.getIdTitolo();
            if (!simulazioniPerTitolo.containsKey(titoloId) || 
                simulazione.getDataAcquisto().isAfter(simulazioniPerTitolo.get(titoloId).getDataAcquisto())) {
                simulazioniPerTitolo.put(titoloId, simulazione);
            }
        }
        
        // Converti la mappa in una lista
        List<SimulazioneDTO> result = new ArrayList<>(simulazioniPerTitolo.values());
        
        // Calcola il tempo di esecuzione in secondi
        long endTime = System.currentTimeMillis();
        double executionTimeInSeconds = (endTime - startTime) / 1000.0;
        
        log.info("Risposta per GET /api/frontend/simulazioni/latest: {} simulazioni trovate per l'utente ID: {} - Tempo di esecuzione: {} secondi", 
                result.size(), utenteId, executionTimeInSeconds);
        
        return result;
    }
    
}
