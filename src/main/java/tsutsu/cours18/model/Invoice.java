package tsutsu.cours18.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Invoice {
    private int id;
    private String customer_name;
    private invoice_Status Status;

    public Invoice(int id, String customer_name, invoice_Status status) {
        this.id = id;
        this.customer_name = customer_name;
        Status = status;
    }



    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomer_name() {
        return customer_name;
    }

    public void setCustomer_name(String customer_name) {
        this.customer_name = customer_name;
    }

    public invoice_Status getStatus() {
        return Status;
    }

    public void setStatus(invoice_Status status) {
        Status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return id == invoice.id && Objects.equals(customer_name, invoice.customer_name) && Status == invoice.Status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, customer_name, Status);
    }

    @Override
    public String toString() {
        return "invoice{" +
                "id=" + id +
                ", customer_name='" + customer_name + '\'' +
                ", Status=" + Status +
                '}';
    }
}
