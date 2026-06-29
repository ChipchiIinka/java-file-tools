package archiver;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Точка входа для задачи №2 — простого ZIP-архиватора.
 * Поддерживаются команды: pack, unpack, list, help.
 */
public class ZipArchiverApp {

    public static void main(String[] args) {
        if (args.length == 0
                || args[0].equalsIgnoreCase("help")
                || args[0].equals("-h")
                || args[0].equals("--help")
                || args[0].equals("/?")) {
            printHelp();
            return;
        }

        try {
            String command = args[0].toLowerCase();
            switch (command) {
                case "pack":
                    handlePack(args);
                    break;
                case "unpack":
                    handleUnpack(args);
                    break;
                case "list":
                    handleList(args);
                    break;
                default:
                    System.err.println("Неизвестная команда: " + command);
                    System.err.println();
                    printHelp();
                    System.exit(1);
            }
        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void handlePack(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Использование: pack <archive.zip> <файл/папка>");
            System.exit(1);
        }
        Path archive = Paths.get(args[1]);
        List<Path> sources = new ArrayList<>();
        for (int i = 2; i < args.length; i++) {
            sources.add(Paths.get(args[i]));
        }
        System.out.println("Создание архива: " + archive.toAbsolutePath());
        ZipArchiver.pack(archive, sources);
        System.out.println();
        System.out.println("Готово. Архив: " + archive.toAbsolutePath());
    }

    private static void handleUnpack(String[] args) throws IOException {
        if (args.length < 3) {
            System.err.println("Использование: unpack <archive.zip> <папка назначения>");
            System.exit(1);
        }
        Path archive = Paths.get(args[1]);
        Path target = Paths.get(args[2]);
        System.out.println("Распаковка архива: " + archive.toAbsolutePath());
        System.out.println("В папку          : " + target.toAbsolutePath());
        ZipArchiver.unpack(archive, target);
        System.out.println();
        System.out.println("Готово.");
    }

    private static void handleList(String[] args) throws IOException {
        if (args.length < 2) {
            System.err.println("Использование: list <archive.zip>");
            System.exit(1);
        }
        ZipArchiver.list(Paths.get(args[1]));
    }

    private static void printHelp() {
        System.out.println("ZIP-архиватор — простой архиватор на стандартных средствах Java");
        System.out.println();
        System.out.println("Использование:");
        System.out.println("  pack   <archive.zip> <файл/папка>...      Создать ZIP-архив");
        System.out.println("  unpack <archive.zip> <папка назначения>   Распаковать архив в указанную папку");
        System.out.println("  list   <archive.zip>                      Показать содержимое архива");
        System.out.println("  help                                      Показать эту справку");
        System.out.println();
        System.out.println("Примеры:");
        System.out.println("  zip pack out.zip test-data/archive-source");
        System.out.println("  zip list out.zip");
        System.out.println("  zip unpack out.zip extracted");
    }
}
