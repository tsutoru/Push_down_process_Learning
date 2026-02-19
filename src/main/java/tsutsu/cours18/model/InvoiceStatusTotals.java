package tsutsu.cours18.model;

import java.math.BigDecimal;

public record InvoiceStatusTotals(
        BigDecimal totalPaid,
        BigDecimal totalConfirmed,
        BigDecimal totalDraft
) {}
