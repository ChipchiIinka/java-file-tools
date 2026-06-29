package search;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Точка входа для задачи №1 — многопоточного поиска текста в файловой системе.
 * Аргументы командной строки:
 *   1. Текст для поиска (обязательный)
 *   2. Путь к папке (необязательный, по умолчанию — текущая)
 */
public class FileSearchApp {

    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            return;
        }

        String searchText = args[0];
        Path root = Paths.get(args.length > 1 ? args[1] : ".");

        if (!Files.isDirectory(root)) {
            System.err.println("Ошибка: путь не является папкой: " + root);
            System.exit(1);
        }

        int threads = Runtime.getRuntime().availableProcessors();

        System.out.println("Поиск текста   : \"" + searchText + "\"");
        System.out.println("Корневая папка : " + root.toAbsolutePath());
        System.out.println("Потоков        : " + threads);
        System.out.println();

        long start = System.currentTimeMillis();
        List<Path> results = new FileSearch(searchText, threads).search(root);
        long elapsed = System.currentTimeMillis() - start;

        if (results.isEmpty()) {
            System.out.println("Совпадений не найдено.");
        } else {
            System.out.println("Найдено файлов: " + results.size());
            for (Path p : results) {
                System.out.println("  " + p.toAbsolutePath());
            }
        }
        System.out.println();
        System.out.println("Время выполнения: " + elapsed + " мс");
    }

    private static void printUsage() {
        System.out.println("Многопоточный поиск текста в файлах");
        System.out.println();
        System.out.println("Использование:");
        System.out.println("  main.search <текст> [папка]");
        System.out.println();
        System.out.println("Аргументы:");
        System.out.println("  <текст>  — строка для поиска (обязательный параметр)");
        System.out.println("  [папка]  — корневая папка для обхода (по умолчанию — текущая)");
        System.out.println();
        System.out.println("Пример:");
        System.out.println("  main.search \"Java\" test-data/main.search");
    }
}
