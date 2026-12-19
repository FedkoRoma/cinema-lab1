package ua.edu.cinema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/** Власник даних та бізнес-операцій. Назовні повертаються копії сутностей. */
public final class Cinema {
    private String name;
    private final Map<Long, Session> sessions = new LinkedHashMap<>();
    private final Map<Long, Ticket> tickets = new LinkedHashMap<>();
    private long nextSession = 1, nextTicket = 1;
    public Cinema(String name) { setName(name); }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Вкажіть назву кінотеатру");
        this.name = name.strip();
    }
    public Session createSession(String movie, LocalDateTime start, int capacity, BigDecimal price) {
        Session s = new Session(nextSession, movie, start, capacity, price);
        sessions.put(nextSession++, s); return copy(s);
    }
    public Session getSession(long id) { return copy(requireSession(id)); }
    private Session requireSession(long id) {
        Session s = sessions.get(id);
        if (s == null) throw new IllegalArgumentException("Сеанс не знайдено: " + id);
        return s;
    }
    public List<Session> getSessions() { return sessions.values().stream().map(Cinema::copy).toList(); }
    public List<Ticket> getTickets() { return tickets.values().stream().map(Cinema::copy).toList(); }
    public Ticket getTicket(long id) {
        Ticket t = tickets.get(id);
        if (t == null) throw new IllegalArgumentException("Квиток не знайдено: " + id);
        return copy(t);
    }
    public void updateSession(long id, String movie, LocalDateTime start, int capacity, BigDecimal price) {
        requireSession(id);
        Session replacement = new Session(id, movie, start, capacity, price);
        replacement.availableSeats(sold(id));
        sessions.put(id, replacement);
    }
    public void deleteSession(long id) {
        requireSession(id);
        if (sold(id) != 0) throw new IllegalArgumentException("Спочатку видаліть квитки цього сеансу");
        sessions.remove(id);
    }
    public int sold(long sessionId) {
        requireSession(sessionId);
        return (int) tickets.values().stream().filter(t -> t.getSessionId() == sessionId).count();
    }
    public int available(long id) { return requireSession(id).availableSeats(sold(id)); }
    public BigDecimal revenue(long id) {
        requireSession(id);
        return tickets.values().stream().filter(t -> t.getSessionId() == id)
                .map(Ticket::getPrice).reduce(new BigDecimal("0.00"), BigDecimal::add);
    }
    /** Валідація всього замовлення до зміни стану: частковий продаж неможливий. */
    public BigDecimal buyTickets(long sessionId, int quantity, String customer) {
        Session s = requireSession(sessionId);
        BigDecimal total = s.calculateTotal(quantity);
        new Ticket(nextTicket, sessionId, customer, s.getPrice());
        if (quantity > available(sessionId)) throw new IllegalArgumentException("Недостатньо вільних місць");
        for (int i = 0; i < quantity; i++) {
            tickets.put(nextTicket, new Ticket(nextTicket, sessionId, customer, s.getPrice())); nextTicket++;
        }
        return total;
    }
    public Ticket createTicket(long sessionId, String customer) {
        long id = nextTicket; buyTickets(sessionId, 1, customer); return getTicket(id);
    }
    public void updateTicket(long id, String customer, BigDecimal price) {
        Ticket old = getTicket(id);
        tickets.put(id, new Ticket(id, old.getSessionId(), customer, price));
    }
    public BigDecimal deleteTicket(long id) {
        Ticket t = getTicket(id); tickets.remove(id); return t.refundAmount();
    }
    // Імпорт перевіряє зв'язки та місткість, зберігає оригінальні ID.
    void restoreSession(Session s) {
        if (sessions.containsKey(s.getId())) throw new IllegalArgumentException("Повторний ID сеансу");
        sessions.put(s.getId(), copy(s)); nextSession = Math.max(nextSession, Math.addExact(s.getId(), 1));
    }
    void restoreTicket(Ticket t) {
        if (tickets.containsKey(t.getId()) || available(t.getSessionId()) == 0)
            throw new IllegalArgumentException("Повторний ID квитка або переповнений сеанс");
        tickets.put(t.getId(), copy(t)); nextTicket = Math.max(nextTicket, Math.addExact(t.getId(), 1));
    }
    private static Session copy(Session s) { return new Session(s.getId(), s.getMovie(), s.getStart(), s.getCapacity(), s.getPrice()); }
    private static Ticket copy(Ticket t) { return new Ticket(t.getId(), t.getSessionId(), t.getCustomer(), t.getPrice()); }
    @Override public boolean equals(Object o) { return o instanceof Cinema c && name.equals(c.name); }
    @Override public int hashCode() { return name.hashCode(); }
}
