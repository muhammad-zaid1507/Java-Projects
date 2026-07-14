package org.example.service;

import org.example.dao.PartyDAO;
import org.example.dao.PaymentDAO;
import org.example.model.Party;
import org.example.model.Payment;

import java.sql.SQLException;

public class PaymentService {

    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final PartyDAO partyDAO = new PartyDAO();

    /**
     * Saves a payment AND automatically adjusts the relevant balance:
     * - IN (customer paid us)  -> receivable balance decreases
     * - OUT (we paid a vendor) -> payable balance decreases
     */
    public int recordPayment(Payment payment) throws SQLException {
        int paymentId = paymentDAO.save(payment);

        Party party = payment.getParty();

        if (payment.getDirection() == Payment.Direction.IN) {
            party.setReceivableBalance(party.getReceivableBalance().subtract(payment.getAmount()));
        } else { // OUT
            party.setPayableBalance(party.getPayableBalance().subtract(payment.getAmount()));
        }

        partyDAO.updateBalances(party.getPartyId(), party.getPayableBalance(), party.getReceivableBalance());

        return paymentId;
    }

    /**
     * Deletes a payment AND reverses its effect on the party's balance.
     */
    public void deletePayment(int paymentId) throws SQLException {
        Payment payment = paymentDAO.findById(paymentId);
        if (payment == null) return;

        Party party = partyDAO.findById(payment.getParty().getPartyId());

        if (payment.getDirection() == Payment.Direction.IN) {
            // reverse: add back what was subtracted
            party.setReceivableBalance(party.getReceivableBalance().add(payment.getAmount()));
        } else {
            party.setPayableBalance(party.getPayableBalance().add(payment.getAmount()));
        }

        partyDAO.updateBalances(party.getPartyId(), party.getPayableBalance(), party.getReceivableBalance());
        paymentDAO.delete(paymentId);
    }
}