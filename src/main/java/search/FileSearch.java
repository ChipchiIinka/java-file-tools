package search;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

/**
 * Многопоточный поиск текста в файлах файловой системы.
 * Обход дерева каталогов выполняется в главном потоке, а проверка
 * содержимого каждого файла — параллельно в пуле потоков.
 */
public class FileSearch {

    private final String searchText;
    private final int threadCount;

    public FileSearch(String searchText) {
        this(searchText, Runtime.getRuntime().availableProcessors());
    }

    public FileSearch(String searchText, int threadCount) {
        this.searchText = searchText;
        this.threadCount = Math.max(1, threadCount);
    }

    public List<Path> search(Path root) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Path>> futures = new ArrayList<>();

        try (Stream<Path> paths = Files.walk(root)) {
            paths.filter(Files::isRegularFile)
                 .forEach(p -> futures.add(executor.submit(() -> containsText(p) ? p : null)));
        } catch (IOException | UncheckedIOException e) {
            System.err.println("Ошибка при обходе папки: " + e.getMessage());
        }

        List<Path> results = new ArrayList<>();
        for (Future<Path> f : futures) {
            try {
                Path p = f.get();
                if (p != null) {
                    results.add(p);
                }
            } catch (Exception ignored) {
            }
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return results;
    }

    private boolean containsText(Path file) {
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains(searchText)) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }
}
