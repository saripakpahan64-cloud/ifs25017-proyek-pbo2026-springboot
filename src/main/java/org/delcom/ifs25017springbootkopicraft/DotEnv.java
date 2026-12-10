package org.delcom.ifs25017springbootkopicraft;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Memuat file .env ke System properties agar terbaca oleh placeholder application.yaml. */
public final class DotEnv {
    private DotEnv() {
    }

    public static int load() {
        return load(Path.of(".env"));
    }

    /** Variabel environment OS / -D yang sudah ada tidak ditimpa. Mengembalikan jumlah yang di-set. */
    public static int load(Path file) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        int count = 0;
        try {
            for (String raw : Files.readAllLines(file)) {
                String line = raw.trim();
                int eq = line.indexOf('=');
                if (line.isEmpty() || line.startsWith("#") || eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String value = unquote(line.substring(eq + 1).trim());
                if (System.getenv(key) == null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                    count++;
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return count;
    }

    private static String unquote(String v) {
        if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }
}
