package tsutsu.cours18;

import tsutsu.cours18.DBconnection.DbConnection;
import tsutsu.cours18.DataRetriever.DataRetriever;
import tsutsu.cours18.model.InvoiceStatusTotals;
import tsutsu.cours18.model.InvoiceTaxSummary;
import tsutsu.cours18.model.InvoiceTotal;

import java.math.BigDecimal;
import java.util.List;

public class ManualTestMain {

    public static void main(String[] args) throws Exception {
        DbConnection dbConnection = new DbConnection();
        DataRetriever dr = new DataRetriever();

        // Q1 - Total de chaque facture
        System.out.println("=== Q1: Totaux de chaque facture ===");
        List<InvoiceTotal> q1 = dr.findInvoiceTotals();
        for (InvoiceTotal it : q1) {
            System.out.println("Invoice " + it.id()
                    + " | " + it.customerName()
                    + " | " + it.status()
                    + " | total=" + it.totalAmount());
        }

        // Q2 - Totaux uniquement CONFIRMED + PAID
        System.out.println("\n=== Q2: Totaux CONFIRMED + PAID ===");
        List<InvoiceTotal> q2 = dr.findConfirmedAndPaidInvoiceTotals();
        for (InvoiceTotal it : q2) {
            System.out.println("Invoice " + it.id()
                    + " | " + it.customerName()
                    + " | " + it.status()
                    + " | total=" + it.totalAmount());
        }

        // Q3 - Totaux cumulés par statut
        System.out.println("\n=== Q3: Totaux par statut ===");
        InvoiceStatusTotals q3 = dr.computeStatusTotals();
        System.out.println("PAID      = " + q3.totalPaid());
        System.out.println("CONFIRMED = " + q3.totalConfirmed());
        System.out.println("DRAFT     = " + q3.totalDraft());

        // Q4 - CA pondéré
        System.out.println("\n=== Q4: Chiffre d'affaires pondéré (PAID=100%, CONFIRMED=50%, DRAFT=0%) ===");
        Double q4 = dr.computeWeightedTurnover();
        System.out.println("Weighted turnover = " + q4);

        // Q5-A - HT / TVA / TTC par facture (si tax_config existe)
        System.out.println("\n=== Q5-A: HT / TVA / TTC par facture ===");
        List<InvoiceTaxSummary> q5a = dr.findInvoiceTaxSummaries();
        for (InvoiceTaxSummary s : q5a) {
            System.out.println("Invoice " + s.invoiceId()
                    + " | HT=" + s.ht()
                    + " | TVA=" + s.tva()
                    + " | TTC=" + s.ttc());
        }

        // Q5-B - CA TTC pondéré
        System.out.println("\n=== Q5-B: CA TTC pondéré ===");
        BigDecimal q5b = dr.computeWeightedTurnoverTtc();
        System.out.println("Weighted turnover TTC = " + q5b);

        System.out.println("\n✅ Done.");
    }
}
