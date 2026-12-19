package ua.edu.cinema;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Scanner;

/** Консоль відповідає лише за введення та виведення. */
public final class Main {
    private final Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
    private Cinema cinema = new Cinema("Кінотеатр «Прем'єра»");
    private final CinemaFileService files = new CinemaFileService(new FileTextStorage());
    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        new Main().run();
    }
    private String ask(String label) { System.out.print(label + ": "); return input.nextLine(); }
    private long id(String label) { return Long.parseLong(ask(label)); }
    private int number(String label) { return Integer.parseInt(ask(label)); }
    private BigDecimal price() { return new BigDecimal(ask("Ціна, грн (наприклад 150.00)").replace(',', '.')); }
    private void run() {
        cinema.createSession("Інтерстеллар", LocalDateTime.of(2027, 1, 10, 18, 0), 80, new BigDecimal("150.00"));
        cinema.createSession("Мавка", LocalDateTime.of(2027, 1, 10, 16, 0), 50, new BigDecimal("120.00"));
        while (true) {
            System.out.println("\n=== " + cinema.getName() + " ===\n1 Сеанси | 2 Додати сеанс | 3 Змінити сеанс | 4 Видалити сеанс"
                    + "\n5 Купити квитки | 6 Квитки | 7 Додати квиток | 8 Змінити квиток | 9 Видалити квиток"
                    + "\n10 Статистика | 11 Експорт | 12 Імпорт (замінює поточні дані) | 0 Вихід");
            try {
                if (!input.hasNextLine()) return;
                switch (number("Команда")) {
                    case 0: return;
                    case 1: showSessions(); break;
                    case 2: editSession(false); break;
                    case 3: editSession(true); break;
                    case 4: cinema.deleteSession(id("ID сеансу")); break;
                    case 5: {
                        long sid = id("ID сеансу"); int count = number("Кількість"); String customer = ask("Покупець");
                        System.out.println("До сплати: " + cinema.buyTickets(sid, count, customer) + " грн"); break;
                    }
                    case 6: cinema.getTickets().forEach(t -> System.out.printf("#%d | сеанс %d | %s | %s грн%n", t.getId(), t.getSessionId(), t.getCustomer(), t.getPrice())); break;
                    case 7: System.out.println("Створено квиток #" + cinema.createTicket(id("ID сеансу"), ask("Покупець")).getId()); break;
                    case 8: { long tid = id("ID квитка"); String customer = ask("Покупець"); cinema.updateTicket(tid, customer, price()); break; }
                    case 9: System.out.println("Сума повернення: " + cinema.deleteTicket(id("ID квитка")) + " грн"); break;
                    case 10: showSessions(); break;
                    case 11: {
                        Path path = Path.of(ask("Шлях до файлу"));
                        int sort = number("Сортування: 1 ID, 2 назва фільму, 3 дата");
                        if (sort < 1 || sort > 3) throw new IllegalArgumentException("Оберіть 1-3");
                        files.exportData(cinema, path, CinemaFileService.Sort.values()[sort - 1]);
                        System.out.println("Експортовано"); break;
                    }
                    case 12: {
                        Path path = Path.of(ask("Шлях до файлу"));
                        if (ask("Замінити всі поточні дані? Введіть так").equalsIgnoreCase("так")) {
                            cinema = files.importData(path); System.out.println("Імпортовано");
                        } break;
                    }
                    default: System.out.println("Невідома команда");
                }
            } catch (IOException | RuntimeException e) {
                System.out.println("Помилка: " + e.getMessage());
                if (!input.hasNextLine()) return;
            }
        }
    }
    private void editSession(boolean update) {
        long sid = update ? id("ID сеансу") : 0;
        String movie = ask("Назва фільму");
        LocalDateTime start = LocalDateTime.parse(ask("Дата і час, формат 2027-01-10T18:00"));
        int capacity = number("Кількість місць"); BigDecimal value = price();
        if (update) cinema.updateSession(sid, movie, start, capacity, value);
        else System.out.println("Створено сеанс #" + cinema.createSession(movie, start, capacity, value).getId());
    }
    private void showSessions() {
        cinema.getSessions().forEach(s -> System.out.printf("#%d | %s | %s | ціна %s грн | місць %d | продано %d | доступно %d | виручка %s грн%n",
                s.getId(), s.getMovie(), s.getStart(), s.getPrice(), s.getCapacity(), cinema.sold(s.getId()), cinema.available(s.getId()), cinema.revenue(s.getId())));
    }
}
