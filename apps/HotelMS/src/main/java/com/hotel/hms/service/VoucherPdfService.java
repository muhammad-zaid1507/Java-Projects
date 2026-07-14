package com.hotel.hms.service;

import com.hotel.hms.entity.Booking;
import com.hotel.hms.entity.Customer;
import com.hotel.hms.entity.LedgerEntry;
import jakarta.annotation.PostConstruct;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document.OutputSettings;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.xhtmlrenderer.pdf.ITextRenderer;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

@Service
public class VoucherPdfService {

    private final SpringTemplateEngine templateEngine;
    private String logoBase64 = "";

    @Value("${hotel.company:Arwa Travels}")
    private String hotelCompany;

    @Value("${hotel.name:Gulnar Taiba Hotel}")
    private String hotelName;

    @Value("${hotel.tagline:}")
    private String hotelTagline;

    @Value("${hotel.address:Al Markaziyah, Madinah, Saudi Arabia}")
    private String hotelAddress;

    @Value("${hotel.phone:}")
    private String hotelPhone;

    @Value("${hotel.phone2:}")
    private String hotelPhone2;

    @Value("${hotel.email:}")
    private String hotelEmail;

    @Value("${hotel.cr:}")
    private String hotelCr;

    public VoucherPdfService(SpringTemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    @PostConstruct
    public void init() {
        try (InputStream is = getClass().getResourceAsStream("/static/img/voucher-logo.png")) {
            if (is != null) {
                byte[] bytes = is.readAllBytes();
                logoBase64 = "data:image/png;base64," + Base64.getEncoder().encodeToString(bytes);
            }
        } catch (Exception ignored) {}
    }

    public byte[] generate(Booking booking) throws Exception {
        Context ctx = buildContext(booking);
        String html = templateEngine.process("voucher/voucher-pdf", ctx);

        org.jsoup.nodes.Document doc = Jsoup.parse(html);
        doc.outputSettings().syntax(OutputSettings.Syntax.xml);
        String xhtml = doc.html();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ITextRenderer renderer = new ITextRenderer();
        renderer.setDocumentFromString(xhtml);
        renderer.layout();
        renderer.createPDF(baos);
        baos.close();
        return baos.toByteArray();
    }

    public Context buildContext(Booking booking) {
        Context ctx = new Context();
        ctx.setVariable("booking", booking);
        ctx.setVariable("hotelCompany", hotelCompany);
        ctx.setVariable("hotelName", hotelName);
        ctx.setVariable("hotelTagline", hotelTagline);
        ctx.setVariable("hotelAddress", hotelAddress);
        ctx.setVariable("hotelPhone", hotelPhone);
        ctx.setVariable("hotelPhone2", hotelPhone2);
        ctx.setVariable("hotelEmail", hotelEmail);
        ctx.setVariable("hotelCr", hotelCr);
        ctx.setVariable("logoBase64", logoBase64);
        return ctx;
    }

    /** Render any Thymeleaf template to PDF bytes. ctx must already be populated. */
    public byte[] renderPdf(String templateName, Context ctx) throws Exception {
        String html = templateEngine.process(templateName, ctx);
        org.jsoup.nodes.Document doc = Jsoup.parse(html);
        doc.outputSettings().syntax(OutputSettings.Syntax.xml);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ITextRenderer renderer = new ITextRenderer();
        renderer.setDocumentFromString(doc.html());
        renderer.layout();
        renderer.createPDF(baos);
        baos.close();
        return baos.toByteArray();
    }

    public byte[] generateReceipt(LedgerEntry entry) throws Exception {
        Context ctx = hotelCtx();
        ctx.setVariable("entry", entry);
        ctx.setVariable("customer", entry.getCustomer());
        return renderPdf("voucher/receipt", ctx);
    }

    public byte[] generateStatement(Customer customer, List<LedgerEntry> entries) throws Exception {
        Context ctx = hotelCtx();
        ctx.setVariable("customer", customer);
        ctx.setVariable("entries", entries);
        return renderPdf("voucher/statement", ctx);
    }

    private Context hotelCtx() {
        Context ctx = new Context();
        ctx.setVariable("hotelCompany", hotelCompany);
        ctx.setVariable("hotelName", hotelName);
        ctx.setVariable("hotelTagline", hotelTagline);
        ctx.setVariable("hotelAddress", hotelAddress);
        ctx.setVariable("hotelPhone", hotelPhone);
        ctx.setVariable("hotelPhone2", hotelPhone2);
        ctx.setVariable("hotelEmail", hotelEmail);
        ctx.setVariable("logoBase64", logoBase64);
        return ctx;
    }
}
