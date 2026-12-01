package com.bcsystems.siga.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Catálogos estáticos que usa el frontend (no dependen de la base de datos). */
@RestController
@RequestMapping("/api/v1/catalogos")
public class CatalogosController {

    public record Pais(String codigo, String nombre, String prefijo) {
    }

    private static final List<Pais> PAISES = List.of(
            new Pais("MX", "México", "+52"),
            new Pais("US", "Estados Unidos", "+1"),
            new Pais("CA", "Canadá", "+1"),
            new Pais("GT", "Guatemala", "+502"),
            new Pais("BZ", "Belice", "+501"),
            new Pais("SV", "El Salvador", "+503"),
            new Pais("HN", "Honduras", "+504"),
            new Pais("NI", "Nicaragua", "+505"),
            new Pais("CR", "Costa Rica", "+506"),
            new Pais("PA", "Panamá", "+507"),
            new Pais("CU", "Cuba", "+53"),
            new Pais("DO", "República Dominicana", "+1"),
            new Pais("PR", "Puerto Rico", "+1"),
            new Pais("CO", "Colombia", "+57"),
            new Pais("VE", "Venezuela", "+58"),
            new Pais("EC", "Ecuador", "+593"),
            new Pais("PE", "Perú", "+51"),
            new Pais("BO", "Bolivia", "+591"),
            new Pais("CL", "Chile", "+56"),
            new Pais("AR", "Argentina", "+54"),
            new Pais("UY", "Uruguay", "+598"),
            new Pais("PY", "Paraguay", "+595"),
            new Pais("BR", "Brasil", "+55"),
            new Pais("ES", "España", "+34"),
            new Pais("FR", "Francia", "+33"),
            new Pais("DE", "Alemania", "+49"),
            new Pais("IT", "Italia", "+39"),
            new Pais("PT", "Portugal", "+351"),
            new Pais("GB", "Reino Unido", "+44"),
            new Pais("CN", "China", "+86"),
            new Pais("JP", "Japón", "+81"),
            new Pais("KR", "Corea del Sur", "+82"),
            new Pais("IN", "India", "+91"));

    @GetMapping("/paises")
    public ResponseEntity<List<Pais>> paises() {
        return ResponseEntity.ok(PAISES);
    }
}
