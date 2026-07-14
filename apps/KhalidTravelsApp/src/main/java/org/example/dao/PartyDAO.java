package org.example.dao;

import org.example.model.Party;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PartyDAO {

    // Insert a new party, returns the generated partyId
    public int save(Party party) throws SQLException {
        String sql = "INSERT INTO party (name, contact, payable_balance, receivable_balance) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, party.getName());
            stmt.setString(2, party.getContact());
            stmt.setBigDecimal(3, party.getPayableBalance());
            stmt.setBigDecimal(4, party.getReceivableBalance());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    party.setPartyId(newId);
                    return newId;
                }
            }
        }
        return -1;
    }

    // Get one party by id
    public Party findById(int partyId) throws SQLException {
        String sql = "SELECT * FROM party WHERE party_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, partyId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // Get all parties
    public List<Party> findAll() throws SQLException {
        List<Party> parties = new ArrayList<>();
        String sql = "SELECT * FROM party ORDER BY name";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                parties.add(mapRow(rs));
            }
        }
        return parties;
    }

    // Update an existing party's balances (most common update we'll do)
    public void updateBalances(int partyId, BigDecimal newPayable, BigDecimal newReceivable) throws SQLException {
        String sql = "UPDATE party SET payable_balance = ?, receivable_balance = ? WHERE party_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBigDecimal(1, newPayable);
            stmt.setBigDecimal(2, newReceivable);
            stmt.setInt(3, partyId);
            stmt.executeUpdate();
        }
    }

    // Helper: convert one database row into a Party object
    private Party mapRow(ResultSet rs) throws SQLException {
        return new Party(
                rs.getInt("party_id"),
                rs.getString("name"),
                rs.getString("contact"),
                rs.getBigDecimal("payable_balance"),
                rs.getBigDecimal("receivable_balance")
        );
    }
}