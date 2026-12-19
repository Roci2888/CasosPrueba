package com.example.CasosPrueba;

import com.example.CasosPrueba.models.Prestamo;
import com.example.CasosPrueba.services.PrestamoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {

    private PrestamoService prestamoService;

    @BeforeEach
    void setUp() {
        prestamoService = new PrestamoService(Set.of(
                "INF-0001",
                "INF-0042",
                "MAT-0107",
                "FIS-0230",
                "QUI-0015",
                "HIS-0500"
        ));
    }

    // --- Caso válido general ---
    @Test
    void solicitudValidaEstudianteDebeAprobar() {
        LocalDate prestamo = LocalDate.now().minusDays(2);
        LocalDate devolucion = prestamo.plusDays(5);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
        assertFalse(resultado.isEstructuraInvalida());
        assertEquals("Préstamo validado correctamente", resultado.getMensaje());
    }

    // --- Estructura de cadena (HTTP 400 / 5 campos) ---
    @Test
    void cadenaConMenosDeCincoCamposDebeFallarEstructura() {
        String cadena = "INF-0042,20.345.678-6,estudiante,2026-11-10";

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.isEstructuraInvalida());
        assertEquals(1, resultado.getErrores().size());
        assertEquals(new Prestamo.ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"), resultado.getErrores().get(0));
    }

    // --- Regla 1: codigo_libro ---
    @Test
    void codigoLibroValidoEnCatalogoDebePasar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("MAT-0107,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
    }

    @Test
    void codigoLibroFormatoInvalidoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("inf-42,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("codigo_libro", "Formato de código no válido")
        ));
    }

    @Test
    void codigoLibroNoExistenteEnCatalogoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("INF-9999,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo")
        ));
    }

    // --- Regla 2: rut_usuario ---
    @Test
    void rutValidoDebePasar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
    }

    @Test
    void rutFormatoInvalidoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("INF-0042,20345678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("rut_usuario", "Formato de RUT no válido")
        ));
    }

    @Test
    void rutDigitoVerificadorIncorrectoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("INF-0042,20.345.678-9,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("rut_usuario", "Dígito verificador incorrecto")
        ));
    }

    // --- Regla 3: tipo_usuario ---
    @Test
    void tipoUsuarioDocenteValidoDebePasar() {
        LocalDate prestamo = LocalDate.now().minusDays(2);
        LocalDate devolucion = prestamo.plusDays(14);
        String cadena = String.format("INF-0042,20.345.678-6,docente,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
    }

    @Test
    void tipoUsuarioInvalidoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("INF-0042,20.345.678-6,invitado,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("tipo_usuario", "Tipo de usuario no válido")
        ));
    }

    // --- Regla 4: fecha_prestamo ---
    @Test
    void fechaPrestamoValidaDebePasar() {
        LocalDate prestamo = LocalDate.now();
        LocalDate devolucion = prestamo.plusDays(2);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
    }

    @Test
    void fechaPrestamoInexistenteDebeFallarFormato() {
        String cadena = "INF-0042,20.345.678-6,estudiante,2026-02-30,2026-03-02";

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("fecha_prestamo", "Formato de fecha no válido")
        ));
    }

    @Test
    void fechaPrestamoFuturaDebeFallar() {
        LocalDate futura = LocalDate.now().plusDays(1);
        LocalDate devolucion = futura.plusDays(3);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", futura, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual")
        ));
    }

    // --- Regla 5: fecha_devolucion ---
    @Test
    void fechaDevolucionValidaDentroDelPlazoDebePasar() {
        LocalDate prestamo = LocalDate.now().minusDays(3);
        LocalDate devolucion = prestamo.plusDays(7);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertTrue(resultado.isValido());
    }

    @Test
    void fechaDevolucionIgualAPrestamoDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(2);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, prestamo);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo")
        ));
    }

    @Test
    void fechaDevolucionPlazoExcedidoEstudianteDebeFallar() {
        LocalDate prestamo = LocalDate.now().minusDays(2);
        LocalDate devolucion = prestamo.plusDays(8); // Máximo estudiante: 7 días
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")
        ));
    }
}
