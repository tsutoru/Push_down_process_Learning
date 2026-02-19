package tsutsu.cours18.model;

import java.math.BigDecimal;

public record InvoiceTaxSummary(
        int invoiceId,
        BigDecimal ht,
        BigDecimal tva,
        BigDecimal ttc
) {}
