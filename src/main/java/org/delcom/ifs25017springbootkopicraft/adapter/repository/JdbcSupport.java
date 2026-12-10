package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementSetter;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/** Insert dengan pengambilan ID hasil generate (kompatibel PostgreSQL dan H2). */
final class JdbcSupport {
    private JdbcSupport() {
    }

    static int insert(JdbcTemplate jdbc, String sql, PreparedStatementSetter setter) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[] {"id"});
            setter.setValues(ps);
            return ps;
        }, keys);
        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("ID hasil insert tidak tersedia");
        }
        return key.intValue();
    }

    static Timestamp ts(LocalDateTime t) {
        return Timestamp.valueOf(t == null ? LocalDateTime.now() : t);
    }
}
