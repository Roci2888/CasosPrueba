package com.example.CasosPrueba.controllers;

import com.example.CasosPrueba.models.Prestamo;
import com.example.CasosPrueba.services.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping("/validar")
    public ResponseEntity<Map<String, Object>> validar(@RequestBody SolicitudRequest solicitud) {
        String cadena = solicitud != null ? solicitud.cadena() : null;
        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        Map<String, Object> cuerpo = new LinkedHashMap<>();
        cuerpo.put("valido", resultado.isValido());

        if (resultado.isValido()) {
            cuerpo.put("mensaje", resultado.getMensaje());
            cuerpo.put("timestamp", Instant.now().toString());
            return ResponseEntity.ok(cuerpo);
        }

        cuerpo.put("errores", resultado.getErrores());
        cuerpo.put("timestamp", Instant.now().toString());

        if (resultado.isEstructuraInvalida()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(cuerpo);
        }
        return ResponseEntity.ok(cuerpo);
    }

    public record SolicitudRequest(String cadena) {
    }
}

