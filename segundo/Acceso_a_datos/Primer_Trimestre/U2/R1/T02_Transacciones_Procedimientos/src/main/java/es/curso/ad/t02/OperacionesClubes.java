package es.curso.ad.t02;

import java.beans.Statement;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class OperacionesClubes {
    public void transferir(int origenId, int destinoId,
            BigDecimal importe) throws SQLException {
        if (origenId == destinoId || importe == null ||
                importe.signum() <= 0) {
            throw new IllegalArgumentException("Transferencia no válida");
        }

        try (Connection conexion = Conexion.abrir()) {

            conexion.setAutoCommit(false);
            try {
                String descuento = "UPDATE club SET presupuesto = presupuesto - ? " +
                        "WHERE id = ? AND presupuesto >= ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(descuento)) {
                    sentencia.setBigDecimal(1, importe);
                    sentencia.setInt(2, origenId);
                    sentencia.setBigDecimal(3, importe);
                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("Origen inexistente o saldo insuficiente");
                    }
                }

                String abono = "UPDATE club SET presupuesto = presupuesto + ? WHERE id = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(abono)) {
                    sentencia.setBigDecimal(1, importe);
                    sentencia.setInt(2, destinoId);
                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("El club destino no existe");
                    }
                }

                String registrar = "INSERT INTO movimiento(" +
                        "club_origen_id, club_destino_id, importe) VALUES (?, ?, ?)";
                try (PreparedStatement sentencia = conexion.prepareStatement(registrar)) {
                    sentencia.setInt(1, origenId);
                    sentencia.setInt(2, destinoId);
                    sentencia.setBigDecimal(3, importe);
                    sentencia.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    conexion.rollback();
                } catch (SQLException errorRollback) {
                    e.addSuppressed(errorRollback);
                }
                throw e;
            }
        }
    }

    public int contarJugadores(int clubId) throws SQLException {
        try (Connection conexion = Conexion.abrir();
                CallableStatement sentencia = conexion.prepareCall(
                        "{call contar_jugadores(?, ?)}")) {
            sentencia.setInt(1, clubId);
            sentencia.registerOutParameter(2, Types.INTEGER);
            sentencia.execute();
            return sentencia.getInt(2);
        }
    }

    public BigDecimal obtenerPresupuesto(int clubId) throws SQLException {
        try (Connection conexion = Conexion.abrir();
                PreparedStatement sentencia = conexion.prepareStatement(
                        "SELECT presupuesto FROM club WHERE id = ?")) {
            sentencia.setInt(1, clubId);
            try (ResultSet filas = sentencia.executeQuery()) {
                if (filas.next())
                    return filas.getBigDecimal(1);
                throw new SQLException("No existe el club " + clubId);
            }
        }
    }

    public void deshacerUltimoMovimiento(long idMovimiento) throws SQLException {
        try (Connection conexion = Conexion.abrir()) {
            // Desactiva el autocommit para agrupar varias sentencias de una sola vez
            conexion.setAutoCommit(false);
            try {
                int origenId;
                int destinoId;
                BigDecimal importe;
                // for update bloquea la fila
                String leer = "SELECT club_origen_id, club_destino_id, importe FROM movimiento WHERE id = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(leer)) {
                    // asigna el valor del primer ? en la solicitud sql a idMovimiento
                    sentencia.setLong(1, idMovimiento);
                    try (ResultSet filas = sentencia.executeQuery()) {
                        if (!filas.next()) {
                            throw new SQLException("No existe el movimiento" + idMovimiento);
                        }
                        origenId = filas.getInt(1);
                        destinoId = filas.getInt(2);
                        importe = filas.getBigDecimal(3);
                    }
                }
                try (PreparedStatement sentencia = conexion.prepareStatement(
                        "UPDATE club SET presupuesto = presupuesto - ? WHERE id = ? AND presupuesto >= ?")) {
                    sentencia.setBigDecimal(1, importe);
                    sentencia.setInt(2, destinoId);
                    sentencia.setBigDecimal(3, importe);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia = conexion
                        .prepareStatement("UPDATE club SET presupuesto = presupuesto + ? WHERE id = ?")) {
                    sentencia.setBigDecimal(1, importe);
                    sentencia.setInt(2, origenId);
                    sentencia.executeUpdate();
                }

                try (PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM movimiento WHERE id = ?")) {
                    sentencia.setLong(1, idMovimiento);
                    sentencia.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw e;
            }
        }
    }

    // R02.3: COALESCE evita devolver null cuando no existen clubes.
    public BigDecimal presupuestoTotalPorCiudad(String ciudad) throws SQLException {
        try (Connection con = Conexion.abrir();
                PreparedStatement st = con.prepareStatement(
                        "SELECT COALESCE(SUM(presupuesto), 0) FROM club WHERE ciudad = ?")) {
            st.setString(1, ciudad);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();

                if (rs.getBigDecimal(1) == null) {
                    return BigDecimal.ZERO;
                }

                return rs.getBigDecimal(1);
            }
        }
    }

    // R02.4: el primer parámetro es IN y el segundo OUT.
    public int contarClubesCiudad(String ciudad) throws SQLException {
        try (Connection con = Conexion.abrir();
                CallableStatement st = con.prepareCall("{call contar_clubes_ciudad(?, ?)}")) {
            st.setString(1, ciudad);
            st.registerOutParameter(2, Types.INTEGER);
            st.execute();
            return st.getInt(2);
        }
    }

    // R02.5: falla deliberadamente entre el UPDATE válido y commit.
    public void probarRollback(int clubId) throws SQLException {
        try (Connection con = Conexion.abrir()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement st = con.prepareStatement(
                        "UPDATE club SET presupuesto = presupuesto + 0.01 WHERE id = ?")) {
                    st.setInt(1, clubId);
                    if (st.executeUpdate() != 1)
                        throw new SQLException("Club inexistente en la prueba");
                }
                throw new SQLException("Fallo provocado ANTES de commit");
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException error) {
                    e.addSuppressed(error);
                }
                throw e;
            }
        }
    }

public long ficharJugador(int jugadorId, BigDecimal coste) throws SQLException {
        if (coste == null || coste.signum() <= 0 ||
                coste.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Coste positivo con dos decimales como máximo");
        }
        try (Connection con = Conexion.abrir()) {
            con.setAutoCommit(false);
            try {
                int clubId;
                try (PreparedStatement st = con.prepareStatement(
                        "SELECT club_id FROM jugador WHERE id = ?")) {
                    st.setInt(1, jugadorId);
                    try (ResultSet rs = st.executeQuery()) {
                        if (!rs.next())
                            throw new SQLException("No existe ese jugador");
                        clubId = rs.getInt(1);
                    }
                }
                try (PreparedStatement st = con.prepareStatement(
                        "UPDATE club SET presupuesto = presupuesto - ? " +
                                "WHERE id = ? AND presupuesto >= ?")) {
                    st.setBigDecimal(1, coste);
                    st.setInt(2, clubId);
                    st.setBigDecimal(3, coste);
                    if (st.executeUpdate() != 1)
                        throw new SQLException("Presupuesto insuficiente o club inexistente");
                }
                long fichaId;
                try (PreparedStatement st = con.prepareStatement(
                        "INSERT INTO fichaje(jugador_id, club_id, coste) VALUES (?, ?, ?)",
                        st.RETURN_GENERATED_KEYS)) {
                    st.setInt(1, jugadorId);
                    st.setInt(2, clubId);
                    st.setBigDecimal(3, coste);
                    if (st.executeUpdate() != 1)
                        throw new SQLException("No se creó fichaje");
                    try (ResultSet rs = st.getGeneratedKeys()) {
                        if (!rs.next())
                            throw new SQLException("Faltan claves generadas");
                        fichaId = rs.getLong(1);
                    }
                }                
                con.commit();
                return fichaId;
            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException error) {
                    e.addSuppressed(error);
                }
                throw e;
            }
        }
    }

    private static void rollback(Connection conexion, Exception causa) {
        try {
            conexion.rollback();
        } catch (SQLException errorRollback) {
            causa.addSuppressed(errorRollback);
        }
    }
}