package tsutsu.cours18.model;

import java.util.Objects;

public class Invoice_line {
    private int id;
    private int invoice_id;
    private String label;
    private int quatinty ;
    private Double unit_price;

    public Invoice_line(int id, Double unit_price, int invoice_id, String label, int quatinty) {
        this.id = id;
        this.unit_price = unit_price;
        this.invoice_id = invoice_id;
        this.label = label;
        this.quatinty = quatinty;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInvoice_id() {
        return invoice_id;
    }

    public void setInvoice_id(int invoice_id) {
        this.invoice_id = invoice_id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public Double getUnit_price() {
        return unit_price;
    }

    public void setUnit_price(Double unit_price) {
        this.unit_price = unit_price;
    }

    public int getQuatinty() {
        return quatinty;
    }

    public void setQuatinty(int quatinty) {
        this.quatinty = quatinty;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Invoice_line that = (Invoice_line) o;
        return id == that.id && invoice_id == that.invoice_id && quatinty == that.quatinty && Objects.equals(label, that.label) && Objects.equals(unit_price, that.unit_price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, invoice_id, label, quatinty, unit_price);
    }

    @Override
    public String toString() {
        return "invoice_line{" +
                "id=" + id +
                ", invoice_id=" + invoice_id +
                ", label='" + label + '\'' +
                ", quatinty=" + quatinty +
                ", unit_price=" + unit_price +
                '}';
    }
}
