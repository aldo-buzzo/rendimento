
package com.example.rendimento.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class BorsaItalianaApiClient {

    private static final Logger logger =
        LoggerFactory.getLogger(BorsaItalianaApiClient.class);

    // Gestione sessione HTTP Borsa Italiana
    private final CookieManager cookieManager =
        new CookieManager(null, CookiePolicy.ACCEPT_ALL);

    // Client HTTP condiviso
    private final HttpClient httpClient =
        HttpClient.newBuilder()
            .cookieHandler(cookieManager)
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    // Parser JSON
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Token JWT Borsa Italiana
    private volatile String tokenBorsa;

    private static final Pattern REGEX_TOKEN =
        Pattern.compile("token=\"([^\"]+)\"");


    /**
     * Recupera il token JWT da Borsa Italiana.
     * Il token viene memorizzato e riutilizzato.
     *
     * @param isin codice ISIN del titolo
     * @return token JWT
     */
    private synchronized String ottieniTokenBorsa(String isin)
            throws IOException, InterruptedException {

        if (tokenBorsa != null) {
            return tokenBorsa;
        }

        String urlToken =
            "https://grafici.borsaitaliana.it/interactive-chart/"
            + isin + "-XMIL?lang=it";

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(urlToken))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent",
                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                + "Chrome/125.0.0.0 Safari/537.36")
            .header("Accept-Language",
                "it-IT,it;q=0.9,en-US;q=0.8,en;q=0.7")
            .GET()
            .build();

        HttpResponse<String> response =
            httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                "Errore warmup Borsa Italiana: HTTP "
                + response.statusCode());
        }

        Matcher matcher = REGEX_TOKEN.matcher(response.body());

        if (!matcher.find()) {
            throw new IOException(
                "Token JWT non trovato nella pagina Borsa Italiana");
        }

        tokenBorsa = matcher.group(1);

        logger.info(
            "Token JWT Borsa Italiana acquisito. Lunghezza: {}",
            tokenBorsa.length());

        return tokenBorsa;
    }


    /**
     * Recupera il corso dall'API JSON di Borsa Italiana.
     *
     * @param isin codice ISIN del titolo
     * @return corso dell'ultimo dato disponibile
     */
    public BigDecimal ottieniCorsoDaApi(String isin)
            throws IOException, InterruptedException {

        isin = isin.trim().toUpperCase();

        String token = ottieniTokenBorsa(isin);

        String url =
            "https://grafici.borsaitaliana.it/api/instruments/"
            + isin
            + ",XMIL,ISIN/history/period"
            + "?period=1M"
            + "&adjustment=true"
            + "&add-last-price=true";

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(30))
            .header("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
                + "AppleWebKit/537.36 (KHTML, like Gecko) "
                + "Chrome/125.0.0.0 Safari/537.36")
            .header("Accept", "application/json")
            .header("Authorization", "Bearer " + token)
            .header("Referer",
                "https://grafici.borsaitaliana.it/")
            .GET()
            .build();

        HttpResponse<String> response =
            httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                "API Borsa Italiana HTTP "
                + response.statusCode()
                + ": " + response.body());
        }

        JsonNode root =
            objectMapper.readTree(response.body());

        JsonNode punti =
            root.path("history").path("historyDt");

        if (!punti.isArray() || punti.isEmpty()) {
            throw new IOException(
                "Nessun dato storico disponibile per " + isin);
        }

        JsonNode ultimo = punti.get(punti.size() - 1);

        JsonNode prezzo = ultimo.path("lastPx");

        if (prezzo.isMissingNode() || prezzo.isNull()) {
            prezzo = ultimo.path("closePx");
        }

        if (prezzo.isMissingNode() || prezzo.isNull()) {
            throw new IOException(
                "Prezzo non presente nell'ultimo punto per " + isin);
        }

        BigDecimal corso = prezzo.decimalValue();

        if (corso.signum() <= 0) {
            throw new IOException("Corso non valido: " + corso);
        }

        return corso;
    }
}
