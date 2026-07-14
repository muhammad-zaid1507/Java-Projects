package com.travelpro.booking;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.travelpro.common.exception.ResourceNotFoundException;
import com.travelpro.customer.CustomerRepository;
import com.travelpro.supplier.SupplierRepository;
import com.travelpro.tenant.TenantContext;
import com.travelpro.tenant.TenantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Generates a printable voucher/invoice PDF for a booking. */
@Service
public class VoucherPdfService {

    private static final Color BRAND = new Color(37, 99, 235);
    private static final Color LIGHT = new Color(241, 245, 249);

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final SupplierRepository supplierRepository;
    private final TenantRepository tenantRepository;

    public VoucherPdfService(BookingRepository bookingRepository,
                             CustomerRepository customerRepository,
                             SupplierRepository supplierRepository,
                             TenantRepository tenantRepository) {
        this.bookingRepository = bookingRepository;
        this.customerRepository = customerRepository;
        this.supplierRepository = supplierRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public byte[] voucher(Long bookingId) {
        Long tenantId = TenantContext.requireTenantId();
        Booking b = bookingRepository.findByIdAndTenantId(bookingId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found: " + bookingId));

        String agencyName = tenantRepository.findById(tenantId)
                .map(t -> t.getName()).orElse("TravelPro Agency");
        String customerName = customerRepository.findByIdAndTenantId(b.getCustomerId(), tenantId)
                .map(c -> c.getName()).orElse("Customer #" + b.getCustomerId());
        String supplierName = b.getSupplierId() != null
                ? supplierRepository.findByIdAndTenantId(b.getSupplierId(), tenantId)
                        .map(s -> s.getName()).orElse("Supplier #" + b.getSupplierId())
                : null;

        try {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfWriter.getInstance(doc, out);
            doc.open();

            // ----- Header -----
            Font agencyFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22, BRAND);
            Paragraph agency = new Paragraph(agencyName, agencyFont);
            doc.add(agency);

            Font subFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.GRAY);
            String docTitle = b.getServiceType() == ServiceType.HOTEL ? "HOTEL VOUCHER"
                    : b.getServiceType() == ServiceType.VISA ? "VISA VOUCHER" : "TICKET VOUCHER / INVOICE";
            doc.add(new Paragraph(docTitle, subFont));
            doc.add(new Paragraph(" "));

            // ----- Meta table (reference / date / status / customer) -----
            PdfPTable meta = new PdfPTable(2);
            meta.setWidthPercentage(100);
            meta.setWidths(new int[]{1, 1});
            metaCell(meta, "Reference", b.getReference());
            metaCell(meta, "Date", String.valueOf(b.getBookingDate()));
            metaCell(meta, "Status", b.getStatus().name());
            metaCell(meta, "Bill To", customerName);
            doc.add(meta);
            doc.add(new Paragraph(" "));

            // ----- Details -----
            doc.add(sectionTitle("Details"));
            PdfPTable details = new PdfPTable(2);
            details.setWidthPercentage(100);
            details.setWidths(new int[]{1, 2});
            for (String[] kv : detailRows(b, customerName, supplierName)) {
                labelValue(details, kv[0], kv[1]);
            }
            doc.add(details);
            doc.add(new Paragraph(" "));

            // ----- Amount -----
            PdfPTable amount = new PdfPTable(2);
            amount.setWidthPercentage(50);
            amount.setHorizontalAlignment(Element.ALIGN_RIGHT);
            amount.setWidths(new int[]{1, 1});
            Font amtLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font amtValue = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BRAND);
            PdfPCell l = new PdfPCell(new Phrase("Total Payable", amtLabel));
            l.setBorder(0); l.setPadding(6);
            PdfPCell v = new PdfPCell(new Phrase(b.getCurrency() + " " + fmt(b.getSaleAmount()), amtValue));
            v.setBorder(0); v.setPadding(6); v.setHorizontalAlignment(Element.ALIGN_RIGHT);
            amount.addCell(l);
            amount.addCell(v);
            doc.add(amount);

            doc.add(new Paragraph(" "));
            Font footer = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);
            doc.add(new Paragraph("Generated by " + agencyName + " via TravelPro. Thank you for your business.", footer));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to build voucher PDF", e);
        }
    }

    private List<String[]> detailRows(Booking b, String customerName, String supplierName) {
        List<String[]> rows = new ArrayList<>();
        if (b instanceof Ticket t) {
            add(rows, "Passenger", t.getPassengerName());
            add(rows, "Airline", t.getAirline());
            add(rows, "PNR", t.getPnr());
            add(rows, "Ticket #", t.getTicketNumber());
            add(rows, "Sector", t.getSector() != null ? t.getSector() : sector(t.getOrigin(), t.getDestination()));
            // C/O = the linked Customer; Issue From = the linked Supplier (not free text).
            add(rows, "C/O", customerName);
            add(rows, "Issue From", supplierName);
            add(rows, "EXO#", t.getExoNumber());
            add(rows, "Travel Date", str(t.getTravelDate()));
            add(rows, "Return Date", str(t.getReturnDate()));
        } else if (b instanceof Visa vi) {
            add(rows, "Applicant", vi.getApplicantName());
            add(rows, "Passport #", vi.getPassportNumber());
            add(rows, "Country", vi.getCountry());
            add(rows, "Visa Type", vi.getVisaType());
            add(rows, "Application Status", vi.getApplicationStatus());
            add(rows, "Applied On", str(vi.getApplicationDate()));
            add(rows, "Expiry", str(vi.getExpiryDate()));
        } else if (b instanceof HotelBooking h) {
            add(rows, "Guest", h.getGuestName());
            add(rows, "Hotel", h.getHotelName());
            add(rows, "City", h.getCity());
            add(rows, "Room Type", h.getRoomType());
            add(rows, "Rooms", str(h.getRooms()));
            add(rows, "Nights", str(h.getNights()));
            add(rows, "Check-in", str(h.getCheckInDate()));
            add(rows, "Check-out", str(h.getCheckOutDate()));
        }
        if (rows.isEmpty()) {
            rows.add(new String[]{"Note", "No additional details"});
        }
        return rows;
    }

    private void add(List<String[]> rows, String label, String value) {
        if (value != null && !value.isBlank()) {
            rows.add(new String[]{label, value});
        }
    }

    private void metaCell(PdfPTable table, String label, String value) {
        Font lf = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY);
        Font vf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        PdfPCell cell = new PdfPCell();
        cell.setBorderColor(new Color(226, 232, 240));
        cell.setPadding(8);
        cell.addElement(new Paragraph(label.toUpperCase(), lf));
        cell.addElement(new Paragraph(value, vf));
        table.addCell(cell);
    }

    private void labelValue(PdfPTable table, String label, String value) {
        Font lf = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font vf = FontFactory.getFont(FontFactory.HELVETICA, 10);
        PdfPCell lc = new PdfPCell(new Phrase(label, lf));
        lc.setBackgroundColor(LIGHT);
        lc.setPadding(6);
        lc.setBorderColor(new Color(226, 232, 240));
        PdfPCell vc = new PdfPCell(new Phrase(value, vf));
        vc.setPadding(6);
        vc.setBorderColor(new Color(226, 232, 240));
        table.addCell(lc);
        table.addCell(vc);
    }

    private Paragraph sectionTitle(String text) {
        return new Paragraph(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, BRAND));
    }

    private String sector(String o, String d) {
        if (o == null && d == null) return null;
        return (o == null ? "?" : o) + " -> " + (d == null ? "?" : d);
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private String fmt(BigDecimal v) {
        return (v != null ? v : BigDecimal.ZERO).toPlainString();
    }
}
