package ua.edu.cinema;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
public final class FileTextStorage implements TextStorage {
    public String read(Path path) throws IOException { return Files.readString(path, StandardCharsets.UTF_8); }
    public void write(Path path, String text) throws IOException { Files.writeString(path, text, StandardCharsets.UTF_8); }
}
