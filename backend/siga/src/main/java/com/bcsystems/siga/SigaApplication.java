package com.bcsystems.siga;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.util.TimeZone;

@SpringBootApplication
@EnableScheduling
public class SigaApplication {

    public static void main(String[] args) {
        // Antes de arrancar Spring: el conversor de Mongo usa la zona por defecto (guarda en UTC)
        TimeZone.setDefault(TimeZone.getTimeZone("America/Mexico_City"));
        SpringApplication.run(SigaApplication.class, args);
    }

}
