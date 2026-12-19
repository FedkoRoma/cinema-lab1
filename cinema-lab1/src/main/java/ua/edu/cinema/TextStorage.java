package ua.edu.cinema;
import java.io.IOException;
import java.nio.file.Path;
/** Межа файлової системи: замінюється мок-об'єктом у тестах. */
public interface TextStorage {
    String read(Path path) throws IOException;
    void write(Path path, String text) throws IOException;
}
