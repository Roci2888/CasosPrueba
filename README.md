# Tarea 3 - Ingeniería de Software

**Estudiante:** [Rocio] [Perez]  
**Usuario GitHub:** [@Roci2888]  
**Repositorio:** tarea3-perez-rocio

## Descripción del proyecto
Sistema para la Biblioteca Central de la Universidad de La Frontera que valida solicitudes de préstamo de libros. Cada solicitud llega como una cadena de 5 campos separados por coma (`codigo_libro`, `rut_usuario`, `tipo_usuario`, `fecha_prestamo`, `fecha_devolucion`). El desarrollo se realizó siguiendo la metodología TDD (Desarrollo Guiado por Pruebas).

## Tecnologías utilizadas
- Java 21
- Spring Boot 4.2.1
- Maven
- JUnit 5 / Spring Boot Starter Test
- JaCoCo (para medición de cobertura de código)

## Ejecución del proyecto
Para levantar el proyecto localmente:
```bash
mvn spring-boot:run

## Ejemplo de llamada con curl
curl -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena": "INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'

## Informe SonarQube
**Tabla 1: métricas antes y después de las mejoras.**

| Métrica | Antes | Después |
| :--- | :--- | :--- |
| Bugs | 1 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 79.1% | 79.8% |
| Code Smells | 9 | 0 |

**Tabla 2: una fila por cada commit de la rama feature/SonarQube.**

| Commit | Problema reportado por SonarQube | Cambio realizado |
| :--- | :--- | :--- |
| sonar: Codigo mejorado | 1 bug extra: doble constructor en model. 9 code smells extra: Variables, imports o parámetros sin usar; Código duplicado; Pruebas sin assert claro o métodos de prueba muy largos. | Mayor número de pruebas unitarias |
| sonar: Codigo mejorado 2 | 4 code smells extra: Pruebas sin assert claro o métodos de prueba muy largos. | Variables o parámetros sin usar eliminados. Código duplicado reducido |
| sonar: Codigo mejorado 3 | 0 bugs y 0 code smells | Sin problemas |