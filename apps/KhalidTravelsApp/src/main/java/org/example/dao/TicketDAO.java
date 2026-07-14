package org.example.dao;

import org.example.model.Party;
import org.example.model.Ticket;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {

    private final PartyDAO partyDAO = new PartyDAO();

    public int save(Ticket ticket) throws SQLException {
        String sql = "INSERT INTO ticket (service_type, passenger_name, sector, exo_number, ticket_date, vendor_id, customer_id, purchase_price, sale_price, profit) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, ticket.getServiceType().name());
            stmt.setString(2, ticket.getPassengerName());
            stmt.setString(3, ticket.getSector());
            stmt.setString(4, ticket.getExoNumber());
            stmt.setDate(5, Date.valueOf(ticket.getTicketDate()));
            stmt.setInt(6, ticket.getVendor().getPartyId());
            stmt.setInt(7, ticket.getCustomer().getPartyId());
            stmt.setBigDecimal(8, ticket.getPurchasePrice());
            stmt.setBigDecimal(9, ticket.getSalePrice());
            stmt.setBigDecimal(10, ticket.getProfit());
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int newId = keys.getInt(1);
                    ticket.setTicketId(newId);
                    return newId;
                }
            }
        }
        return -1;
    }

    public List<Ticket> findAll() throws SQLException {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM ticket ORDER BY ticket_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                tickets.add(mapRow(rs));
            }
        }
        return tickets;
    }

    public Ticket findById(int ticketId) throws SQLException {
        String sql = "SELECT * FROM ticket WHERE ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void delete(int ticketId) throws SQLException {
        String sql = "DELETE FROM ticket WHERE ticket_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            stmt.executeUpdate();
        }
    }

    private Ticket mapRow(ResultSet rs) throws SQLException {
        Party vendor = partyDAO.findById(rs.getInt("vendor_id"));
        Party customer = partyDAO.findById(rs.getInt("customer_id"));

        return new Ticket(
                rs.getInt("ticket_id"),
                Ticket.ServiceType.valueOf(rs.getString("service_type")),
                rs.getString("passenger_name"),
                rs.getString("sector"),
                rs.getString("exo_number"),
                rs.getDate("ticket_date").toLocalDate(),
                vendor,
                customer,
                rs.getBigDecimal("purchase_price"),
                rs.getBigDecimal("sale_price"),
                rs.getBigDecimal("profit")
        );
    }
}