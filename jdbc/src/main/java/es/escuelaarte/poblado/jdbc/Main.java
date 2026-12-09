package es.escuelaarte.poblado.jdbc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {
        PobladoDAO dao = new PobladoDAO();

        // Descomenta UNA llamada cada vez que completes su método.
        // Puedes volver a comentar las pruebas anteriores: las lecturas no modifican datos.
        // Para A3 y A4, sustituye el 0 por el ID que imprimió A2 si ejecutas los pasos por separado.
        int idPrueba = 0;

        // A1. Consultar un taller existente y otro inexistente.
        // probarConsulta(dao);
        // A2. Crear un taller temporal y mostrar su ID. Ejecutar una sola vez.
        // idPrueba = probarAlta(dao);
        // A3. Modificar el taller temporal, consultarlo y probar un ID inexistente.
        // probarModificacion(dao, idPrueba);
        // A4. Eliminar el taller temporal y comprobar el borrado.
        // probarBorrado(dao, idPrueba);

        // B1. Listar inscripciones de un taller con inscritos y otro vacío.
        // probarListado(dao);
        // B2. Resumir todos los talleres.
        // probarResumen(dao);

        // C1. Inscripción correcta: ejecutar UNA sola vez sobre los datos iniciales.
        // probarInscripcion(dao);
        // C2. Inscripción duplicada: ejecutar DESPUÉS de C1, con C1 comentado.
        // probarError(dao, 1, 12, "PT2-DUP");
        // C3. Taller completo: independiente de C1 y C2.
        // probarError(dao, 3, 12, "PT2-LLENO");

        // D. Cargar el procedimiento SQL antes de ejecutar esta prueba.
        // probarProcedimiento(dao);
    }

    private static void probarConsulta(PobladoDAO dao) throws SQLException {
        System.out.println("--- A1. CONSULTAR ---");
        System.out.println("Taller 1: " + dao.consultarTaller(1));
        System.out.println("Taller 999 (null): " + dao.consultarTaller(999));
    }

    private static int probarAlta(PobladoDAO dao) throws SQLException {
        System.out.println("--- A2. CREAR ---");
        Taller nuevo = new Taller(0, "Estrellas de prueba", "Adornos de papel", 3,
            LocalDate.of(2026, 12, 30), "Cabaña artesanal", new BigDecimal("5.50"), 7, 7);
        int id = dao.crearTaller(nuevo);
        System.out.println("ID generado (anótalo para A3 y A4): " + id);
        System.out.println("Taller creado: " + dao.consultarTaller(id));
        return id;
    }

    private static void probarModificacion(PobladoDAO dao, int id) throws SQLException {
        System.out.println("--- A3. MODIFICAR ---");
        if (id <= 0) {
            System.out.println("Indica en idPrueba el ID generado en A2.");
            return;
        }
        System.out.println("Modificado: " + dao.modificarTaller(id, "Estrellas doradas", new BigDecimal("6.25")));
        System.out.println("Después: " + dao.consultarTaller(id));
        System.out.println("Modificar inexistente (false): " + dao.modificarTaller(999, "No existe", BigDecimal.ONE));
    }

    private static void probarBorrado(PobladoDAO dao, int id) throws SQLException {
        System.out.println("--- A4. ELIMINAR ---");
        if (id <= 0) {
            System.out.println("Indica en idPrueba el ID generado en A2.");
            return;
        }
        System.out.println("Eliminado: " + dao.eliminarTaller(id));
        System.out.println("Tras eliminar (null): " + dao.consultarTaller(id));
        System.out.println("Eliminar inexistente (false): " + dao.eliminarTaller(999));
        try {
            dao.eliminarTaller(1);
            System.out.println("ERROR: el taller 1 tiene inscripciones y no debe borrarse.");
        } catch (SQLException e) {
            System.out.println("Error esperado por FK: " + e.getMessage());
        }
    }

    private static void probarListado(PobladoDAO dao) throws SQLException {
        System.out.println("--- B1. INSCRIPCIONES ---");
        System.out.println("Taller 1:");
        dao.listarInscripciones(1).forEach(System.out::println);
        System.out.println("Taller 5 (lista vacía): " + dao.listarInscripciones(5));
    }

    private static void probarResumen(PobladoDAO dao) throws SQLException {
        System.out.println("--- B2. RESUMEN ---");
        dao.resumirTalleres().forEach(System.out::println);
    }

    private static void probarInscripcion(PobladoDAO dao) throws SQLException {
        System.out.println("--- C1. INSCRIPCIÓN CORRECTA ---");
        System.out.println("Plazas antes: " + dao.consultarTaller(1).getPlazasDisponibles());
        dao.inscribir(1, 12, "PT2-OK");
        System.out.println("Plazas después: " + dao.consultarTaller(1).getPlazasDisponibles());
        System.out.println("Inscripciones: " + dao.listarInscripciones(1).size());
        dao.listarInscripciones(1).forEach(System.out::println);
    }

    private static void probarError(PobladoDAO dao, int tallerId, int participanteId, String ref) throws SQLException {
        System.out.println("--- ROLLBACK: " + ref + " ---");
        int antes = dao.consultarTaller(tallerId).getPlazasDisponibles();
        int inscritosAntes = dao.listarInscripciones(tallerId).size();
        boolean fallo = false;
        try {
            dao.inscribir(tallerId, participanteId, ref);
            System.out.println("ERROR: la operación debería haber fallado");
        } catch (SQLException e) {
            fallo = true;
            System.out.println("Error esperado: " + e.getMessage());
        }
        int despues = dao.consultarTaller(tallerId).getPlazasDisponibles();
        int inscritosDespues = dao.listarInscripciones(tallerId).size();
        System.out.println("Plazas: " + antes + " -> " + despues);
        System.out.println("Inscripciones: " + inscritosAntes + " -> " + inscritosDespues);
        System.out.println("Rollback correcto: " + (fallo && antes == despues && inscritosAntes == inscritosDespues));
    }

    private static void probarProcedimiento(PobladoDAO dao) throws SQLException {
        System.out.println("--- D. PROCEDIMIENTO ---");
        System.out.println("Recaudación taller 1: " + dao.recaudacionTaller(1));
        System.out.println("Recaudación taller 5: " + dao.recaudacionTaller(5));
        System.out.println("Recaudación taller 999: " + dao.recaudacionTaller(999));
    }
}
