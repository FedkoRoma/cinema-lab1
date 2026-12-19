package ua.edu.cinema;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;

public class CinemaFileServiceTest {
    private Cinema sample() {
        Cinema c=new Cinema("Тест\tКіно");
        c.createSession("Z",LocalDateTime.of(2027,1,2,18,0),3,new BigDecimal("12.50"));
        c.createSession("A",LocalDateTime.of(2027,1,1,18,0),3,new BigDecimal("10"));
        c.buyTickets(1,2,"Іван\nПетренко"); return c;
    }
    private String exported(CinemaFileService.Sort sort) throws Exception {
        TextStorage mock=mock(TextStorage.class); Path p=Path.of("test.txt");
        new CinemaFileService(mock).exportData(sample(),p,sort);
        ArgumentCaptor<String> data=ArgumentCaptor.forClass(String.class);
        verify(mock).write(eq(p),data.capture()); return data.getValue();
    }
    @Test public void testMockExportSortedByMovie() throws Exception { assertTrue(exported(CinemaFileService.Sort.MOVIE).split("\\R")[1].startsWith("S\t2\t")); }
    @Test public void testMockExportSortedByStart() throws Exception { assertTrue(exported(CinemaFileService.Sort.START).split("\\R")[1].startsWith("S\t2\t")); }
    @Test public void testMockExportSortedById() throws Exception { assertTrue(exported(CinemaFileService.Sort.ID).split("\\R")[1].startsWith("S\t1\t")); }
    @Test public void testMockImportRoundTrip() throws Exception {
        TextStorage mock=mock(TextStorage.class); Path p=Path.of("test.txt"); String data = exported(CinemaFileService.Sort.MOVIE); when(mock.read(p)).thenReturn(data);
        Cinema c=new CinemaFileService(mock).importData(p); verify(mock).read(p);
        assertEquals("Тест\tКіно",c.getName()); assertEquals(2,c.sold(1)); assertEquals(new BigDecimal("25.00"),c.revenue(1));
        assertEquals("Іван\nПетренко",c.getTicket(1).getCustomer()); assertEquals(3L,c.createTicket(2,"Новий").getId());
    }
    @Test public void testMockReadFailure() throws Exception {
        TextStorage mock=mock(TextStorage.class); Path p=Path.of("missing"); when(mock.read(p)).thenThrow(new IOException("missing"));
        try { new CinemaFileService(mock).importData(p); fail(); } catch(IOException expected) { assertEquals("missing",expected.getMessage()); }
    }
    @Test public void testMockWriteFailure() throws Exception {
        TextStorage mock=mock(TextStorage.class); doThrow(new IOException("denied")).when(mock).write(any(),anyString());
        try { new CinemaFileService(mock).exportData(sample(),Path.of("file"),CinemaFileService.Sort.ID); fail(); } catch(IOException expected) { assertEquals("denied",expected.getMessage()); }
    }
    @Test public void testMalformedImport() throws Exception { rejects("broken"); }
    @Test public void testDuplicateSessionImport() throws Exception { String s=exported(CinemaFileService.Sort.ID); rejects(s + s.split("\\R")[1] + "\n"); }
    @Test public void testOrphanTicketImport() throws Exception { rejects("CINEMA1\tVGVzdA==\nT\t1\t99\tQQ==\t10.00\n"); }
    private void rejects(String data) throws Exception {
        TextStorage mock=mock(TextStorage.class); when(mock.read(any())).thenReturn(data);
        try { new CinemaFileService(mock).importData(Path.of("file")); fail(); } catch(IOException expected) { assertTrue(expected.getMessage().contains("Некоректний файл")); }
    }
    @Test public void testRealFileRoundTrip() throws Exception {
        Path p=Files.createTempFile("cinema-", ".txt");
        try { CinemaFileService service=new CinemaFileService(new FileTextStorage()); service.exportData(sample(),p,CinemaFileService.Sort.START); assertEquals(2,service.importData(p).sold(1)); }
        finally { Files.deleteIfExists(p); }
    }
}


