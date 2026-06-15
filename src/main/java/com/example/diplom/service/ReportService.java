package com.example.diplom.service;

import com.example.diplom.config.DatabaseConfig;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.io.FileOutputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class ReportService {

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        try (Connection c = DatabaseConfig.getConnection()) {
            stats.put("totalUsers",        queryLong(c, "SELECT COUNT(*) FROM users WHERE is_active=TRUE"));
            stats.put("totalClients",      queryLong(c, "SELECT COUNT(*) FROM users u JOIN roles r ON u.role_id=r.id WHERE r.name='CLIENT' AND u.is_active=TRUE"));
            stats.put("pendingRequests",   queryLong(c, "SELECT COUNT(*) FROM client_requests WHERE status='PENDING'"));
            stats.put("receiptsToday",     queryLong(c, "SELECT COUNT(*) FROM material_receipts WHERE CAST(receipt_date AS DATE)=CURRENT_DATE"));
            stats.put("totalAmountToday",  queryDouble(c, "SELECT COALESCE(SUM(total_amount),0) FROM material_receipts WHERE CAST(receipt_date AS DATE)=CURRENT_DATE"));
            stats.put("totalAmountMonth",  queryDouble(c, "SELECT COALESCE(SUM(total_amount),0) FROM material_receipts WHERE EXTRACT(YEAR FROM receipt_date)=EXTRACT(YEAR FROM CURRENT_DATE) AND EXTRACT(MONTH FROM receipt_date)=EXTRACT(MONTH FROM CURRENT_DATE)"));
            stats.put("activeBatches",     queryLong(c, "SELECT COUNT(*) FROM recycling_batches WHERE status NOT IN ('COMPLETED')"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return stats;
    }

    public Map<String, Double> getMaterialStats(LocalDate from, LocalDate to) {
        Map<String, Double> result = new LinkedHashMap<>();
        String sql = "SELECT m.name, COALESCE(SUM(ri.weight),0) AS total_weight " +
                     "FROM materials m " +
                     "LEFT JOIN receipt_items ri ON ri.material_id=m.id " +
                     "LEFT JOIN material_receipts mr ON ri.receipt_id=mr.id " +
                     "  AND CAST(mr.receipt_date AS DATE) BETWEEN ? AND ? " +
                     "GROUP BY m.name ORDER BY total_weight DESC";
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, from);
            ps.setObject(2, to);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) result.put(rs.getString("name"), rs.getDouble("total_weight"));
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return result;
    }

    public Map<String, Double> getMonthlyRevenue(int year) {
        Map<String, Double> result = new LinkedHashMap<>();
        String[] months = {"Янв","Фев","Мар","Апр","Май","Июн",
                           "Июл","Авг","Сен","Окт","Ноя","Дек"};
        String sql = "SELECT EXTRACT(MONTH FROM receipt_date) AS mnum, " +
                     "COALESCE(SUM(total_amount),0) AS total " +
                     "FROM material_receipts " +
                     "WHERE EXTRACT(YEAR FROM receipt_date)=? " +
                     "GROUP BY EXTRACT(MONTH FROM receipt_date) " +
                     "ORDER BY EXTRACT(MONTH FROM receipt_date)";
        double[] arr = new double[12];
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) arr[rs.getInt("mnum") - 1] = rs.getDouble("total");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        for (int i = 0; i < 12; i++) result.put(months[i], arr[i]);
        return result;
    }

    public Path exportToPdf(Map<String, Double> materialStats, LocalDate from, LocalDate to,
                            Map<String, Double> monthlyRevenue, int year) {
        Path desktop = Paths.get(System.getProperty("user.home"), "Desktop");
        String fileName = "EcoCenter_Report_" + LocalDate.now() + ".pdf";
        Path output = desktop.resolve(fileName);

        try (FileOutputStream fos = new FileOutputStream(output.toFile())) {
            Document doc = new Document(PageSize.A4, 50, 50, 60, 60);
            PdfWriter.getInstance(doc, fos);
            doc.open();

            Font titleFont   = cyrillicFont(18, Font.BOLD);
            Font headerFont  = cyrillicFont(13, Font.BOLD);
            Font normalFont  = cyrillicFont(11, Font.NORMAL);
            Font tblHdrFont  = cyrillicFont(11, Font.BOLD);
            Font subFont     = cyrillicFont(11, Font.ITALIC);

            Color green = new Color(46, 125, 50);
            Color lightGreen = new Color(232, 245, 233);

            // ── Заголовок ──
            Paragraph title = new Paragraph("Отчёт ЭкоЦентр", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(4);
            doc.add(title);

            Paragraph generated = new Paragraph("Сформирован: " + LocalDate.now(), subFont);
            generated.setAlignment(Element.ALIGN_CENTER);
            generated.setSpacingAfter(16);
            doc.add(generated);

            // ── Раздел 1: статистика по материалам ──
            Paragraph sec1 = new Paragraph("1. Принято вторсырья по видам", headerFont);
            sec1.setSpacingBefore(8);
            sec1.setSpacingAfter(2);
            doc.add(sec1);

            doc.add(new Paragraph("Период: " + from + " — " + to, subFont));
            doc.add(Chunk.NEWLINE);

            PdfPTable matTable = new PdfPTable(2);
            matTable.setWidthPercentage(100);
            matTable.setWidths(new float[]{3f, 2f});
            matTable.setSpacingAfter(16);
            addTableHeader(matTable, tblHdrFont, lightGreen, green, "Материал", "Общий вес, кг");
            for (Map.Entry<String, Double> e : materialStats.entrySet()) {
                matTable.addCell(new Phrase(e.getKey(), normalFont));
                matTable.addCell(new Phrase(String.format("%.3f", e.getValue()), normalFont));
            }
            doc.add(matTable);

            // ── Раздел 2: выручка по месяцам ──
            Paragraph sec2 = new Paragraph("2. Выплаты клиентам по месяцам (" + year + ")", headerFont);
            sec2.setSpacingBefore(8);
            sec2.setSpacingAfter(2);
            doc.add(sec2);
            doc.add(Chunk.NEWLINE);

            PdfPTable revTable = new PdfPTable(2);
            revTable.setWidthPercentage(60);
            revTable.setHorizontalAlignment(Element.ALIGN_LEFT);
            revTable.setSpacingAfter(16);
            addTableHeader(revTable, tblHdrFont, lightGreen, green, "Месяц", "Сумма, ₽");
            for (Map.Entry<String, Double> e : monthlyRevenue.entrySet()) {
                revTable.addCell(new Phrase(e.getKey(), normalFont));
                revTable.addCell(new Phrase(String.format("%.2f", e.getValue()), normalFont));
            }
            doc.add(revTable);

            doc.close();
        } catch (Exception e) {
            throw new RuntimeException("Ошибка создания PDF: " + e.getMessage(), e);
        }
        return output;
    }

    private Font cyrillicFont(float size, int style) {
        try {
            String[] candidates = {
                "C:/Windows/Fonts/arial.ttf",
                "C:/Windows/Fonts/times.ttf",
                System.getProperty("user.home") + "/.fonts/arial.ttf"
            };
            for (String path : candidates) {
                try {
                    BaseFont bf = BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                    return new Font(bf, size, style);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        return new Font(Font.HELVETICA, size, style);
    }

    private void addTableHeader(PdfPTable table, Font font, Color bg, Color textColor, String... cols) {
        for (String col : cols) {
            PdfPCell cell = new PdfPCell(new Phrase(col, font));
            cell.setBackgroundColor(bg);
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private long queryLong(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }

    private double queryDouble(Connection c, String sql) throws SQLException {
        try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}
