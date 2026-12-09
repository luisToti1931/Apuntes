package es.escuelaarte.poblado.consumidor;

import es.escuelaarte.poblado.componente.*;

public class Main {
    public static void main(String[] args) throws Exception {
        // Variable del tipo de la INTERFAZ, objeto de la implementación
        TallerRepositorio repo = new TallerRepositorioMySQL();

        // PASO 1.1: talleres con al menos 5 plazas (ids 1, 4, 5, 7 y 8 al inicio).
        System.out.println("Talleres con al menos 5 plazas:");
        for (Taller t : repo.buscarPorPlazas(5)) System.out.println(t);
        System.out.println("Con 100 plazas: " + repo.buscarPorPlazas(100));

        // PASO 1.2: consultar un taller existente y otro inexistente.
        System.out.println("Taller 1: " + repo.buscarPorId(1));
        System.out.println("Taller 999 (null): " + repo.buscarPorId(999));
    }
}
