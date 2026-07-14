package org.example.dao;

import org.example.model.Party;
import org.example.model.Payment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private final PartyDAO partyDAO = new PartyDAO();

    // Insert a new payment, returns the generated paymentId
    public int save(Payment payment) throws SQLException {
        String sql = "INSERT INTO payment (party_id, payment_date, amount, direction) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, payment.getParty().getPartyId());
            stmt.setDate(2, Date.valueOf(payment.getPaymentDate()));
            stmt.setBigDecimal(3, payment.getAmount());
            stmt.setString(4, payment.getDirection().name());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    payment.setPaymentId(newId);
                    return newId;
                }
            }
        }
        return -1;
    }

    // Get all payments for one specific party (useful for showing their history)
    public List<Payment> findByParty(int partyId) throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payment WHERE party_id = ? ORDER BY payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, partyId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapRow(rs));
                }
            }
        }
        return payments;
    }

    // Get all payments (e.g. for a full report)
    public List<Payment> findAll() throws SQLException {
        List<Payment> payments = new ArrayList<>();
        String sql = "SELECT * FROM payment ORDER BY payment_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                payments.add(mapRow(rs));
            }
        }
        return payments;
    }
    public void delete(int paymentId) throws SQLException {
        String sql = "DELETE FROM payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            stmt.executeUpdate();
        }
    }

    public Payment findById(int paymentId) throws SQLException {
        String sql = "SELECT * FROM payment WHERE payment_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, paymentId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Party party = partyDAO.findById(rs.getInt("party_id"));
        return new Payment(
                rs.getInt("payment_id"),
                party,
                rs.getDate("payment_date").toLocalDate(),
                rs.getBigDecimal("amount"),
                Payment.Direction.valueOf(rs.getString("direction"))
        );
    }
}