package com.atmsystem.services;

import com.atmsystem.db.DatabaseConnection;
import com.atmsystem.models.Transaction;
import com.atmsystem.models.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionService {

    // Registrar transacción simple
    public static void registerTransaction(User user, String type, double amount) {
        Integer userId = UserService.getUserIdByUsername(user.getUsername());
        if (userId == null) return;

        String sql = "INSERT INTO transactions (user_id, type, amount) VALUES (?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, type);
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));
            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Obtener historial
    public static List<Transaction> getTransactions(User user) {
        List<Transaction> list = new ArrayList<>();
        Integer userId = UserService.getUserIdByUsername(user.getUsername());
        if (userId == null) return list;

        String sql = "SELECT type, amount, date FROM transactions WHERE user_id = ? ORDER BY date DESC";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Transaction t = new Transaction(
                            rs.getString("type"),
                            rs.getBigDecimal("amount").doubleValue()
                    );
                    // Ajusta la fecha del objeto (opcional: tu modelo crea Date ahora mismo)
                    // Si quieres la fecha exacta de DB, podrías extender el modelo para setDate(...)
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Depósito (transacción atómica)
    public static boolean deposit(User user, double amount) {
        if (amount <= 0) return false;

        String updateSql = "UPDATE users SET balance = balance + ? WHERE username = ?";
        String insertSql = "INSERT INTO transactions (user_id, type, amount) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            // 1) Actualizar saldo
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
                ps.setString(2, user.getUsername());
                if (ps.executeUpdate() != 1) {
                    con.rollback();
                    return false;
                }
            }

            // 2) Insertar transacción
            Integer userId = UserService.getUserIdByUsername(user.getUsername());
            if (userId == null) {
                con.rollback();
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setString(2, "Depósito");
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));
                ps.executeUpdate();
            }

            con.commit();

            // 3) Actualiza el objeto en memoria (para UI)
            user.setBalance(user.getBalance() + amount);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Retiro (con verificación de saldo)
    public static boolean withdraw(User user, double amount) {
        if (amount <= 0) return false;

        String selectSql = "SELECT balance FROM users WHERE username = ? FOR UPDATE";
        String updateSql = "UPDATE users SET balance = balance - ? WHERE username = ?";
        String insertSql = "INSERT INTO transactions (user_id, type, amount) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            // 1) Leer saldo actual con bloqueo
            double current;
            try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                ps.setString(1, user.getUsername());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    current = rs.getBigDecimal("balance").doubleValue();
                }
            }
            if (current < amount) { con.rollback(); return false; }

            // 2) Actualizar saldo
            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
                ps.setString(2, user.getUsername());
                ps.executeUpdate();
            }

            // 3) Insertar transacción
            Integer userId = UserService.getUserIdByUsername(user.getUsername());
            if (userId == null) { con.rollback(); return false; }
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setString(2, "Retiro");
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(-amount));
                ps.executeUpdate();
            }

            con.commit();

            // 4) Actualiza objeto en memoria
            user.setBalance(user.getBalance() - amount);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Transferencia atómica (de 'from' a 'cuenta destino')
    public static boolean transfer(User fromUser, String targetAccountNumber, double amount) {
        if (amount <= 0) return false;

        String selectFrom = "SELECT id, balance FROM users WHERE username = ? FOR UPDATE";
        String selectTo   = "SELECT id FROM users WHERE account_number = ? FOR UPDATE";
        String updateFrom = "UPDATE users SET balance = balance - ? WHERE id = ?";
        String updateTo   = "UPDATE users SET balance = balance + ? WHERE id = ?";
        String insertTx   = "INSERT INTO transactions (user_id, type, amount) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);

            int fromId;
            double fromBalance;

            // 1) Bloquear y leer origen
            try (PreparedStatement ps = con.prepareStatement(selectFrom)) {
                ps.setString(1, fromUser.getUsername());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    fromId = rs.getInt("id");
                    fromBalance = rs.getBigDecimal("balance").doubleValue();
                }
            }
            if (fromBalance < amount) { con.rollback(); return false; }

            // 2) Bloquear y leer destino
            int toId;
            try (PreparedStatement ps = con.prepareStatement(selectTo)) {
                ps.setString(1, targetAccountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) { con.rollback(); return false; }
                    toId = rs.getInt("id");
                }
            }

            // 3) Actualizar saldos
            try (PreparedStatement ps = con.prepareStatement(updateFrom)) {
                ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
                ps.setInt(2, fromId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(updateTo)) {
                ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
                ps.setInt(2, toId);
                ps.executeUpdate();
            }

            // 4) Insertar transacciones para ambos
            try (PreparedStatement ps = con.prepareStatement(insertTx)) {
                // Origen: negativa
                ps.setInt(1, fromId);
                ps.setString(2, "Transferencia a " + targetAccountNumber);
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(-amount));
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(insertTx)) {
                // Destino: positiva
                ps.setInt(1, toId);
                ps.setString(2, "Transferencia de " + fromUser.getAccountNumber());
                ps.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));
                ps.executeUpdate();
            }

            con.commit();

            // 5) Actualizar objeto en memoria (UI)
            fromUser.setBalance(fromUser.getBalance() - amount);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
