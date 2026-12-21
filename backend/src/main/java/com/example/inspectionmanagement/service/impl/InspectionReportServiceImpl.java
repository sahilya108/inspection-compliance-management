package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.InspectionResultStatus;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.InspectionReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InspectionReportServiceImpl implements InspectionReportService {
    private final InspectionRepository inspections;
    private final InspectionResultRepository results;
    private final CorrectiveActionRepository actions;

    public InspectionReportServiceImpl(InspectionRepository inspections,
            InspectionResultRepository results, CorrectiveActionRepository actions) {
        this.inspections = inspections;
        this.results = results;
        this.actions = actions;
    }

    private double percentage(long pass, long fail) {
        long total = pass + fail;
        return total == 0 ? 0.0 : Math.round(pass * 10000.0 / total) / 100.0;
    }

    @Override
    public InspectionReportResponse getReport(Long id) {
        Inspection i = inspections.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inspection not found: " + id));
        List<InspectionResult> rs = results.findByInspectionId(id);
        List<CorrectiveAction> cas = actions.findByInspectionResultInspectionId(id);

        long pass = rs.stream().filter(r -> r.getResultStatus() == InspectionResultStatus.PASS).count();
        long fail = rs.stream().filter(r -> r.getResultStatus() == InspectionResultStatus.FAIL).count();
        long na = rs.stream().filter(r -> r.getResultStatus() == InspectionResultStatus.NOT_APPLICABLE).count();

        List<InspectionReportItemResponse> items = rs.stream().map(r ->
                new InspectionReportItemResponse(r.getId(), r.getQuestion().getId(),
                        r.getQuestion().getQuestionText(), r.getQuestion().getCategory(),
                        r.getQuestion().isRequired(), r.getResultStatus().name(),
                        r.getRemarks(), r.getEvidenceReference())).toList();

        List<CorrectiveActionReportItemResponse> actionItems = cas.stream().map(a ->
                new CorrectiveActionReportItemResponse(a.getId(), a.getActionTitle(),
                        a.getDescription(), a.getAssignedTo(), a.getDueDate(),
                        a.getCompletedDate(), a.getPriority().name(), a.getStatus().name())).toList();

        Organization org = i.getSite().getOrganization();
        return new InspectionReportResponse(i.getId(), i.getInspectionCode(),
                i.getStatus().name(), i.getPriority().name(), i.getScheduledDate(),
                i.getCompletedDate(), i.getTemplate().getTemplateName(),
                org.getOrganizationName(), i.getSite().getSiteName(),
                i.getAsset() == null ? null : i.getAsset().getAssetName(),
                i.getInspector().getFullName(), i.getRemarks(), pass, fail, na,
                percentage(pass, fail), items, actionItems);
    }

    @Override
    public byte[] generatePdf(Long id) {
        InspectionReportResponse r = getReport(id);
        StringBuilder content = new StringBuilder();
        content.append("INSPECTION REPORT\n\n");
        content.append("Inspection: ").append(r.inspectionCode()).append("\n");
        content.append("Status: ").append(r.status()).append("    Priority: ").append(r.priority()).append("\n");
        content.append("Organization: ").append(r.organizationName()).append("\n");
        content.append("Site: ").append(r.siteName()).append("\n");
        content.append("Asset: ").append(value(r.assetName())).append("\n");
        content.append("Inspector: ").append(r.inspectorName()).append("\n");
        content.append("Template: ").append(r.templateName()).append("\n");
        content.append("Scheduled: ").append(value(r.scheduledDate())).append("\n");
        content.append("Completed: ").append(value(r.completedDate())).append("\n");
        content.append("PASS: ").append(r.passCount()).append("  FAIL: ").append(r.failCount())
                .append("  N/A: ").append(r.notApplicableCount()).append("\n");
        content.append("Compliance: ").append(r.compliancePercentage()).append("%\n\n");
        content.append("CHECKLIST RESULTS\n");
        int n = 1;
        for (InspectionReportItemResponse item : r.items()) {
            content.append(n++).append(". ").append(item.question()).append("\n");
            content.append("   Result: ").append(item.result())
                    .append(" | Required: ").append(item.required()).append("\n");
            content.append("   Remarks: ").append(value(item.remarks())).append("\n");
            content.append("   Evidence: ").append(value(item.evidenceReference())).append("\n");
        }
        content.append("\nCORRECTIVE ACTIONS\n");
        n = 1;
        for (CorrectiveActionReportItemResponse a : r.correctiveActions()) {
            content.append(n++).append(". ").append(a.title()).append(" [").append(a.status()).append("]\n");
            content.append("   Assigned to: ").append(value(a.assignedTo()))
                    .append(" | Due: ").append(value(a.dueDate())).append("\n");
            content.append("   ").append(value(a.description())).append("\n");
        }
        content.append("\nRemarks: ").append(value(r.remarks()));

        return SimplePdf.create(content.toString());
    }

    private String value(Object value) {
        return value == null ? "-" : value.toString();
    }

    // Minimal PDF writer: keeps this feature dependency-free (no PDF library required).
    private static final class SimplePdf {
        static byte[] create(String text) {
            try {
                String[] lines = text.replace("\r", "").split("\n");
                StringBuilder stream = new StringBuilder("BT\n/F1 10 Tf\n50 790 Td\n14 TL\n");
                int count = 0;
                for (String line : lines) {
                    String safe = line.replace("\\", "\\\\").replace("(", "\\(")
                            .replace(")", "\\)").replaceAll("[^\\x20-\\x7E]", "?");
                    if (count > 0) stream.append("T*\n");
                    stream.append("(").append(safe).append(") Tj\n");
                    count++;
                    if (count >= 48) break;
                }
                stream.append("ET");
                String s = stream.toString();
                String[] objects = new String[] {
                    "<< /Type /Catalog /Pages 2 0 R >>",
                    "<< /Type /Pages /Kids [3 0 R] /Count 1 >>",
                    "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>",
                    "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>",
                    "<< /Length " + s.getBytes(StandardCharsets.US_ASCII).length + " >>\nstream\n" + s + "\nendstream"
                };
                StringBuilder pdf = new StringBuilder("%PDF-1.4\n");
                int[] offsets = new int[objects.length + 1];
                for (int i = 0; i < objects.length; i++) {
                    offsets[i + 1] = pdf.toString().getBytes(StandardCharsets.US_ASCII).length;
                    pdf.append(i + 1).append(" 0 obj\n").append(objects[i]).append("\nendobj\n");
                }
                int xref = pdf.toString().getBytes(StandardCharsets.US_ASCII).length;
                pdf.append("xref\n0 ").append(objects.length + 1).append("\n");
                pdf.append("0000000000 65535 f \n");
                for (int i = 1; i < offsets.length; i++)
                    pdf.append(String.format("%010d 00000 n \n", offsets[i]));
                pdf.append("trailer\n<< /Size ").append(objects.length + 1)
                        .append(" /Root 1 0 R >>\nstartxref\n").append(xref).append("\n%%EOF");
                return pdf.toString().getBytes(StandardCharsets.US_ASCII);
            } catch (Exception ex) {
                throw new IllegalStateException("Unable to generate PDF report", ex);
            }
        }
    }
}
