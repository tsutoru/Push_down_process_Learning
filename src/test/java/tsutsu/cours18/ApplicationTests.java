package tsutsu.cours18;

import org.junit.jupiter.api.Test;
import tsutsu.cours18.DataRetriever.DataRetriever;
import tsutsu.cours18.model.InvoiceStatusTotals;
import tsutsu.cours18.model.InvoiceTaxSummary;
import tsutsu.cours18.model.InvoiceTotal;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationTests {

    @Test
    void q1_shouldReturnTotalsForAllInvoices() throws SQLException {
        DataRetriever dr = new DataRetriever();
        List<InvoiceTotal> totals = dr.findInvoiceTotals();

        assertEquals(3, totals.size());

        // Ici on check par ID (plus robuste que l'ordre)
        assertEquals(new BigDecimal("250.00"), findById(totals, 1).totalAmount());
        assertEquals(new BigDecimal("700.00"), findById(totals, 2).totalAmount());
        assertEquals(new BigDecimal("150.00"), findById(totals, 3).totalAmount());
    }

    @Test
    void q2_shouldReturnTotalsOnlyForConfirmedAndPaid() throws SQLException {
        DataRetriever dr = new DataRetriever();
        List<InvoiceTotal> totals = dr.findConfirmedAndPaidInvoiceTotals();

        assertEquals(2, totals.size());
        assertNotNull(findById(totals, 1)); // CONFIRMED
        assertNotNull(findById(totals, 2)); // PAID

        // Invoice 3 est DRAFT => doit pas être là
        assertNull(findByIdOrNull(totals, 3));
    }

    @Test
    void q3_shouldComputeTotalsPerStatus() throws SQLException {
        DataRetriever dr = new DataRetriever();
        InvoiceStatusTotals totals = dr.computeStatusTotals();

        assertEquals(new BigDecimal("700.00"), totals.totalPaid());
        assertEquals(new BigDecimal("250.00"), totals.totalConfirmed());
        assertEquals(new BigDecimal("150.00"), totals.totalDraft());
    }

    private static InvoiceTotal findById(List<InvoiceTotal> list, int id) {
        return list.stream()
                .filter(x -> x.id() == id)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Invoice id " + id + " not found"));
    }

    private static InvoiceTotal findByIdOrNull(List<InvoiceTotal> list, int id) {
        return list.stream()
                .filter(x -> x.id() == id)
                .findFirst()
                .orElse(null);
    }

    @Test
    void q4_shouldComputeWeightedTurnover() throws Exception {
        DataRetriever dr = new DataRetriever();

        // Avec tes données:
        // invoice1 CONFIRMED => 250 * 0.5 = 125
        // invoice2 PAID      => 700 * 1.0 = 700
        // invoice3 DRAFT     => 150 * 0.0 = 0
        // total = 825
        Double weighted = dr.computeWeightedTurnover();

        assertNotNull(weighted);
        assertEquals(0, BigDecimal.valueOf(weighted).compareTo(new BigDecimal("825.00")));
    }

    @Test
    void q5a_shouldReturnHtTvaTtcPerInvoice() throws SQLException {
        DataRetriever dr = new DataRetriever();

        List<InvoiceTaxSummary> list = dr.findInvoiceTaxSummaries();
        assertEquals(3, list.size());

        // TVA 20% (rate=20)
        // inv1: HT=250, TVA=50, TTC=300
        assertTaxSummary(list, 1,
                new BigDecimal("250.00"),
                new BigDecimal("50.00"),
                new BigDecimal("300.00"));

        // inv2: HT=700, TVA=140, TTC=840
        assertTaxSummary(list, 2,
                new BigDecimal("700.00"),
                new BigDecimal("140.00"),
                new BigDecimal("840.00"));

        // inv3: HT=150, TVA=30, TTC=180
        assertTaxSummary(list, 3,
                new BigDecimal("150.00"),
                new BigDecimal("30.00"),
                new BigDecimal("180.00"));
    }

    @Test
    void q5b_shouldComputeWeightedTurnoverTtc() throws SQLException {
        DataRetriever dr = new DataRetriever();

        // TVA 20%:
        // inv1 TTC=300 => CONFIRMED => 300*0.5=150
        // inv2 TTC=840 => PAID => 840
        // inv3 TTC=180 => DRAFT => 0
        // total = 990
        BigDecimal weightedTtc = dr.computeWeightedTurnoverTtc();

        assertNotNull(weightedTtc);
        assertEquals(0, weightedTtc.compareTo(new BigDecimal("990.00")));
    }

    // -------- helpers --------

    private static void assertTaxSummary(List<InvoiceTaxSummary> list,
                                         int invoiceId,
                                         BigDecimal ht,
                                         BigDecimal tva,
                                         BigDecimal ttc) {
        InvoiceTaxSummary s = list.stream()
                .filter(x -> x.invoiceId() == invoiceId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Invoice id " + invoiceId + " not found"));

        assertEquals(0, s.ht().compareTo(ht), "HT mismatch for invoice " + invoiceId);
        assertEquals(0, s.tva().compareTo(tva), "TVA mismatch for invoice " + invoiceId);
        assertEquals(0, s.ttc().compareTo(ttc), "TTC mismatch for invoice " + invoiceId);
    }
}
