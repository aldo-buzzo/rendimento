package com.example.rendimento.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.example.rendimento.service.impl.BorsaItalianaBotServiceImpl;
@SpringBootTest 
public class TestBorsaItaliana {
    // @Test
    // void verificaToken() {

    //     BorsaItalianaBotServiceImpl borsaItaliana = new BorsaItalianaBotServiceImpl();

    //     borsaItaliana.testTokenBorsa();
    // }


    // @Test
    // void verificaPrezzo() {

    //     BorsaItalianaBotServiceImpl borsaItaliana = new BorsaItalianaBotServiceImpl();

    //     try {
    //         BigDecimal prezzo =
    //             borsaItaliana.ottieniCorsoDaApi("IT0005684888");

    //         System.out.println("Prezzo BOT: " + prezzo);

    //     } catch (Exception e) {
    //         e.printStackTrace();
    //     }
    // }

    @Autowired
    private BorsaItalianaBotServiceImpl botService;

    @Test
    void testGetCorsoByIsin() {

        String isin = "IT0005684888";

        BigDecimal corso = botService.getCorsoByIsin(isin);

        assertNotNull(corso);
        assertTrue(corso.compareTo(BigDecimal.ZERO) > 0);

        System.out.println("ISIN: " + isin);
        System.out.println("Corso recuperato: " + corso);
    }

}
