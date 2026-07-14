package org.example.dao;

import org.example.model.LedgerEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LedgerDAO {

    /**
     * Returns a chronological list of all transactions for a given party —
     * both ticket charges and payments — with a running balance.
     *
     * For a CUSTOMER: debit = sale price (what they owe us), credit = payment IN
     * For a VENDOR:   debit = purchase price (what we owe them), credit = payment OUT
     */
    public List<LedgerEntry> getLedgerEntries(int partyId) throws SQLException {
        String sql =
                "SELECT * FROM (" +
                        "  SELECT ticket_date AS entry_date, " +
                        "         CONCAT('Ticket: ', passenger_name, ' (', sector, ')') AS description, " +
                        "         CASE WHEN vendor_id = ? THEN purchase_price ELSE sale_price END AS debit, " +
                        "         0 AS credit " +
                        "  FROM ticket " +
                        "  WHERE vendor_id = ? OR customer_id = ? " +
                        "  UNION ALL " +
                        "  SELECT payment_date AS entry_date, " +
                        "         'Payment' AS description, " +
                        "         0 AS debit, " +
                        "         amount AS credit " +
                        "  FROM payment " +
                        "  WHERE party_id = ? " +
                        ") AS combined " +
                        "ORDER BY entry_date ASC";

        List<LedgerEntry> entries = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, partyId);
            stmt.setInt(2, partyId);
            stmt.setInt(3, partyId);
            stmt.setInt(4, partyId);

            try (ResultSet rs = stmt.executeQuery()) {
                java.math.BigDecimal runningBalance = java.math.BigDecimal.ZERO;
                while (rs.next()) {
                    java.math.BigDecimal debit = rs.getBigDecimal("debit");
                    java.math.BigDecimal credit = rs.getBigDecimal("credit");
                    runningBalance = runningBalance.add(debit).subtract(credit);

                    entries.add(new LedgerEntry(
                            rs.getDate("entry_date").toLocalDate(),
                            rs.getString("description"),
                            debit,
                            credit,
                            runningBalance
                    ));
                }
            }
        }
        return entries;
    }
}