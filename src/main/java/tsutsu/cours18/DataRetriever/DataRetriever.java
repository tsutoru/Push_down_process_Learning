package tsutsu.cours18.DataRetriever;

import tsutsu.cours18.DBconnection.DbConnection;
import tsutsu.cours18.model.InvoiceStatusTotals;
import tsutsu.cours18.model.InvoiceTaxSummary;
import tsutsu.cours18.model.InvoiceTotal;
import tsutsu.cours18.model.invoice_Status;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DataRetriever {

    public List<InvoiceTotal> findInvoiceTotals() throws SQLException {
        List<InvoiceTotal> results = new ArrayList<>();

        String sql = """
            SELECT i.id,
                   i.customer_name,
                   i.status,
                   SUM(il.quantity * il.unit_price) AS total_amount
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
            """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new InvoiceTotal(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        invoice_Status.valueOf(rs.getString("status")),
                        rs.getBigDecimal("total_amount")
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return results;
    }

    public List<InvoiceTotal> findConfirmedAndPaidInvoiceTotals() throws SQLException {
        List<InvoiceTotal> results = new ArrayList<>();

        String sql = """
            SELECT i.id,
                   i.customer_name,
                   i.status,
                   SUM(il.quantity * il.unit_price) AS total_amount
            FROM invoice i
            JOIN invoice_line il ON il.invoice_id = i.id
            WHERE i.status IN ('CONFIRMED', 'PAID')
            GROUP BY i.id, i.customer_name, i.status
            ORDER BY i.id
            """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new InvoiceTotal(
                        rs.getInt("id"),
                        rs.getString("customer_name"),
                        invoice_Status.valueOf(rs.getString("status")),
                        rs.getBigDecimal("total_amount")
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return results;
    }

    public InvoiceStatusTotals computeStatusTotals() throws SQLException {
        String sql = """
            WITH invoice_totals AS (
              SELECT i.status, SUM(il.quantity * il.unit_price) AS total
              FROM invoice i
              JOIN invoice_line il ON il.invoice_id = i.id
              GROUP BY i.status
            )
            SELECT
              COALESCE(SUM(total) FILTER (WHERE status = 'PAID'), 0)       AS total_paid,
              COALESCE(SUM(total) FILTER (WHERE status = 'CONFIRMED'), 0) AS total_confirmed,
              COALESCE(SUM(total) FILTER (WHERE status = 'DRAFT'), 0)     AS total_draft
            FROM invoice_totals
            """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                // pas censé arriver, mais safe
                return new InvoiceStatusTotals(
                        java.math.BigDecimal.ZERO,
                        java.math.BigDecimal.ZERO,
                        java.math.BigDecimal.ZERO
                );
            }

            return new InvoiceStatusTotals(
                    rs.getBigDecimal("total_paid"),
                    rs.getBigDecimal("total_confirmed"),
                    rs.getBigDecimal("total_draft")
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public Double computeWeightedTurnover() throws Exception {

        String sql = """
        WITH totals_per_invoice AS (
          SELECT i.id,
                 i.status,
                 SUM(il.quantity * il.unit_price) AS total
          FROM invoice i
          JOIN invoice_line il ON il.invoice_id = i.id
          GROUP BY i.id, i.status
        )
        SELECT
          SUM(
            CASE
              WHEN status = 'PAID' THEN total
              WHEN status = 'CONFIRMED' THEN total * 0.5
              ELSE 0
            END
          ) AS weighted_turnover
        FROM totals_per_invoice
        """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            BigDecimal result = rs.getBigDecimal("weighted_turnover");
            return result == null ? 0.0 : result.doubleValue();
        }
    }
    public List<InvoiceTaxSummary> findInvoiceTaxSummaries() throws SQLException {

        List<InvoiceTaxSummary> results = new ArrayList<>();

        String sql = """
        WITH totals AS (
          SELECT i.id AS invoice_id,
                 COALESCE(SUM(il.quantity * il.unit_price), 0) AS ht
          FROM invoice i
          LEFT JOIN invoice_line il ON il.invoice_id = i.id
          GROUP BY i.id
        ),
        tax AS (
          SELECT rate / 100.0 AS r
          FROM tax_config
          WHERE label = 'TVA STANDARD'
          LIMIT 1
        )
        SELECT
          t.invoice_id,
          t.ht,
          (t.ht * tax.r) AS tva,
          (t.ht + (t.ht * tax.r)) AS ttc
        FROM totals t
        CROSS JOIN tax
        ORDER BY t.invoice_id
        """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                results.add(new InvoiceTaxSummary(
                        rs.getInt("invoice_id"),
                        rs.getBigDecimal("ht"),
                        rs.getBigDecimal("tva"),
                        rs.getBigDecimal("ttc")
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return results;
    }
    public BigDecimal computeWeightedTurnoverTtc() throws SQLException {

        String sql = """
        WITH totals AS (
          SELECT i.id,
                 i.status,
                 COALESCE(SUM(il.quantity * il.unit_price), 0) AS ht
          FROM invoice i
          LEFT JOIN invoice_line il ON il.invoice_id = i.id
          GROUP BY i.id, i.status
        ),
        tax AS (
          SELECT rate / 100.0 AS r
          FROM tax_config
          WHERE label = 'TVA STANDARD'
          LIMIT 1
        )
        SELECT
          SUM(
            CASE
              WHEN status = 'PAID' THEN (ht * (1 + tax.r))
              WHEN status = 'CONFIRMED' THEN (ht * (1 + tax.r)) * 0.5
              ELSE 0
            END
          ) AS weighted_turnover_ttc
        FROM totals
        CROSS JOIN tax
        """;

        try (Connection connection = DbConnection.getDbConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            BigDecimal result = rs.getBigDecimal("weighted_turnover_ttc");
            return result == null ? BigDecimal.ZERO : result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



}
