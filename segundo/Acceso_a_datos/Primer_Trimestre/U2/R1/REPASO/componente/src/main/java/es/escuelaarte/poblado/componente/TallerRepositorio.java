package es.escuelaarte.poblado.componente;

import java.sql.SQLException;
import java.util.List;

// Chuletario: Estructura del proyecto y capas > Interfaz e implementación
// Solo las firmas, terminadas en ; (QUÉ operaciones ofrece el componente)
public interface TallerRepositorio {
    List<Taller> buscarPorPlazas(int minimo) throws SQLException;
    Taller buscarPorId(int id) throws SQLException;
}
