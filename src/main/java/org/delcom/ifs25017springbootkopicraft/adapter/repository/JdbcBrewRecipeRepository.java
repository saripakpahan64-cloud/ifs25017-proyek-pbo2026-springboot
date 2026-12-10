package org.delcom.ifs25017springbootkopicraft.adapter.repository;

import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewMethod;
import org.delcom.ifs25017springbootkopicraft.domain.entity.BrewRecipe;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewRecipeRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcBrewRecipeRepository implements IBrewRecipeRepository {
    private static final RowMapper<BrewRecipe> MAPPER = JdbcBrewRecipeRepository::map;
    private final JdbcTemplate jdbc;

    public JdbcBrewRecipeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static BrewRecipe map(ResultSet rs, int row) throws SQLException {
        int batch = rs.getInt("batch_id");
        Integer batchId = rs.wasNull() ? null : batch;
        return new BrewRecipe(rs.getInt("id"), rs.getInt("user_id"), batchId,
                BrewMethod.valueOf(rs.getString("method")), rs.getInt("dose_g"), rs.getInt("water_ml"),
                rs.getInt("water_temp_c"), rs.getString("grind_size"), rs.getInt("brew_sec"),
                rs.getString("steps"), rs.getString("flavor_notes"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }

    @Override
    public BrewRecipe save(BrewRecipe r) {
        if (r.getId() == null) {
            r.setId(JdbcSupport.insert(jdbc,
                    "INSERT INTO brew_recipes(user_id, batch_id, method, dose_g, water_ml, water_temp_c,"
                            + " grind_size, brew_sec, steps, flavor_notes, created_at)"
                            + " VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                    ps -> {
                        ps.setInt(1, r.getUserId());
                        if (r.getBatchId() == null) {
                            ps.setNull(2, Types.INTEGER);
                        } else {
                            ps.setInt(2, r.getBatchId());
                        }
                        ps.setString(3, r.getMethod().name());
                        ps.setInt(4, r.getDoseG());
                        ps.setInt(5, r.getWaterMl());
                        ps.setInt(6, r.getWaterTempC());
                        ps.setString(7, r.getGrindSize());
                        ps.setInt(8, r.getBrewSec());
                        ps.setString(9, r.getSteps());
                        ps.setString(10, r.getFlavorNotes());
                        ps.setTimestamp(11, JdbcSupport.ts(r.getCreatedAt()));
                    }));
        } else {
            jdbc.update("UPDATE brew_recipes SET batch_id=?, method=?, dose_g=?, water_ml=?, water_temp_c=?,"
                            + " grind_size=?, brew_sec=?, steps=?, flavor_notes=? WHERE id=?",
                    r.getBatchId(), r.getMethod().name(), r.getDoseG(), r.getWaterMl(), r.getWaterTempC(),
                    r.getGrindSize(), r.getBrewSec(), r.getSteps(), r.getFlavorNotes(), r.getId());
        }
        return r;
    }

    @Override
    public Optional<BrewRecipe> findById(Integer id) {
        return jdbc.query("SELECT * FROM brew_recipes WHERE id=?", MAPPER, id).stream().findFirst();
    }

    @Override
    public List<BrewRecipe> findAll() {
        return jdbc.query("SELECT * FROM brew_recipes ORDER BY id", MAPPER);
    }

    @Override
    public boolean deleteById(Integer id) {
        return jdbc.update("DELETE FROM brew_recipes WHERE id=?", id) > 0;
    }

    @Override
    public List<BrewRecipe> findByUserId(int userId) {
        return jdbc.query("SELECT * FROM brew_recipes WHERE user_id=? ORDER BY id", MAPPER, userId);
    }

    @Override
    public int detachBatch(int batchId) {
        return jdbc.update("UPDATE brew_recipes SET batch_id=NULL WHERE batch_id=?", batchId);
    }
}
