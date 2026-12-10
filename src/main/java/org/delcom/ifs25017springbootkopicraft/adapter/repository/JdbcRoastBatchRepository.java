package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BeanProcess;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastBatch;
import org.delcom.ifs25017springbootkopicraft.domain.entity.RoastLevel;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastBatchRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcRoastBatchRepository implements IRoastBatchRepository {
    private static final RowMapper<RoastBatch> MAPPER = JdbcRoastBatchRepository::map;
    private final JdbcTemplate jdbc;

    public JdbcRoastBatchRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static RoastBatch map(ResultSet rs, int row) throws SQLException {
        return new RoastBatch(rs.getInt("id"), rs.getInt("user_id"), rs.getString("bean_name"),
                rs.getString("origin"), BeanProcess.valueOf(rs.getString("process")),
                rs.getInt("green_weight_g"), rs.getInt("roasted_weight_g"),
                RoastLevel.valueOf(rs.getString("roast_level")), rs.getInt("first_crack_sec"),
                rs.getInt("drop_temp_c"), rs.getInt("duration_sec"), rs.getString("notes"),
                rs.getString("photo_path"), rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public RoastBatch save(RoastBatch b) {
        if (b.getId() == null) {
            b.setId(JdbcSupport.insert(jdbc,
                    "INSERT INTO roast_batches(user_id, bean_name, origin, process, green_weight_g,"
                            + " roasted_weight_g, roast_level, first_crack_sec, drop_temp_c, duration_sec,"
                            + " notes, photo_path, created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
                    ps -> {
                        ps.setInt(1, b.getUserId());
                        ps.setString(2, b.getBeanName());
                        ps.setString(3, b.getOrigin());
                        ps.setString(4, b.getProcess().name());
                        ps.setInt(5, b.getGreenWeightG());
                        ps.setInt(6, b.getRoastedWeightG());
                        ps.setString(7, b.getRoastLevel().name());
                        ps.setInt(8, b.getFirstCrackSec());
                        ps.setInt(9, b.getDropTempC());
                        ps.setInt(10, b.getDurationSec());
                        ps.setString(11, b.getNotes());
                        ps.setString(12, b.getPhotoPath());
                        ps.setTimestamp(13, JdbcSupport.ts(b.getCreatedAt()));
                    }));
        } else {
            jdbc.update("UPDATE roast_batches SET bean_name=?, origin=?, process=?, green_weight_g=?,"
                            + " roasted_weight_g=?, roast_level=?, first_crack_sec=?, drop_temp_c=?,"
                            + " duration_sec=?, notes=?, photo_path=? WHERE id=?",
                    b.getBeanName(), b.getOrigin(), b.getProcess().name(), b.getGreenWeightG(),
                    b.getRoastedWeightG(), b.getRoastLevel().name(), b.getFirstCrackSec(), b.getDropTempC(),
                    b.getDurationSec(), b.getNotes(), b.getPhotoPath(), b.getId());
        }
        return b;
    }

    @Override
    public Optional<RoastBatch> findById(Integer id) {
        return jdbc.query("SELECT * FROM roast_batches WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<RoastBatch> findAll() {
        return jdbc.query("SELECT * FROM roast_batches ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM roast_batches WHERE id=?", id) > 0;
    }

    @Override
    public List<RoastBatch> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM roast_batches WHERE user_id=? ORDER BY id", MAPPER, userId);
    }
}
