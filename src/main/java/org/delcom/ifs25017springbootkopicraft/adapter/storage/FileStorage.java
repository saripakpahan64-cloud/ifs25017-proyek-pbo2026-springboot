package org.delcom.ifs25017springbootkopicraft.adapter.storage;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Penyimpanan file lokal; file dilayani publik lewat /uploads/**. */
public class FileStorage {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");
    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path root() {
        return root;
    }

    /** Menyimpan byte gambar dan mengembalikan nama file tersimpan (relatif terhadap root). */
    public String save(String originalName, byte[] data) {
        if (data == null || data.length == 0) {
            throw new ValidationException("File kosong");
        }
        if (data.length > MAX_BYTES) {
            throw new ValidationException("Ukuran file maksimal 5 MB");
        }
        String ext = extension(originalName);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format gambar harus png, jpg, jpeg, gif, atau webp");
        }
        String stored = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(stored), data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return stored;
    }

    public boolean delete(String storedName) {
        if (storedName == null || storedName.isBlank()) {
            return false;
        }
        Path target = root.resolve(storedName).normalize();
        if (!target.startsWith(root)) {
            return false;
        }
        try {
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public boolean exists(String storedName) {
        return storedName != null && !storedName.isBlank() && Files.exists(root.resolve(storedName).normalize());
    }

    /** URL publik untuk <img src>. */
    public String url(String storedName) {
        return storedName == null || storedName.isBlank() ? null : "/uploads/" + storedName;
    }

    private static String extension(String name) {
        if (name == null) {
            return "";
        }
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
