package org.delcom.ifs25017springbootkopicraft.domain;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;

/** Utilitas validasi input mentah (tanpa I/O). */
public final class Validation {
    private Validation() {
    }

    public static int parseInt(String label, String raw) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException(label + " wajib diisi");
        }
        try {
            return Integer.parseInt(raw.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " harus berupa angka bulat");
        }
    }

    public static void requireId(String label, Integer id) {
        if (id == null || id <= 0) {
            throw new ValidationException("ID " + label + " tidak valid");
        }
    }

    public static String requireText(String label, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(label + " tidak boleh kosong");
        }
        return value.trim();
    }

    public static void requirePositive(String label, int value) {
        if (value <= 0) {
            throw new ValidationException(label + " harus lebih besar dari 0");
        }
    }
}
