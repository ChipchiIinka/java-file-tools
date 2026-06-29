package archiver;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Простой ZIP-архиватор на стандартных средствах Java.
 * Поддерживает упаковку файлов и папок (рекурсивно), распаковку
 * и просмотр содержимого архива.
 */
public class ZipArchiver {

    private ZipArchiver() {
    }

    public static void pack(Path archive, List<Path> sources) throws IOException {
        Path parent = archive.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (ZipOutputStream zos = new ZipOutputStream(
                new BufferedOutputStream(Files.newOutputStream(archive)))) {

            for (Path source : sources) {
                if (!Files.exists(source)) {
                    System.err.println("Предупреждение: путь не существует, пропускаем: " + source);
                    continue;
                }
                Path absSource = source.toAbsolutePath().normalize();
                Path base = absSource.getParent();
                if (base == null) {
                    base = absSource;
                }

                if (Files.isDirectory(absSource)) {
                    try (Stream<Path> walk = Files.walk(absSource)) {
                        for (Path p : (Iterable<Path>) walk::iterator) {
                            addEntry(zos, p, base);
                        }
                    }
                } else {
                    addEntry(zos, absSource, base);
                }
            }
        }
    }

    private static void addEntry(ZipOutputStream zos, Path file, Path base) throws IOException {
        Path rel = base.relativize(file);
        String name = rel.toString().replace('\\', '/');
        if (name.isEmpty()) {
            return;
        }

        if (Files.isDirectory(file)) {
            if (!name.endsWith("/")) {
                name += "/";
            }
            zos.putNextEntry(new ZipEntry(name));
            zos.closeEntry();
            return;
        }

        zos.putNextEntry(new ZipEntry(name));
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            in.transferTo(zos);
        }
        zos.closeEntry();
        System.out.println("  + " + name);
    }

    public static void unpack(Path archive, Path target) throws IOException {
        Files.createDirectories(target);
        Path targetAbs = target.toAbsolutePath().normalize();

        try (ZipInputStream zis = new ZipInputStream(
                new BufferedInputStream(Files.newInputStream(archive)))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path resolved = targetAbs.resolve(entry.getName()).normalize();
                if (!resolved.startsWith(targetAbs)) {
                    throw new IOException(
                            "Защита от Zip Slip: запрещённый путь в архиве: " + entry.getName());
                }

                if (entry.isDirectory()) {
                    Files.createDirectories(resolved);
                } else {
                    if (resolved.getParent() != null) {
                        Files.createDirectories(resolved.getParent());
                    }
                    try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(resolved))) {
                        zis.transferTo(out);
                    }
                    System.out.println("  - " + entry.getName());
                }
                zis.closeEntry();
            }
        }
    }

    public static void list(Path archive) throws IOException {
        try (ZipFile zf = new ZipFile(archive.toFile())) {
            System.out.println("Содержимое архива " + archive + ":");
            Enumeration<? extends ZipEntry> entries = zf.entries();
            int count = 0;
            long total = 0;
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                System.out.printf("  %10d  %s%n", e.getSize(), e.getName());
                count++;
                if (e.getSize() > 0) {
                    total += e.getSize();
                }
            }
            System.out.println();
            System.out.println("Всего записей: " + count + ", суммарный размер: " + total + " байт");
        }
    }
}
