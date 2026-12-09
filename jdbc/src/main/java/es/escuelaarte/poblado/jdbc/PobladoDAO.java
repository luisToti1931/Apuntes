package es.escuelaarte.poblado.jdbc;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PobladoDAO {
    private Taller leerTaller(ResultSet rs) throws SQLException {
        return new Taller(rs.getInt("id"), rs.getString("nombre"), rs.getString("descripcion"),
            rs.getInt("monitor_id"), rs.getDate("fecha").toLocalDate(), rs.getString("ubicacion"),
            rs.getBigDecimal("precio"), rs.getInt("capacidad"), rs.getInt("plazas_disponibles"));
    }

    // A2 · Plantilla C (INSERT con ID generado). El id del objeto se ignora: lo genera MySQL.
    public int crearTaller(Taller taller) throws SQLException {
        String sql = "INSERT INTO talleres(nombre, descripcion, monitor_id, fecha, ubicacion, precio, capacidad, plazas_disponibles) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, taller.getNombre());
            st.setString(2, taller.getDescripcion());
            st.setInt(3, taller.getMonitorId());
            st.setDate(4, Date.valueOf(taller.getFecha()));      // LocalDate -> java.sql.Date
            st.setString(5, taller.getUbicacion());
            st.setBigDecimal(6, taller.getPrecio());
            st.setInt(7, taller.getCapacidad());
            st.setInt(8, taller.getPlazasDisponibles());
            st.executeUpdate();
            try (ResultSet claves = st.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
                throw new SQLException("No se ha generado el ID del taller");
            }
        }
    }

    // A1 · Plantilla B (una fila por clave). Devuelve null si no existe.
    public Taller consultarTaller(int id) throws SQLException {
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

    // A3 · Plantilla D (UPDATE con filas afectadas)
    public boolean modificarTaller(int id, String nombre, BigDecimal precio) throws SQLException {
        String sql = "UPDATE talleres SET nombre = ?, precio = ? WHERE id = ?";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setString(1, nombre);
            st.setBigDecimal(2, precio);
            st.setInt(3, id);
            return st.executeUpdate() == 1;
        }
    }

    // A4 · Plantilla D (DELETE). Con inscripciones, la FK lanza SQLException (1451) y Main la muestra.
    public boolean eliminarTaller(int id) throws SQLException {
        String sql = "DELETE FROM talleres WHERE id = ?";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, id);
            return st.executeUpdate() == 1;
        }
    }

    // B1 · Plantilla A + JOIN entre dos tablas (Consultas SQL comunes > Solo lo que tiene pareja)
    public List<DetalleInscripcion> listarInscripciones(int tallerId) throws SQLException {
        List<DetalleInscripcion> resultado = new ArrayList<>();
        String sql = "SELECT i.id, p.nombre, p.apellidos, i.importe, i.referencia "
                + "FROM inscripciones i JOIN participantes p ON i.participante_id = p.id "
                + "WHERE i.taller_id = ? ORDER BY i.id";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql)) {
            st.setInt(1, tallerId);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    resultado.add(new DetalleInscripcion(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getBigDecimal("importe"),
                            rs.getString("referencia")));
                }
            }
        }
        return resultado;
    }

    // B2 · Plantilla E (LEFT JOIN + COUNT + GROUP BY): los talleres sin inscripciones salen con 0
    public List<ResumenTaller> resumirTalleres() throws SQLException {
        List<ResumenTaller> resultado = new ArrayList<>();
        String sql = "SELECT t.id, t.nombre AS taller, COUNT(i.id) AS inscritos "
                + "FROM talleres t LEFT JOIN inscripciones i ON i.taller_id = t.id "
                + "GROUP BY t.id, t.nombre ORDER BY t.id";
        try (Connection con = Conexion.abrir();
             PreparedStatement st = con.prepareStatement(sql);
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) {
                resultado.add(new ResumenTaller(
                        rs.getInt("id"),
                        rs.getString("taller"),
                        rs.getInt("inscritos")));      // ResumenTaller usa int
            }
        }
        return resultado;
    }

    // C · Plantilla F2 (transacción con lectura y UPDATE condicionado)
    public void inscribir(int tallerId, int participanteId, String referencia) throws SQLException {
        try (Connection con = Conexion.abrir()) {
            con.setAutoCommit(false);
            try {
                // 1. Leer el precio del taller (será el importe de la inscripción)
                BigDecimal precio;
                try (PreparedStatement st = con.prepareStatement(
                        "SELECT precio FROM talleres WHERE id = ? FOR UPDATE")) {
                    st.setInt(1, tallerId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("El taller " + tallerId + " no existe");
                        }
                        precio = rs.getBigDecimal("precio");
                    }
                }

                // 2. Ocupar una plaza solo si queda alguna (taller completo -> 0 filas -> error)
                try (PreparedStatement st = con.prepareStatement(
                        "UPDATE talleres SET plazas_disponibles = plazas_disponibles - 1 "
                        + "WHERE id = ? AND plazas_disponibles > 0")) {
                    st.setInt(1, tallerId);
                    if (st.executeUpdate() != 1) {
                        throw new SQLException("El taller " + tallerId + " no tiene plazas disponibles");
                    }
                }

                // 3. Registrar la inscripción (inscripción repetida -> UNIQUE uq_inscripcion, 1062)
                try (PreparedStatement st = con.prepareStatement(
                        "INSERT INTO inscripciones(taller_id, participante_id, importe, referencia) VALUES (?, ?, ?, ?)")) {
                    st.setInt(1, tallerId);
                    st.setInt(2, participanteId);
                    st.setBigDecimal(3, precio);
                    st.setString(4, referencia);
                    st.executeUpdate();
                }

                con.commit();
            } catch (SQLException e) {
                con.rollback();        // devuelve la plaza si el INSERT ha fallado
                throw e;
            }
        }
    }

    // D · Plantilla G (procedimiento con parámetro OUT de tipo DECIMAL)
    public BigDecimal recaudacionTaller(int tallerId) throws SQLException {
        try (Connection con = Conexion.abrir();
             CallableStatement cs = con.prepareCall("{CALL recaudacion_taller(?, ?)}")) {
            cs.setInt(1, tallerId);
            cs.registerOutParameter(2, Types.DECIMAL);
            cs.execute();
            return cs.getBigDecimal(2);
        }
    }
}
