package com.example.casosprueba;

import com.example.casosprueba.models.Prestamo;
import com.example.casosprueba.services.PrestamoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrestamoValidatorTest {

    private PrestamoService prestamoService;

    @BeforeEach
    void setUp() {
        prestamoService = new PrestamoService();
    }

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

    @Test
    void cadenaConMenosDeCincoCamposDebeFallarEstructura() {
        String cadena = "INF-0042,20.345.678-6,estudiante,2026-11-10";

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.isEstructuraInvalida());
        assertEquals(1, resultado.getErrores().size());
        assertEquals(new Prestamo.ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos"), resultado.getErrores().get(0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INF-0001", "INF-0042", "MAT-0107", "FIS-0230", "QUI-0015", "HIS-0500"})
    void codigosValidosEnCatalogoDebenPasar(String codigo) {
        LocalDate prestamo = LocalDate.now().minusDays(1);
        LocalDate devolucion = prestamo.plusDays(3);
        String cadena = String.format("%s,20.345.678-6,estudiante,%s,%s", codigo, prestamo, devolucion);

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
        LocalDate devolucion = prestamo.plusDays(8);
        String cadena = String.format("INF-0042,20.345.678-6,estudiante,%s,%s", prestamo, devolucion);

        Prestamo resultado = prestamoService.validarSolicitud(cadena);

        assertFalse(resultado.isValido());
        assertTrue(resultado.getErrores().contains(
                new Prestamo.ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario")
        ));
    }
}