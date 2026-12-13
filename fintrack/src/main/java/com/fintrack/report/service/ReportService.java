package com.fintrack.report.service;

import com.fintrack.category.document.Category;
import com.fintrack.category.repository.CategoryRepository;
import com.fintrack.common.enums.Currency;
import com.fintrack.common.enums.TransactionType;
import com.fintrack.report.dto.ReportData;
import com.fintrack.report.dto.ReportRequest;
import com.fintrack.report.dto.ReportResponse;
import com.fintrack.report.dto.TransactionSummary;
import com.fintrack.transaction.document.Transaction;
import com.fintrack.transaction.repository.TransactionRepository;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    public ReportService(TransactionRepository transactionRepository,
                         CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
    }

    public ReportData generateReportData(String userId, ReportRequest request, String reportType) {
        LocalDate startDate = request.startDate() != null ? request.startDate() : LocalDate.now().withDayOfMonth(1);
        LocalDate endDate = request.endDate() != null ? request.endDate() : LocalDate.now();

        List<Transaction> transactions = transactionRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        // Resolve category names from MongoDB instead of exposing raw ObjectIds
        Set<String> categoryIds = transactions.stream()
                .map(Transaction::getCategoryId)
                .filter(id -> id != null && !id.isEmpty())
                .collect(Collectors.toSet());

        Map<String, String> categoryNameMap = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            List<Category> categories = categoryRepository.findAllById(categoryIds);
            for (Category cat : categories) {
                categoryNameMap.put(cat.getId(), cat.getName());
            }
        }

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpenses = BigDecimal.ZERO;
        Map<String, BigDecimal> categoryBreakdown = new LinkedHashMap<>();
        List<TransactionSummary> transactionSummaries = new ArrayList<>();

        for (Transaction transaction : transactions) {
            BigDecimal amount = transaction.getAmount();
            if (amount == null) {
                continue;
            }

            String categoryName = "Uncategorized";
            if (transaction.getCategoryId() != null && !transaction.getCategoryId().isEmpty()) {
                categoryName = categoryNameMap.getOrDefault(transaction.getCategoryId(), transaction.getCategoryId());
            }

            if (transaction.getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(amount);
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                totalExpenses = totalExpenses.add(amount);
                categoryBreakdown.merge(categoryName, amount, BigDecimal::add);
            }

            transactionSummaries.add(new TransactionSummary(
                    transaction.getTransactionDate(),
                    transaction.getType().name(),
                    categoryName,
                    amount,
                    transaction.getCurrency() != null ? transaction.getCurrency().name() : Currency.INR.name(),
                    transaction.getDescription()
            ));
        }

        BigDecimal netCashFlow = totalIncome.subtract(totalExpenses);
        BigDecimal savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? netCashFlow.divide(totalIncome, 4, RoundingMode.HALF_UP).multiply(HUNDRED)
                : BigDecimal.ZERO;

        return new ReportData(
                userId,
                startDate,
                endDate,
                Currency.INR.name(),
                reportType,
                Instant.now(),
                totalIncome,
                totalExpenses,
                netCashFlow,
                savingsRate,
                categoryBreakdown,
                transactionSummaries
        );
    }

    public byte[] generatePdfReport(ReportData reportData) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(outputStream);
        PdfDocument pdfDocument = new PdfDocument(writer);
        Document document = new Document(pdfDocument);

        document.add(new Paragraph("FinTrack Financial Report")
                .setBold()
                .setFontSize(18));
        document.add(new Paragraph("Report Type: " + reportData.reportType()));
        document.add(new Paragraph("Period: " + reportData.startDate() + " to " + reportData.endDate()));
        document.add(new Paragraph("Generated: " + reportData.generatedAt()));
        document.add(new Paragraph("Currency: " + reportData.currency()));
        document.add(new Paragraph(" "));

        // Summary table
        document.add(new Paragraph("Summary").setBold().setFontSize(14));
        Table summaryTable = new Table(new float[]{50, 50}).useAllAvailableWidth();
        summaryTable.addHeaderCell("Metric");
        summaryTable.addHeaderCell("Value");
        summaryTable.addCell("Total Income");
        summaryTable.addCell(formatAmount(reportData.totalIncome()));
        summaryTable.addCell("Total Expenses");
        summaryTable.addCell(formatAmount(reportData.totalExpenses()));
        summaryTable.addCell("Net Cash Flow");
        summaryTable.addCell(formatAmount(reportData.netCashFlow()));
        summaryTable.addCell("Savings Rate");
        summaryTable.addCell(formatPercentage(reportData.savingsRate()));
        document.add(summaryTable);
        document.add(new Paragraph(" "));

        // Category breakdown
        document.add(new Paragraph("Category Breakdown (Expenses)").setBold().setFontSize(14));
        if (reportData.categoryBreakdown().isEmpty()) {
            document.add(new Paragraph("No expense transactions in this period."));
        } else {
            Table categoryTable = new Table(new float[]{50, 50}).useAllAvailableWidth();
            categoryTable.addHeaderCell("Category");
            categoryTable.addHeaderCell("Amount");
            for (Map.Entry<String, BigDecimal> entry : reportData.categoryBreakdown().entrySet()) {
                categoryTable.addCell(entry.getKey());
                categoryTable.addCell(formatAmount(entry.getValue()));
            }
            document.add(categoryTable);
        }
        document.add(new Paragraph(" "));

        // Transaction details
        document.add(new Paragraph("Transaction Details").setBold().setFontSize(14));
        if (reportData.transactions().isEmpty()) {
            document.add(new Paragraph("No transactions in this period."));
        } else {
            Table txnTable = new Table(new float[]{20, 15, 20, 15, 15, 15}).useAllAvailableWidth();
            txnTable.addHeaderCell("Date");
            txnTable.addHeaderCell("Type");
            txnTable.addHeaderCell("Category");
            txnTable.addHeaderCell("Amount");
            txnTable.addHeaderCell("Currency");
            txnTable.addHeaderCell("Description");
            for (TransactionSummary txn : reportData.transactions()) {
                txnTable.addCell(txn.transactionDate() != null ? txn.transactionDate().toString() : "-");
                txnTable.addCell(txn.type());
                txnTable.addCell(txn.category());
                txnTable.addCell(formatAmount(txn.amount()));
                txnTable.addCell(txn.currency());
                txnTable.addCell(txn.description() != null ? txn.description() : "-");
            }
            document.add(txnTable);
        }

        document.close();
        return outputStream.toByteArray();
    }

    public String generateCsvReport(ReportData reportData) throws IOException {
        StringWriter writer = new StringWriter();
        CSVPrinter printer = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("Date", "Type", "Category", "Amount", "Currency", "Description"));

        for (TransactionSummary txn : reportData.transactions()) {
            printer.printRecord(
                    txn.transactionDate() != null ? txn.transactionDate().toString() : "-",
                    txn.type(),
                    txn.category(),
                    formatAmount(txn.amount()),
                    txn.currency(),
                    escapeCsvValue(txn.description())
            );
        }

        printer.flush();
        return writer.toString();
    }

    public ReportResponse createReportResponse(String format, ReportData reportData) {
        String reportId = UUID.randomUUID().toString();
        return new ReportResponse(
                reportId,
                format,
                reportData.generatedAt(),
                reportData.startDate(),
                reportData.endDate(),
                "/api/reports/download/" + reportId
        );
    }

    private String formatAmount(BigDecimal amount) {
        return amount != null ? amount.setScale(2, RoundingMode.HALF_UP).toPlainString() : "0.00";
    }

    private String formatPercentage(BigDecimal percentage) {
        return percentage != null ? percentage.setScale(2, RoundingMode.HALF_UP).toPlainString() + "%" : "0.00%";
    }

    private String escapeCsvValue(String value) {
        if (value == null) {
            return "";
        }
        // Prevent spreadsheet formula injection
        if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            return "'" + value;
        }
        return value;
    }
}
