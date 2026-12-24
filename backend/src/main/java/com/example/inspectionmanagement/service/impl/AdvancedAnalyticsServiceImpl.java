
package com.example.inspectionmanagement.service.impl;


import com.example.inspectionmanagement.dto.ComplianceAnalyticsResponse;
import com.example.inspectionmanagement.dto.CorrectiveActionAnalyticsResponse;
import com.example.inspectionmanagement.dto.InspectionAnalyticsResponse;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.repository.ComplianceAssessmentRepository;
import com.example.inspectionmanagement.repository.CorrectiveActionRepository;
import com.example.inspectionmanagement.repository.InspectionRepository;
import com.example.inspectionmanagement.repository.InspectionResultRepository;
import com.example.inspectionmanagement.service.AdvancedAnalyticsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdvancedAnalyticsServiceImpl
        implements AdvancedAnalyticsService {

    private final InspectionRepository inspections;
    private final InspectionResultRepository results;
    private final ComplianceAssessmentRepository assessments;
    private final CorrectiveActionRepository actions;

    public AdvancedAnalyticsServiceImpl(
            InspectionRepository inspections,
            InspectionResultRepository results,
            ComplianceAssessmentRepository assessments,
            CorrectiveActionRepository actions) {

        this.inspections = inspections;
        this.results = results;
        this.assessments = assessments;
        this.actions = actions;
    }

    private void validateDates(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "fromDate must not be after toDate");
        }
    }

    private boolean inRange(
            LocalDate date, LocalDate from, LocalDate to) {

        if (from == null && to == null) return true;
        if (date == null) return false;

        return (from == null || !date.isBefore(from))
                && (to == null || !date.isAfter(to));
    }

    private boolean matchesSite(
            Site site, Long organizationId, Long siteId) {

        if (site == null) return false;

        if (siteId != null && !siteId.equals(site.getId()))
            return false;

        return organizationId == null
                || (site.getOrganization() != null
                && organizationId.equals(
                site.getOrganization().getId()));
    }

    private double percentage(long numerator, long denominator) {
        return denominator == 0 ? 0.0
                : Math.round(numerator * 10000.0 / denominator) / 100.0;
    }

    private Map<String, Long> countBy(
            Collection<String> values) {

        return values.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(
                        Function.identity(),
                        TreeMap::new,
                        Collectors.counting()));
    }

    // ---------------- INSPECTION ANALYTICS ----------------

    @Override
    public InspectionAnalyticsResponse getInspectionAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status) {

        validateDates(fromDate, toDate);

        InspectionType selectedType = inspectionType == null
                ? null : InspectionType.valueOf(
                inspectionType.toUpperCase());

        InspectionStatus selectedStatus = status == null
                ? null : InspectionStatus.valueOf(
                status.toUpperCase());

        List<Inspection> filtered = inspections.findAll()
                .stream()
                .filter(i -> inRange(
                        i.getScheduledDate(), fromDate, toDate))
                .filter(i -> matchesSite(
                        i.getSite(), organizationId, siteId))
                .filter(i -> selectedType == null
                        || (i.getTemplate().getInspectionType()
                        == selectedType))
                .filter(i -> selectedStatus == null
                        || i.getStatus() == selectedStatus)
                .toList();

        long scheduled = filtered.stream()
                .filter(i -> i.getStatus() == InspectionStatus.SCHEDULED)
                .count();

        long inProgress = filtered.stream()
                .filter(i -> i.getStatus() == InspectionStatus.IN_PROGRESS)
                .count();

        long completed = filtered.stream()
                .filter(i -> i.getStatus() == InspectionStatus.COMPLETED)
                .count();

        long cancelled = filtered.stream()
                .filter(i -> i.getStatus() == InspectionStatus.CANCELLED)
                .count();

        long pass = 0;
        long fail = 0;
        long na = 0;

        for (Inspection inspection : filtered) {
            List<InspectionResult> inspectionResults =
                    results.findByInspectionId(inspection.getId());

            pass += inspectionResults.stream()
                    .filter(r -> r.getResultStatus()
                            == InspectionResultStatus.PASS)
                    .count();

            fail += inspectionResults.stream()
                    .filter(r -> r.getResultStatus()
                            == InspectionResultStatus.FAIL)
                    .count();

            na += inspectionResults.stream()
                    .filter(r -> r.getResultStatus()
                            == InspectionResultStatus.NOT_APPLICABLE)
                    .count();
        }

        Map<String, Long> typeBreakdown = countBy(
                filtered.stream()
                        .map(i -> i.getTemplate().getInspectionType() == null
                                ? "UNSPECIFIED"
                                : i.getTemplate().getInspectionType().name())
                        .toList());

        Map<String, Long> inspectorPerformance = countBy(
                filtered.stream()
                        .filter(i -> i.getInspector() != null)
                        .map(i -> i.getInspector().getFullName())
                        .toList());

        Map<String, Long> monthlyTrend = countBy(
                filtered.stream()
                        .filter(i -> i.getScheduledDate() != null)
                        .map(i -> i.getScheduledDate()
                                .toString().substring(0, 7))
                        .toList());

        return new InspectionAnalyticsResponse(
                filtered.size(),
                scheduled,
                inProgress,
                completed,
                cancelled,
                pass,
                fail,
                na,
                percentage(pass, pass + fail),
                typeBreakdown,
                inspectorPerformance,
                monthlyTrend
        );
    }

    // ---------------- COMPLIANCE ANALYTICS ----------------

    @Override
    public ComplianceAnalyticsResponse getComplianceAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String status) {

        validateDates(fromDate, toDate);

        ComplianceStatus selectedStatus = status == null
                ? null : ComplianceStatus.valueOf(
                status.toUpperCase());

        List<ComplianceAssessment> filtered = assessments.findAll()
                .stream()
                .filter(a -> inRange(
                        a.getAssessmentDate(), fromDate, toDate))
                .filter(a -> matchesSite(
                        a.getSite(), organizationId, siteId))
                .filter(a -> selectedStatus == null
                        || a.getStatus() == selectedStatus)
                .toList();

        long compliant = filtered.stream()
                .filter(a -> a.getStatus() == ComplianceStatus.COMPLIANT)
                .count();

        long nonCompliant = filtered.stream()
                .filter(a -> a.getStatus()
                        == ComplianceStatus.NON_COMPLIANT)
                .count();

        long pending = filtered.stream()
                .filter(a -> a.getStatus() == ComplianceStatus.PENDING)
                .count();

        long underReview = filtered.stream()
                .filter(a -> a.getStatus()
                        == ComplianceStatus.UNDER_REVIEW)
                .count();

        long na = filtered.stream()
                .filter(a -> a.getStatus()
                        == ComplianceStatus.NOT_APPLICABLE)
                .count();

        long overdue = filtered.stream()
                .filter(a -> a.getDueDate() != null
                        && a.getDueDate().isBefore(LocalDate.now())
                        && a.getStatus() != ComplianceStatus.COMPLIANT
                        && a.getStatus() != ComplianceStatus.NOT_APPLICABLE)
                .count();

        Map<String, Long> breakdown = countBy(
                filtered.stream()
                        .map(a -> a.getStatus().name())
                        .toList());

        return new ComplianceAnalyticsResponse(
                filtered.size(),
                compliant,
                nonCompliant,
                pending,
                underReview,
                na,
                overdue,
                percentage(compliant,
                        filtered.size() - na),
                breakdown
        );
    }

    // ---------------- CORRECTIVE ACTION ANALYTICS ----------------

    @Override
    public CorrectiveActionAnalyticsResponse getCorrectiveActionAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status) {

        validateDates(fromDate, toDate);

        InspectionType selectedType = inspectionType == null
                ? null : InspectionType.valueOf(
                inspectionType.toUpperCase());

        CorrectiveActionStatus selectedStatus = status == null
                ? null : CorrectiveActionStatus.valueOf(
                status.toUpperCase());

        List<CorrectiveAction> filtered = actions.findAll()
                .stream()
                .filter(a -> a.getCreatedAt() != null
                        && inRange(a.getCreatedAt().toLocalDate(),
                        fromDate, toDate))
                .filter(a -> {
                    Inspection inspection = a.getInspectionResult()
                            .getInspection();

                    return matchesSite(
                            inspection.getSite(),
                            organizationId,
                            siteId);
                })
                .filter(a -> {
                    Inspection inspection = a.getInspectionResult()
                            .getInspection();

                    return selectedType == null
                            || inspection.getTemplate()
                            .getInspectionType() == selectedType;
                })
                .filter(a -> selectedStatus == null
                        || a.getStatus() == selectedStatus)
                .toList();

        long open = filtered.stream()
                .filter(a -> a.getStatus() == CorrectiveActionStatus.OPEN)
                .count();

        long inProgress = filtered.stream()
                .filter(a -> a.getStatus()
                        == CorrectiveActionStatus.IN_PROGRESS)
                .count();

        long completed = filtered.stream()
                .filter(a -> a.getStatus()
                        == CorrectiveActionStatus.COMPLETED)
                .count();

        long overdue = filtered.stream()
                .filter(a -> a.getStatus() == CorrectiveActionStatus.OVERDUE
                        || (a.getDueDate() != null
                        && a.getDueDate().isBefore(LocalDate.now())
                        && a.getStatus() != CorrectiveActionStatus.COMPLETED
                        && a.getStatus() != CorrectiveActionStatus.CANCELLED))
                .count();

        long cancelled = filtered.stream()
                .filter(a -> a.getStatus()
                        == CorrectiveActionStatus.CANCELLED)
                .count();

        long highPriority = filtered.stream()
                .filter(a -> a.getPriority() == InspectionPriority.HIGH
                        || a.getPriority() == InspectionPriority.CRITICAL)
                .count();

        double averageDays = filtered.stream()
                .filter(a -> a.getCompletedDate() != null
                        && a.getCreatedAt() != null)
                .mapToLong(a -> a.getCompletedDate().toEpochDay()
                        - a.getCreatedAt().toLocalDate().toEpochDay())
                .average()
                .orElse(0.0);

        Map<String, Long> breakdown = countBy(
                filtered.stream()
                        .map(a -> a.getStatus().name())
                        .toList());

        return new CorrectiveActionAnalyticsResponse(
                filtered.size(),
                open,
                inProgress,
                completed,
                overdue,
                cancelled,
                highPriority,
                Math.round(averageDays * 100.0) / 100.0,
                breakdown
        );
    }

    // ---------------- CSV EXPORT ----------------

    @Override
    public byte[] exportCsv(
            String reportType,
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status) {

        StringBuilder csv = new StringBuilder();

        switch (reportType.toUpperCase()) {

            case "INSPECTIONS" -> {
                InspectionAnalyticsResponse r =
                        getInspectionAnalytics(
                                fromDate, toDate, organizationId,
                                siteId, inspectionType, status);

                csv.append("Metric,Value\n");
                csv.append("Total,").append(r.total()).append("\n");
                csv.append("Scheduled,").append(r.scheduled()).append("\n");
                csv.append("In Progress,").append(r.inProgress()).append("\n");
                csv.append("Completed,").append(r.completed()).append("\n");
                csv.append("Cancelled,").append(r.cancelled()).append("\n");
                csv.append("Pass,").append(r.passCount()).append("\n");
                csv.append("Fail,").append(r.failCount()).append("\n");
                csv.append("Not Applicable,")
                        .append(r.notApplicableCount()).append("\n");
                csv.append("Pass Percentage,")
                        .append(r.passPercentage()).append("%\n");

                csv.append("\nInspection Type,Count\n");
                r.inspectionTypeBreakdown().forEach((k, v) ->
                        csv.append(csvValue(k)).append(",").append(v).append("\n"));

                csv.append("\nInspector,Inspection Count\n");
                r.inspectorPerformance().forEach((k, v) ->
                        csv.append(csvValue(k)).append(",").append(v).append("\n"));

                csv.append("\nMonth,Inspection Count\n");
                r.monthlyTrend().forEach((k, v) ->
                        csv.append(k).append(",").append(v).append("\n"));
            }

            case "COMPLIANCE" -> {
                ComplianceAnalyticsResponse r =
                        getComplianceAnalytics(
                                fromDate, toDate, organizationId,
                                siteId, status);

                csv.append("Metric,Value\n");
                csv.append("Total,").append(r.total()).append("\n");
                csv.append("Compliant,").append(r.compliant()).append("\n");
                csv.append("Non Compliant,").append(r.nonCompliant()).append("\n");
                csv.append("Pending,").append(r.pending()).append("\n");
                csv.append("Under Review,").append(r.underReview()).append("\n");
                csv.append("Not Applicable,").append(r.notApplicable()).append("\n");
                csv.append("Overdue,").append(r.overdue()).append("\n");
                csv.append("Compliance Percentage,")
                        .append(r.compliancePercentage()).append("%\n");

                csv.append("\nStatus,Count\n");
                r.statusBreakdown().forEach((k, v) ->
                        csv.append(k).append(",").append(v).append("\n"));
            }

            case "CORRECTIVE_ACTIONS" -> {
                CorrectiveActionAnalyticsResponse r =
                        getCorrectiveActionAnalytics(
                                fromDate, toDate, organizationId,
                                siteId, inspectionType, status);

                csv.append("Metric,Value\n");
                csv.append("Total,").append(r.total()).append("\n");
                csv.append("Open,").append(r.open()).append("\n");
                csv.append("In Progress,").append(r.inProgress()).append("\n");
                csv.append("Completed,").append(r.completed()).append("\n");
                csv.append("Overdue,").append(r.overdue()).append("\n");
                csv.append("Cancelled,").append(r.cancelled()).append("\n");
                csv.append("High/Critical Priority,")
                        .append(r.highPriority()).append("\n");
                csv.append("Average Resolution Days,")
                        .append(r.averageResolutionDays()).append("\n");

                csv.append("\nStatus,Count\n");
                r.statusBreakdown().forEach((k, v) ->
                        csv.append(k).append(",").append(v).append("\n"));
            }

            default -> throw new IllegalArgumentException(
                    "Invalid report type. Use INSPECTIONS, COMPLIANCE or CORRECTIVE_ACTIONS");
        }

        // UTF-8 BOM helps Microsoft Excel recognize UTF-8 CSV.
        return ("\uFEFF" + csv).getBytes(
                java.nio.charset.StandardCharsets.UTF_8);
    }

    private String csvValue(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
