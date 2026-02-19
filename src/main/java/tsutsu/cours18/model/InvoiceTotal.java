package tsutsu.cours18.model;

import java.math.BigDecimal;

public record InvoiceTotal(int id, String customerName, invoice_Status status, BigDecimal totalAmount) {}


