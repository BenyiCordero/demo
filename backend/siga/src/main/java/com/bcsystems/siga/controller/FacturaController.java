package com.bcsystems.siga.controller;

import com.bcsystems.siga.dto.CancelarFacturaRequest;
import com.bcsystems.siga.dto.FacturaRequest;
import com.bcsystems.siga.dto.FacturaResponse;
import com.bcsystems.siga.dto.FacturaStatsResponse;
import com.bcsystems.siga.service.FacturaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/facturas")
public class FacturaController {

    private final FacturaService facturaService;

    public FacturaController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('FACTURAS_VER')")
    public ResponseEntity<Page<FacturaResponse>> listar(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) Integer idCliente,
            @RequestParam(required = false) LocalDateTime fechaInicio,
            @RequestParam(required = false) LocalDateTime fechaFin,
            @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(facturaService.listar(texto, estado, idCliente, fechaInicio, fechaFin, pageable));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('FACTURAS_VER')")
    public ResponseEntity<FacturaStatsResponse> stats(
            @RequestParam(required = false) LocalDateTime fechaInicio,
            @RequestParam(required = false) LocalDateTime fechaFin) {
        return ResponseEntity.ok(facturaService.stats(fechaInicio, fechaFin));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('FACTURAS_VER')")
    public ResponseEntity<FacturaResponse> obtener(@PathVariable Integer id) {
        return ResponseEntity.ok(facturaService.obtener(id));
    }

    /** Facturas (vigentes y canceladas) de una venta, la más reciente primero. */
    @GetMapping("/venta/{idVenta}")
    @PreAuthorize("hasAuthority('FACTURAS_VER')")
    public ResponseEntity<List<FacturaResponse>> porVenta(@PathVariable Integer idVenta) {
        return ResponseEntity.ok(facturaService.listarPorVenta(idVenta));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('FACTURAS_CREAR')")
    public ResponseEntity<FacturaResponse> crear(@Valid @RequestBody FacturaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(facturaService.crear(request));
    }

    @PostMapping("/{id}/cancelar")
    @PreAuthorize("hasAuthority('FACTURAS_CANCELAR')")
    public ResponseEntity<FacturaResponse> cancelar(@PathVariable Integer id,
                                                    @Valid @RequestBody CancelarFacturaRequest request) {
        return ResponseEntity.ok(facturaService.cancelar(id, request.motivo()));
    }
}
