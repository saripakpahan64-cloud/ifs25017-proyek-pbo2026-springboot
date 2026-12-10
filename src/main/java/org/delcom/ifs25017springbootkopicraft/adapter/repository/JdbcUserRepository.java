package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.Role;
import org.delcom.ifs25017springbootkopicraft.domain.entity.User;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IUserRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcUserRepository implements IUserRepository {
    private static final RowMapper<User> MAPPER = JdbcUserRepository::map;
    private final JdbcTemplate jdbc;

    public JdbcUserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static User map(ResultSet rs, int row) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("name"),
                rs.getString("password_hash"), Role.valueOf(rs.getString("role")),
                rs.getString("photo_path"), rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public User save(User u) {
        if (u.getId() == null) {
            u.setId(JdbcSupport.insert(jdbc,
                    "INSERT INTO users(username, name, password_hash, role, photo_path, created_at)"
                            + " VALUES (?,?,?,?,?,?)",
                    ps -> {
                        ps.setString(1, u.getUsername());
                        ps.setString(2, u.getName());
                        ps.setString(3, u.getPasswordHash());
                        ps.setString(4, u.getRole().name());
                        ps.setString(5, u.getPhotoPath());
                        ps.setTimestamp(6, JdbcSupport.ts(u.getCreatedAt()));
                    }));
        } else {
            jdbc.update("UPDATE users SET name=?, password_hash=?, photo_path=? WHERE id=?",
                    u.getName(), u.getPasswordHash(), u.getPhotoPath(), u.getId());
        }
        return u;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return jdbc.query("SELECT * FROM users WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM users WHERE id=?", id) > 0;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jdbc.query("SELECT * FROM users WHERE LOWER(username)=LOWER(?)", MAPPER, username)
                .stream().findFirst();
    }
}
