package org.example.service;

import org.example.dao.PartyDAO;
import org.example.dao.TicketDAO;
import org.example.model.Party;
import org.example.model.Ticket;

import java.sql.SQLException;

public class TicketService {

    private final TicketDAO ticketDAO = new TicketDAO();
    private final PartyDAO partyDAO = new PartyDAO();

    public int createTicket(Ticket ticket) throws SQLException {
        int ticketId = ticketDAO.save(ticket);

        Party vendor = ticket.getVendor();
        vendor.setPayableBalance(vendor.getPayableBalance().add(ticket.getPurchasePrice()));
        partyDAO.updateBalances(vendor.getPartyId(), vendor.getPayableBalance(), vendor.getReceivableBalance());

        Party customer = ticket.getCustomer();
        customer.setReceivableBalance(customer.getReceivableBalance().add(ticket.getSalePrice()));
        partyDAO.updateBalances(customer.getPartyId(), customer.getPayableBalance(), customer.getReceivableBalance());

        return ticketId;
    }

    /**
     * Deletes a ticket AND reverses its effect on vendor/customer balances,
     * so deleting never leaves balances incorrect.
     */
    public void deleteTicket(int ticketId) throws SQLException {
        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null) return;

        // Reverse vendor payable
        Party vendor = partyDAO.findById(ticket.getVendor().getPartyId());
        vendor.setPayableBalance(vendor.getPayableBalance().subtract(ticket.getPurchasePrice()));
        partyDAO.updateBalances(vendor.getPartyId(), vendor.getPayableBalance(), vendor.getReceivableBalance());

        // Reverse customer receivable
        Party customer = partyDAO.findById(ticket.getCustomer().getPartyId());
        customer.setReceivableBalance(customer.getReceivableBalance().subtract(ticket.getSalePrice()));
        partyDAO.updateBalances(customer.getPartyId(), customer.getPayableBalance(), customer.getReceivableBalance());

        ticketDAO.delete(ticketId);
    }
}