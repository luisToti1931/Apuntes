package es.curso.ad.t02;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import es.curso.ad.t01.Conexion;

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
                String leer = "SELECT club_origen_id, club_destino_id, importe FROM movimiento WHERE id = ? FOR UPDATE";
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
                // invertir, el destino devuelve el importe y el origen lo recupera
                descontar(conexion, destinoId, importe,
                        "Saldo insuficiente en el club destino para revertir el movimiento");
                abonar(conexion, origenId, importe, "El club origen ya no existe");

                try (PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM movimiento WHERE id = ?")) {
                    sentencia.setLong(1, idMovimiento);
                    if (sentencia.executeUpdate() != 1) {
                        throw new SQLException("No se pudo borrar el movimiento " + idMovimiento);
                    }
                }
                conexion.commit();
            } catch (SQLException | RuntimeException e) {
                rollback(conexion, e);
                throw e;
            }
        }
    }

    private static void descontar(Connection conexion, int clubId, BigDecimal importe,
            String mensaje) throws SQLException {
        String sql = "UPDATE club SET presupuesto = presupuesto - ? " +
                "WHERE id = ? AND presupuesto >= ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setBigDecimal(1, importe);
            sentencia.setInt(2, clubId);
            sentencia.setBigDecimal(3, importe);
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(mensaje);
            }
        }
    }

    private static void abonar(Connection conexion, int clubId, BigDecimal importe,
            String mensaje) throws SQLException {
        String sql = "UPDATE club SET presupuesto = presupuesto + ? WHERE id = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setBigDecimal(1, importe);
            sentencia.setInt(2, clubId);
            if (sentencia.executeUpdate() != 1) {
                throw new SQLException(mensaje);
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