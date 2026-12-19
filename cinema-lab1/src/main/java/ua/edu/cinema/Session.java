package ua.edu.cinema;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

/** Сеанс: місткість та ціна для нових покупок. */
public final class Session {
    private final long id;
    private String movie;
    private LocalDateTime start;
    private int capacity;
    private BigDecimal price;
    public Session(long id, String movie, LocalDateTime start, int capacity, BigDecimal price) {
        if (id <= 0) throw new IllegalArgumentException("ID має бути додатним");
        this.id = id; setMovie(movie); setStart(start); setCapacity(capacity); setPrice(price);
    }
    public long getId() { return id; }
    public String getMovie() { return movie; }
    public void setMovie(String movie) {
        if (movie == null || movie.isBlank()) throw new IllegalArgumentException("Порожня назва фільму");
        this.movie = movie.strip();
    }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = Objects.requireNonNull(start, "Дата обов'язкова"); }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("Місткість має бути додатною");
        this.capacity = capacity;
    }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = money(price); }
    static BigDecimal money(BigDecimal value) {
        if (value == null || value.signum() < 0) throw new IllegalArgumentException("Ціна не може бути від'ємною");
        return value.setScale(2, RoundingMode.UNNECESSARY);
    }
    public int availableSeats(int sold) {
        if (sold < 0 || sold > capacity) throw new IllegalArgumentException("Некоректна кількість проданих квитків");
        return capacity - sold;
    }
    public BigDecimal calculateTotal(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Кількість має бути додатною");
        return price.multiply(BigDecimal.valueOf(quantity));
    }
    @Override public boolean equals(Object o) { return o instanceof Session s && id == s.id; }
    @Override public int hashCode() { return Long.hashCode(id); }
}
