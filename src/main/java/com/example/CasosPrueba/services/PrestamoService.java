package com.example.CasosPrueba.services;

import com.example.CasosPrueba.models.Prestamo;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class PrestamoService {

    private static final Pattern CODIGO_LIBRO_PATTERN = Pattern.compile("^[A-Z]{3}-\\d{4}$");
    private static final Pattern RUT_FORMATO_PATTERN = Pattern.compile("^\\d{2}\\.\\d{3}\\.\\d{3}-[\\dK]$");
    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private static final Map<String, Integer> PLAZO_MAXIMO_DIAS = Map.of(
            "estudiante", 7,
            "funcionario", 10,
            "docente", 14
    );

    private final Set<String> catalogoCodigos;

    public PrestamoService() {
        this.catalogoCodigos = cargarCatalogo("libros.csv");
    }

    public PrestamoService(Set<String> catalogoCodigos) {
        this.catalogoCodigos = Set.copyOf(catalogoCodigos);
    }

    public Prestamo validarSolicitud(String cadena) {
        Prestamo prestamo = new Prestamo();

        if (cadena == null) {
            prestamo.setEstructuraInvalida(true);
            prestamo.setValido(false);
            prestamo.setErrores(List.of(
                    new Prestamo.ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos")
            ));
            return prestamo;
        }

        String[] campos = cadena.split(",", -1);
        if (campos.length != 5) {
            prestamo.setEstructuraInvalida(true);
            prestamo.setValido(false);
            prestamo.setErrores(List.of(
                    new Prestamo.ErrorValidacion("cadena", "La cadena debe contener exactamente 5 campos")
            ));
            return prestamo;
        }

        prestamo.setCodigoLibro(campos[0].trim());
        prestamo.setRutUsuario(campos[1].trim());
        prestamo.setTipoUsuario(campos[2].trim());
        String fechaPrestamoTexto = campos[3].trim();
        String fechaDevolucionTexto = campos[4].trim();

        List<Prestamo.ErrorValidacion> errores = new ArrayList<>();

        validarCodigoLibro(prestamo.getCodigoLibro(), errores);
        validarRutUsuario(prestamo.getRutUsuario(), errores);
        boolean tipoValido = validarTipoUsuario(prestamo.getTipoUsuario(), errores);

        LocalDate fechaPrestamo = parsearFechaEstricto(fechaPrestamoTexto);
        boolean fechaPrestamoValida = validarFechaPrestamo(fechaPrestamoTexto, fechaPrestamo, errores);
        if (fechaPrestamoValida) {
            prestamo.setFechaPrestamo(fechaPrestamo);
        }

        LocalDate fechaDevolucion = parsearFechaEstricto(fechaDevolucionTexto);
        if (fechaDevolucion != null) {
            prestamo.setFechaDevolucion(fechaDevolucion);
        }
        validarFechaDevolucion(
                fechaDevolucionTexto,
                fechaDevolucion,
                prestamo.getFechaPrestamo(),
                fechaPrestamoValida,
                prestamo.getTipoUsuario(),
                tipoValido,
                errores
        );

        if (errores.isEmpty()) {
            prestamo.setValido(true);
            prestamo.setMensaje("Préstamo validado correctamente");
        } else {
            prestamo.setValido(false);
            prestamo.setErrores(errores);
        }
        return prestamo;
    }

    private void validarCodigoLibro(String codigoLibro, List<Prestamo.ErrorValidacion> errores) {
        if (!CODIGO_LIBRO_PATTERN.matcher(codigoLibro).matches()) {
            errores.add(new Prestamo.ErrorValidacion("codigo_libro", "Formato de código no válido"));
            return;
        }
        if (!catalogoCodigos.contains(codigoLibro)) {
            errores.add(new Prestamo.ErrorValidacion("codigo_libro", "Código no encontrado en el catálogo"));
        }
    }

    private void validarRutUsuario(String rutUsuario, List<Prestamo.ErrorValidacion> errores) {
        if (!RUT_FORMATO_PATTERN.matcher(rutUsuario).matches()) {
            errores.add(new Prestamo.ErrorValidacion("rut_usuario", "Formato de RUT no válido"));
            return;
        }
        String[] partes = rutUsuario.split("-");
        String cuerpo = partes[0].replace(".", "");
        char dvEsperado = calcularDigitoVerificador(cuerpo);
        char dvIngresado = partes[1].charAt(0);
        if (dvEsperado != dvIngresado) {
            errores.add(new Prestamo.ErrorValidacion("rut_usuario", "Dígito verificador incorrecto"));
        }
    }

    private char calcularDigitoVerificador(String cuerpoNumerico) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpoNumerico.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpoNumerico.charAt(i)) * factor;
            factor = (factor == 7) ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return Character.forDigit(resto, 10);
    }

    private boolean validarTipoUsuario(String tipoUsuario, List<Prestamo.ErrorValidacion> errores) {
        if (!PLAZO_MAXIMO_DIAS.containsKey(tipoUsuario)) {
            errores.add(new Prestamo.ErrorValidacion("tipo_usuario", "Tipo de usuario no válido"));
            return false;
        }
        return true;
    }

    private boolean validarFechaPrestamo(String fechaTexto, LocalDate fecha, List<Prestamo.ErrorValidacion> errores) {
        if (fecha == null) {
            errores.add(new Prestamo.ErrorValidacion("fecha_prestamo", "Formato de fecha no válido"));
            return false;
        }
        if (fecha.isAfter(LocalDate.now())) {
            errores.add(new Prestamo.ErrorValidacion("fecha_prestamo", "La fecha de préstamo no puede ser posterior a la fecha actual"));
            return false;
        }
        return true;
    }

    private void validarFechaDevolucion(
            String fechaTexto,
            LocalDate fechaDevolucion,
            LocalDate fechaPrestamo,
            boolean fechaPrestamoValida,
            String tipoUsuario,
            boolean tipoValido,
            List<Prestamo.ErrorValidacion> errores
    ) {
        if (fechaDevolucion == null) {
            errores.add(new Prestamo.ErrorValidacion("fecha_devolucion", "Formato de fecha no válido"));
            return;
        }
        if (!fechaPrestamoValida || fechaPrestamo == null) {
            return;
        }
        if (!fechaDevolucion.isAfter(fechaPrestamo)) {
            errores.add(new Prestamo.ErrorValidacion("fecha_devolucion", "La fecha de devolución debe ser posterior a la fecha de préstamo"));
            return;
        }
        if (tipoValido) {
            long dias = ChronoUnit.DAYS.between(fechaPrestamo, fechaDevolucion);
            int limiteDias = PLAZO_MAXIMO_DIAS.get(tipoUsuario);
            if (dias > limiteDias) {
                errores.add(new Prestamo.ErrorValidacion("fecha_devolucion", "El plazo excede el máximo permitido para el tipo de usuario"));
            }
        }
    }

    private LocalDate parsearFechaEstricto(String fechaTexto) {
        if (fechaTexto == null || fechaTexto.length() != 10) {
            return null;
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaTexto, FECHA_FORMATTER);
            return fecha.format(FECHA_FORMATTER).equals(fechaTexto) ? fecha : null;
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private Set<String> cargarCatalogo(String rutaRecurso) {
        Set<String> codigos = new HashSet<>();
        try {
            ClassPathResource resource = new ClassPathResource(rutaRecurso);
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                String linea;
                boolean primeraLinea = true;
                while ((linea = reader.readLine()) != null) {
                    if (primeraLinea) {
                        primeraLinea = false;
                        continue;
                    }
                    if (!linea.isBlank()) {
                        String[] columnas = linea.split(",");
                        codigos.add(columnas[0].trim());
                    }
                }
            }
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo cargar el catálogo desde " + rutaRecurso, ex);
        }
        return codigos;
    }
}