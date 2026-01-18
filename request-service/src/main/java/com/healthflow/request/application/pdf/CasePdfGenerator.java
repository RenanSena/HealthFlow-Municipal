package com.healthflow.request.application.pdf;

import com.healthflow.request.api.dto.AuditEventDto;
import com.healthflow.request.api.dto.CitizenResponseDto;
import com.healthflow.request.api.dto.HealthRequestDetailsDto;
import com.healthflow.request.api.dto.HealthRequestResponseDto;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Service;

@Service
public class CasePdfGenerator {

  private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
  private static final Font SECTION_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.DARK_GRAY);
  private static final Font LABEL_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.DARK_GRAY);
  private static final Font VALUE_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
  private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
  private static final Font CELL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
  private static final Font SMALL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.GRAY);

  private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
      .withZone(ZoneId.systemDefault());

  public byte[] generate(HealthRequestDetailsDto details, String generatedBy, Instant generatedAt) {
    try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
      Document document = new Document(PageSize.A4, 36, 36, 36, 36);
      PdfWriter.getInstance(document, baos);
      document.open();

      addHeader(document, details.request().id().toString());
      addRequestInfo(document, details.request());
      addCitizenInfo(document, details.citizen());
      addAuditTrail(document, details);
      addFooter(document, generatedBy, generatedAt);

      document.close();
      return baos.toByteArray();
    } catch (Exception e) {
      throw new RuntimeException("Failed to generate case PDF", e);
    }
  }

  private void addHeader(Document document, String requestId) throws DocumentException {
    Paragraph title = new Paragraph("HealthFlow Municipal", TITLE_FONT);
    title.setAlignment(Element.ALIGN_CENTER);
    document.add(title);

    Paragraph subtitle = new Paragraph("Case Report - " + requestId.substring(0, 8), SECTION_FONT);
    subtitle.setAlignment(Element.ALIGN_CENTER);
    subtitle.setSpacingAfter(20);
    document.add(subtitle);
  }

  private void addRequestInfo(Document document, HealthRequestResponseDto request) throws DocumentException {
    Paragraph section = new Paragraph("Request Information", SECTION_FONT);
    section.setSpacingBefore(10);
    section.setSpacingAfter(10);
    document.add(section);

    PdfPTable table = new PdfPTable(2);
    table.setWidthPercentage(100);
    table.setWidths(new float[]{1, 2});

    addInfoRow(table, "ID", request.id().toString());
    addInfoRow(table, "Type", request.requestType().name());
    addInfoRow(table, "Priority", request.priority().name());
    addInfoRow(table, "Status", request.status().name());
    addInfoRow(table, "Channel", request.channel().name());
    addInfoRow(table, "Created At", formatInstant(request.createdAt()));
    addInfoRow(table, "Due At", request.dueAt() != null ? formatInstant(request.dueAt()) : "N/A");
    addInfoRow(table, "SLA Breached", request.slaBreached() ? "YES" : "NO");

    document.add(table);
  }

  private void addCitizenInfo(Document document, CitizenResponseDto citizen) throws DocumentException {
    Paragraph section = new Paragraph("Citizen Information", SECTION_FONT);
    section.setSpacingBefore(20);
    section.setSpacingAfter(10);
    document.add(section);

    PdfPTable table = new PdfPTable(2);
    table.setWidthPercentage(100);
    table.setWidths(new float[]{1, 2});

    addInfoRow(table, "Full Name", citizen.fullName());
    addInfoRow(table, "National ID", citizen.nationalId() != null ? citizen.nationalId() : "N/A");
    addInfoRow(table, "Birth Date", citizen.birthDate() != null ? citizen.birthDate().toString() : "N/A");
    addInfoRow(table, "Phone", citizen.phone() != null ? citizen.phone() : "N/A");
    addInfoRow(table, "Email", citizen.email() != null ? citizen.email() : "N/A");
    addInfoRow(table, "Address", citizen.address() != null ? citizen.address() : "N/A");

    document.add(table);
  }

  private void addInfoRow(PdfPTable table, String label, String value) {
    PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL_FONT));
    labelCell.setBorder(PdfPCell.NO_BORDER);
    labelCell.setPadding(5);
    labelCell.setBackgroundColor(new Color(245, 245, 245));
    table.addCell(labelCell);

    PdfPCell valueCell = new PdfPCell(new Phrase(value, VALUE_FONT));
    valueCell.setBorder(PdfPCell.NO_BORDER);
    valueCell.setPadding(5);
    table.addCell(valueCell);
  }

  private void addAuditTrail(Document document, HealthRequestDetailsDto details) throws DocumentException {
    Paragraph section = new Paragraph("Audit Trail", SECTION_FONT);
    section.setSpacingBefore(20);
    section.setSpacingAfter(10);
    document.add(section);

    if (details.auditTrail().isEmpty()) {
      document.add(new Paragraph("No audit events recorded.", VALUE_FONT));
      return;
    }

    PdfPTable table = new PdfPTable(4);
    table.setWidthPercentage(100);
    table.setWidths(new float[]{2, 2, 2, 3});

    addTableHeader(table, "Timestamp");
    addTableHeader(table, "Event Type");
    addTableHeader(table, "Actor");
    addTableHeader(table, "Details");

    for (AuditEventDto event : details.auditTrail()) {
      addTableCell(table, formatInstant(event.createdAt()));
      addTableCell(table, event.eventType().name());
      addTableCell(table, event.actorUsername() != null ? event.actorUsername() : event.actorType().name());
      addTableCell(table, truncatePayload(event.payloadJson()));
    }

    document.add(table);
  }

  private void addTableHeader(PdfPTable table, String text) {
    PdfPCell cell = new PdfPCell(new Phrase(text, HEADER_FONT));
    cell.setBackgroundColor(new Color(66, 66, 66));
    cell.setPadding(6);
    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
    table.addCell(cell);
  }

  private void addTableCell(PdfPTable table, String text) {
    PdfPCell cell = new PdfPCell(new Phrase(text, CELL_FONT));
    cell.setPadding(5);
    table.addCell(cell);
  }

  private String truncatePayload(String payload) {
    if (payload == null) return "";
    if (payload.length() > 50) {
      return payload.substring(0, 47) + "...";
    }
    return payload;
  }

  private void addFooter(Document document, String generatedBy, Instant generatedAt) throws DocumentException {
    Paragraph footer = new Paragraph();
    footer.setSpacingBefore(30);
    footer.add(new Phrase("Generated by: " + generatedBy + " | ", SMALL_FONT));
    footer.add(new Phrase("Generated at: " + formatInstant(generatedAt), SMALL_FONT));
    footer.setAlignment(Element.ALIGN_CENTER);
    document.add(footer);
  }

  private String formatInstant(Instant instant) {
    if (instant == null) return "N/A";
    return DATE_FORMAT.format(instant);
  }
}
