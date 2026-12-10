package org.delcom.ifs25017springbootkopicraft.adapter.ai;

import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import java.util.Map;

/** Pembaca field bertipe dari objek JSON hasil AI. */
final class AiFields {
    private AiFields() {
    }

    static String text(Map<String, Object> m, String key, boolean required) {
        Object v = m.get(key);
        if (v == null) {
            if (required) {
                throw new ValidationException("Field '" + key + "' tidak ada pada keluaran AI");
            }
            return null;
        }
        return String.valueOf(v);
    }

    static int integer(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof Number n)) {
            throw new ValidationException("Field '" + key + "' pada keluaran AI harus berupa angka");
        }
        return (int) Math.round(n.doubleValue());
    }
}
