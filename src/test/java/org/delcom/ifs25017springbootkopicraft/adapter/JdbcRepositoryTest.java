package org.delcom.ifs25017springbootkopicraft.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25017springbootkopicraft.adapter.repository.*;
import org.delcom.ifs25017springbootkopicraft.domain.entity.*;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

/** Tes repository JDBC memakai H2 in-memory (mode PostgreSQL). */
class JdbcRepositoryTest {
    JdbcUserRepository users;
    JdbcRoastBatchRepository batches;
    JdbcBrewRecipeRepository recipes;

    @BeforeEach
    void initializeRepositories() {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        new SchemaInitializer(jdbc).init();
        new SchemaInitializer(jdbc).init(); // idempoten
        users = new JdbcUserRepository(jdbc);
        batches = new JdbcRoastBatchRepository(jdbc);
        recipes = new JdbcBrewRecipeRepository(jdbc);
    }

    User newUser(String username) {
        return users.save(new User(null, username, "Nama", "hash", Role.USER, null, LocalDateTime.now()));
    }

    RoastBatch newBatch(int userId, String name) {
        return batches.save(new RoastBatch(null, userId, name, "Ethiopia", BeanProcess.NATURAL, 1000, 840,
                RoastLevel.LIGHT, 420, 205, 690, "cat", "f.png", LocalDateTime.now()));
    }

    @Test
    void userCrud() {
        User u = newUser("budi");
        assertNotNull(u.getId());
        assertEquals("budi", users.findByUsername("BUDI").get().getUsername());
        assertTrue(users.findByUsername("zzz").isEmpty());
        u.setName("Baru");
        u.setPhotoPath("p.png");
        users.save(u);
        assertEquals("Baru", users.findById(u.getId()).get().getName());
        assertEquals("p.png", users.findById(u.getId()).get().getPhotoPath());
        assertEquals(1, users.findAll().size());
        assertTrue(users.findById(99).isEmpty());
        assertTrue(users.deleteById(u.getId()));
        assertFalse(users.deleteById(u.getId()));
    }

    @Test
    void batchCrud() {
        User u = newUser("a");
        RoastBatch b = newBatch(u.getId(), "Guji");
        RoastBatch loaded = batches.findById(b.getId()).get();
        assertEquals("Guji", loaded.getBeanName());
        assertEquals(BeanProcess.NATURAL, loaded.getProcess());
        assertEquals(16.0, loaded.weightLossPercent(), 0.0001);
        RoastBatch updated = batches.save(new RoastBatch(b.getId(), u.getId(), "Baru", null, BeanProcess.HONEY, 900,
                700, RoastLevel.DARK, 400, 230, 700, null, null, loaded.getCreatedAt()));
        assertEquals("Baru", batches.findById(updated.getId()).get().getBeanName());
        assertNull(batches.findById(updated.getId()).get().getPhotoPath());
        assertEquals(1, batches.findByUserId(u.getId()).size());
        assertEquals(0, batches.findByUserId(999).size());
        assertEquals(1, batches.findAll().size());
        assertTrue(batches.deleteById(b.getId()));
        assertFalse(batches.deleteById(b.getId()));
    }

    @Test
    void recipeCrudAndDetach() {
        User u = newUser("a");
        RoastBatch b = newBatch(u.getId(), "Guji");
        BrewRecipe linked = recipes.save(new BrewRecipe(null, u.getId(), b.getId(), BrewMethod.V60, 15, 240, 93,
                "medium", 180, "Bloom", "floral", LocalDateTime.now()));
        BrewRecipe free = recipes.save(new BrewRecipe(null, u.getId(), null, BrewMethod.ESPRESSO, 18, 36, 93,
                "fine", 28, "Tamp", null, LocalDateTime.now()));
        assertEquals(b.getId(), recipes.findById(linked.getId()).get().getBatchId());
        assertNull(recipes.findById(free.getId()).get().getBatchId());
        assertEquals(2, recipes.findByUserId(u.getId()).size());
        assertEquals(2, recipes.findAll().size());
        recipes.save(new BrewRecipe(linked.getId(), u.getId(), null, BrewMethod.AEROPRESS, 15, 225, 90, "medium",
                120, "Press", "manis", linked.getCreatedAt()));
        assertEquals(BrewMethod.AEROPRESS, recipes.findById(linked.getId()).get().getMethod());
        recipes.save(new BrewRecipe(linked.getId(), u.getId(), b.getId(), BrewMethod.AEROPRESS, 15, 225, 90, "medium",
                120, "Press", "manis", linked.getCreatedAt()));
        assertEquals(1, recipes.detachBatch(b.getId()));
        assertTrue(batches.deleteById(b.getId()));
        assertTrue(recipes.findById(99).isEmpty());
        assertTrue(recipes.deleteById(free.getId()));
        assertFalse(recipes.deleteById(free.getId()));
    }

    @org.junit.jupiter.api.Test
    void initWithRetryHandlesFailureAndSuccess() {
        org.springframework.jdbc.core.JdbcTemplate bad = org.mockito.Mockito.mock(org.springframework.jdbc.core.JdbcTemplate.class);
        org.mockito.Mockito.doThrow(new RuntimeException("down", new IllegalStateException("database unavailable")))
                .when(bad).execute(org.mockito.ArgumentMatchers.anyString());
        org.junit.jupiter.api.Assertions.assertFalse(new SchemaInitializer(bad).initWithRetry(2, 1));
        Thread.currentThread().interrupt();
        org.junit.jupiter.api.Assertions.assertFalse(new SchemaInitializer(bad).initWithRetry(2, 1));
        Thread.interrupted();
        org.junit.jupiter.api.Assertions.assertTrue(new SchemaInitializer(new JdbcTemplate(new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "")))
                .initWithRetry(1, 1));
    }
}
