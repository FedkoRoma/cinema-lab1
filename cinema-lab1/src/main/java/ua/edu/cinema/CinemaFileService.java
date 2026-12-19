package ua.edu.cinema;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

/** Версійований текстовий формат; рядки кодуються Base64 (UTF-8). */
public final class CinemaFileService {
    public enum Sort { ID, MOVIE, START }
    private final TextStorage storage;
    public CinemaFileService(TextStorage storage) { this.storage = Objects.requireNonNull(storage); }
    private static String enc(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
    private static String dec(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
    public void exportData(Cinema cinema, Path path, Sort sort) throws IOException {
        Comparator<Session> comparator = switch (sort) {
            case ID -> Comparator.comparingLong(Session::getId);
            case MOVIE -> Comparator.comparing(Session::getMovie).thenComparingLong(Session::getId);
            case START -> Comparator.comparing(Session::getStart).thenComparingLong(Session::getId);
        };
        StringBuilder b = new StringBuilder("CINEMA1\t" + enc(cinema.getName()) + "\n");
        cinema.getSessions().stream().sorted(comparator).forEach(s -> b.append("S\t").append(s.getId()).append('\t')
                .append(enc(s.getMovie())).append('\t').append(s.getStart()).append('\t')
                .append(s.getCapacity()).append('\t').append(s.getPrice()).append('\n'));
        cinema.getTickets().stream().sorted(Comparator.comparingLong(Ticket::getId)).forEach(t -> b.append("T\t")
                .append(t.getId()).append('\t').append(t.getSessionId()).append('\t')
                .append(enc(t.getCustomer())).append('\t').append(t.getPrice()).append('\n'));
        storage.write(path, b.toString());
    }
    /** Побудова нового об'єкта: помилка не змінює чинний кінотеатр. */
    public Cinema importData(Path path) throws IOException {
        String[] lines = storage.read(path).split("\\R");
        try {
            String[] header = lines[0].split("\t", -1);
            if (header.length != 2 || !header[0].equals("CINEMA1")) throw new IllegalArgumentException("Невідомий формат");
            Cinema result = new Cinema(dec(header[1]));
            List<Ticket> tickets = new ArrayList<>();
            for (int i = 1; i < lines.length; i++) {
                String[] f = lines[i].split("\t", -1);
                if (f[0].equals("S") && f.length == 6)
                    result.restoreSession(new Session(Long.parseLong(f[1]), dec(f[2]), LocalDateTime.parse(f[3]), Integer.parseInt(f[4]), new BigDecimal(f[5])));
                else if (f[0].equals("T") && f.length == 5)
                    tickets.add(new Ticket(Long.parseLong(f[1]), Long.parseLong(f[2]), dec(f[3]), new BigDecimal(f[4])));
                else throw new IllegalArgumentException("Некоректний рядок " + (i + 1));
            }
            tickets.forEach(result::restoreTicket);
            return result;
        } catch (RuntimeException e) { throw new IOException("Некоректний файл: " + e.getMessage(), e); }
    }
}
