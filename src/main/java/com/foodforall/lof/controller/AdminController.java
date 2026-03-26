package com.foodforall.lof.controller;

import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.entity.Donation.DonationStatus;
import com.foodforall.lof.repository.DonationRepository;
import com.foodforall.lof.repository.DonorRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        Map<String, Object> stats = new HashMap<>();
        List<Donation> all = donationRepository.findAll();

        stats.put("totalDonations", all.size());
        stats.put("totalDonors", donorRepository.count());
        stats.put("available", all.stream().filter(d -> d.getStatus() == DonationStatus.AVAILABLE).count());
        stats.put("reserved", all.stream().filter(d -> d.getStatus() == DonationStatus.RESERVED).count());
        stats.put("pickedUp", all.stream().filter(d -> d.getStatus() == DonationStatus.PICKED_UP).count());
        stats.put("cancelled", all.stream().filter(d -> d.getStatus() == DonationStatus.CANCELLED).count());

        Instant weekAgo = Instant.now().minusSeconds(7 * 24 * 3600);
        stats.put("donationsLast7Days", all.stream().filter(d -> d.getCreatedAt() != null && d.getCreatedAt().isAfter(weekAgo)).count());

        Map<String, Long> byStatus = all.stream().collect(Collectors.groupingBy(d -> d.getStatus().name(), Collectors.counting()));
        stats.put("byStatus", byStatus);

        Map<String, Long> byDonor = all.stream()
                .filter(d -> d.getDonor() != null)
                .collect(Collectors.groupingBy(d -> d.getDonor().getName(), Collectors.counting()));
        stats.put("topDonors", byDonor.entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(5)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

        return stats;
    }

    @GetMapping(value = "/export/csv", produces = "text/csv")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        List<Donation> donations = donationRepository.findAll();
        if (from != null) {
            Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
            donations = donations.stream().filter(d -> d.getCreatedAt() != null && !d.getCreatedAt().isBefore(fromInstant)).toList();
        }
        if (to != null) {
            Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            donations = donations.stream().filter(d -> d.getCreatedAt() != null && d.getCreatedAt().isBefore(toInstant)).toList();
        }

        StringBuilder csv = new StringBuilder();
        csv.append("id,title,quantity,status,donor,receiver,expiryDate,condition,createdAt\n");
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        for (Donation d : donations) {
            String donorName = d.getDonor() != null ? d.getDonor().getName().replace(",", ";") : "";
            csv.append(d.getId()).append(",")
                    .append(escapeCsv(d.getTitle())).append(",")
                    .append(escapeCsv(d.getQuantity())).append(",")
                    .append(d.getStatus()).append(",")
                    .append(donorName).append(",")
                    .append(escapeCsv(d.getReceiverName())).append(",")
                    .append(d.getExpiryDate() != null ? d.getExpiryDate().format(fmt) : "").append(",")
                    .append(d.getFoodCondition() != null ? d.getFoodCondition().name() : "").append(",")
                    .append(d.getCreatedAt() != null ? d.getCreatedAt().toString() : "").append("\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=donations-report.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv.toString());
    }

    @GetMapping(value = "/export/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) throws DocumentException, IOException {
        List<Donation> donations = donationRepository.findAll();
        if (from != null) {
            Instant fromInstant = from.atStartOfDay(ZoneOffset.UTC).toInstant();
            donations = donations.stream().filter(d -> d.getCreatedAt() != null && !d.getCreatedAt().isBefore(fromInstant)).toList();
        }
        if (to != null) {
            Instant toInstant = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
            donations = donations.stream().filter(d -> d.getCreatedAt() != null && d.getCreatedAt().isBefore(toInstant)).toList();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, baos);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        document.add(new Paragraph("LOF - Donations Report", titleFont));
        document.add(new Paragraph("Generated: " + LocalDate.now()));
        document.add(new Paragraph(" "));
        if (from != null || to != null) {
            document.add(new Paragraph("Period: " + (from != null ? from : "?") + " to " + (to != null ? to : "?")));
        }
        document.add(new Paragraph("Total: " + donations.size() + " donations"));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.addCell("ID");
        table.addCell("Title");
        table.addCell("Status");
        table.addCell("Donor");
        table.addCell("Expiry");
        table.addCell("Created");
        for (Donation d : donations) {
            table.addCell(String.valueOf(d.getId()));
            table.addCell(d.getTitle() != null ? d.getTitle().substring(0, Math.min(30, d.getTitle().length())) : "");
            table.addCell(d.getStatus().name());
            table.addCell(d.getDonor() != null ? d.getDonor().getName() : "");
            table.addCell(d.getExpiryDate() != null ? d.getExpiryDate().toString() : "");
            table.addCell(d.getCreatedAt() != null ? d.getCreatedAt().toString() : "");
        }
        document.add(table);
        document.close();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=donations-report.pdf")
                .body(baos.toByteArray());
    }

    private static String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }
}
