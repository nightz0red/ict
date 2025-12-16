package com.example.moneytransfer.repository;

import com.example.moneytransfer.model.MoneyTransfer;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresMoneyTransferRepository implements MoneyTransferRepository {
    private final Connection conn;

    public PostgresMoneyTransferRepository(Connection conn) {
        this.conn = conn;
    }

    @Override
    public MoneyTransfer create(MoneyTransfer t) {
        if (t.getTransferDate() == null) t.setTransferDate(LocalDateTime.now());

        String sql = """
            INSERT INTO money_transfer (sender_account, receiver_account, amount, status, transfer_date)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id, transfer_date
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getSenderAccount());
            ps.setString(2, t.getReceiverAccount());
            ps.setDouble(3, t.getAmount());
            ps.setString(4, t.getStatus());
            ps.setTimestamp(5, Timestamp.valueOf(t.getTransferDate()));

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                t.setId(rs.getInt("id"));
                t.setTransferDate(rs.getTimestamp("transfer_date").toLocalDateTime());
            }
            return t;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL create error", e);
        }
    }

    @Override
    public Optional<MoneyTransfer> findById(int id) {
        String sql = "SELECT * FROM money_transfer WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
            return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL findById error", e);
        }
    }

    @Override
    public List<MoneyTransfer> findAll() {
        List<MoneyTransfer> list = new ArrayList<>();
        String sql = "SELECT * FROM money_transfer ORDER BY id";
        try (Statement st = conn.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(map(rs));
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL findAll error", e);
        }
    }

    @Override
    public MoneyTransfer update(MoneyTransfer t) {
        if (t.getId() == null) throw new IllegalArgumentException("update: transfer.id is null");

        String sql = """
            UPDATE money_transfer
            SET sender_account = ?, receiver_account = ?, amount = ?, status = ?
            WHERE id = ?
            RETURNING transfer_date
        """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getSenderAccount());
            ps.setString(2, t.getReceiverAccount());
            ps.setDouble(3, t.getAmount());
            ps.setString(4, t.getStatus());
            ps.setInt(5, t.getId());

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                t.setTransferDate(rs.getTimestamp("transfer_date").toLocalDateTime());
            }
            return t;
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL update error", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM money_transfer WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("PostgreSQL delete error", e);
        }
    }

    private MoneyTransfer map(ResultSet rs) throws SQLException {
        return new MoneyTransfer(
                rs.getInt("id"),
                rs.getString("sender_account"),
                rs.getString("receiver_account"),
                rs.getDouble("amount"),
                rs.getString("status"),
                rs.getTimestamp("transfer_date").toLocalDateTime()
        );
    }
}
