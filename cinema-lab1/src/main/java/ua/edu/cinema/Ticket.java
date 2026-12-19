package ua.edu.cinema;

import java.math.BigDecimal;

/** Один придбаний квиток на одне місце. Ціна фіксується під час купівлі. */
public final class Ticket {
    private final long id;
    private final long sessionId;
    private String customer;
    private BigDecimal price;
    public Ticket(long id, long sessionId, String customer, BigDecimal price) {
        if (id <= 0 || sessionId <= 0) throw new IllegalArgumentException("ID має бути додатним");
        this.id = id; this.sessionId = sessionId; setCustomer(customer); setPrice(price);
    }
    public long getId() { return id; }
    public long getSessionId() { return sessionId; }
    public String getCustomer() { return customer; }
    public void setCustomer(String customer) {
        if (customer == null || customer.isBlank()) throw new IllegalArgumentException("Вкажіть покупця");
        this.customer = customer.strip();
    }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = Session.money(price); }
    public BigDecimal refundAmount() { return price; }
    @Override public boolean equals(Object o) { return o instanceof Ticket t && id == t.id; }
    @Override public int hashCode() { return Long.hashCode(id); }
}
