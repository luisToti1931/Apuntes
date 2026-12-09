package es.escuelaarte.poblado.componente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TallerRepositorioMySQL implements TallerRepositorio {
    private Taller leerTaller(ResultSet rs) throws SQLException {
        return new Taller(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
            rs.getInt("monitor_id"), rs.getDate("fecha").toLocalDate(), rs.getString("ubicacion"),
            rs.getBigDecimal("precio"), rs.getInt("capacidad"), rs.getInt("plazas_disponibles"));
    }

    // PASO 1.1 · Plantilla A (lista de filas). Lista vacía si no hay coincidencias.
    @Override
    public List<Taller> buscarPorPlazas(int minimo) throws SQLException {
        List<Taller> resultado = new ArrayList<>();
        String sql = "SELECT id, nombre, descripcion, monitor_id, fecha, ubicacion, precio, capacidad, plazas_disponibles "
                + "FROM talleres WHERE plazas_disponibles >= ? ORDER BY id";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, minimo);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(leerTaller(rs));
                }
            }
        }
        return resultado;
    }

    // PASO 1.2 · Plantilla B (una fila por clave). Aquí se devuelve null si no existe, no Optional.
    @Override
    public Taller buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, descripcion, monitor_id, fecha, ubicacion, precio, capacidad, plazas_disponibles "
                + "FROM talleres WHERE id = ?";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) {
                    return leerTaller(rs);
                }
            }
        }
        return null;
    }
}
