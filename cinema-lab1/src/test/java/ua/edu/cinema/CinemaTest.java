package ua.edu.cinema;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CinemaTest {
    private Cinema c;
    @BeforeEach void setUp() { c = new Cinema("Тест"); c.createSession("Фільм", LocalDateTime.of(2027,1,1,18,0), 3, new BigDecimal("10.50")); }
    private void rejects(Runnable action) {
        try { action.run(); fail("Очікувався виняток"); } catch (IllegalArgumentException expected) { }
    }
    @Test public void testPurchaseTotalAndCounters() { assertEquals(new BigDecimal("21.00"), c.buyTickets(1,2,"Іван")); assertEquals(2,c.sold(1)); assertEquals(1,c.available(1)); }
    @Test public void testOverbookingIsAtomic() { rejects(() -> c.buyTickets(1,4,"Іван")); assertEquals(0,c.sold(1)); }
    @Test public void testZeroQuantity() { rejects(() -> c.buyTickets(1,0,"Іван")); }
    @Test public void testNegativeQuantity() { rejects(() -> c.buyTickets(1,-1,"Іван")); }
    @Test public void testEmptyCustomerIsAtomic() { rejects(() -> c.buyTickets(1,2," ")); assertEquals(0,c.sold(1)); }
    @Test public void testMissingSession() { rejects(() -> c.buyTickets(99,1,"Іван")); }
    @Test public void testDeleteTicketReleasesSeat() { Ticket t=c.createTicket(1,"Іван"); assertEquals(new BigDecimal("10.50"),c.deleteTicket(t.getId())); assertEquals(3,c.available(1)); }
    @Test public void testUpdateTicketAndRevenue() { Ticket t=c.createTicket(1,"Іван"); c.updateTicket(t.getId(),"Олена",new BigDecimal("8")); assertEquals("Олена",c.getTicket(t.getId()).getCustomer()); assertEquals(new BigDecimal("8.00"),c.revenue(1)); }
    @Test public void testCannotShrinkBelowSold() { c.buyTickets(1,2,"Іван"); rejects(() -> c.updateSession(1,"Фільм",c.getSession(1).getStart(),1,new BigDecimal("10"))); assertEquals(3,c.getSession(1).getCapacity()); }
    @Test public void testDeleteSessionWithTicketsRejected() { c.createTicket(1,"Іван"); rejects(() -> c.deleteSession(1)); }
    @Test public void testSessionCrud() { c.updateSession(1,"Новий",c.getSession(1).getStart(),5,new BigDecimal("20")); assertEquals("Новий",c.getSession(1).getMovie()); c.deleteSession(1); assertTrue(c.getSessions().isEmpty()); }
    @Test public void testPriceChangePreservesSoldPrice() { c.createTicket(1,"Іван"); c.updateSession(1,"Фільм",c.getSession(1).getStart(),3,new BigDecimal("20")); assertEquals(new BigDecimal("10.50"),c.revenue(1)); }
    @Test public void testSessionBusinessLogic() { assertEquals(2,c.getSession(1).availableSeats(1)); assertEquals(new BigDecimal("31.50"),c.getSession(1).calculateTotal(3)); }
    @Test public void testInvalidPriceAndCapacity() { rejects(() -> c.getSession(1).setPrice(new BigDecimal("-1"))); rejects(() -> c.getSession(1).setCapacity(0)); }
    @Test public void testCopiesProtectState() { c.getSession(1).setCapacity(1); assertEquals(3,c.available(1)); }
    @Test public void testEqualsAndHashCode() { Session s=c.getSession(1); assertEquals(s,c.getSession(1)); assertEquals(s.hashCode(),c.getSession(1).hashCode()); Ticket t=c.createTicket(1,"Іван"); assertEquals(t,c.getTicket(t.getId())); assertEquals(t.hashCode(),c.getTicket(t.getId()).hashCode()); assertEquals(c,new Cinema("Тест")); }
}

