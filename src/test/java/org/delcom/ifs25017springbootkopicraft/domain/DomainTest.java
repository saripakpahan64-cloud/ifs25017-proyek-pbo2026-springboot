package org.delcom.ifs25017springbootkopicraft.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25017springbootkopicraft.domain.entity.*;
import org.delcom.ifs25017springbootkopicraft.domain.exception.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainTest {
    static RoastBatch batch(int id, String name, int green, int roasted, int fc, int drop, int dur, LocalDateTime at) {
        return new RoastBatch(id, 1, name, "Ethiopia", BeanProcess.NATURAL, green, roasted, RoastLevel.MEDIUM,
                fc, drop, dur, "n", null, at);
    }

    static BrewRecipe recipe(int id, BrewMethod m, int dose, int water, int temp, int sec, LocalDateTime at) {
        return new BrewRecipe(id, 1, null, m, dose, water, temp, "medium", sec, "steps", "notes", at);
    }

    @Test
    void formulasAreCorrect() {
        RoastBatch b = batch(1, "A", 1000, 840, 540, 205, 690, LocalDateTime.now());
        assertEquals(16.0, b.weightLossPercent(), 0.0001);
        assertEquals((690 - 540) * 100.0 / 690, b.developmentRatio(), 0.0001);
        assertEquals(16.0, recipe(1, BrewMethod.V60, 15, 240, 93, 180, null).brewRatio(), 0.0001);
    }

    @Test
    void roastBatchValidation() {
        LocalDateTime now = LocalDateTime.now();
        batch(1, "A", 1000, 840, 540, 205, 690, now).validate();
        assertThrows(ValidationException.class, () -> batch(1, " ", 1000, 840, 540, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 0, 840, 540, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 0, 540, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 1000, 540, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 840, 700, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 840, 0, 205, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 840, 540, 149, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 840, 540, 261, 690, now).validate());
        assertThrows(ValidationException.class, () -> batch(1, "A", 1000, 840, 540, 205, 0, now).validate());
        assertThrows(ValidationException.class, () -> new RoastBatch(1, 0, "A", "x", BeanProcess.HONEY, 10, 5,
                RoastLevel.DARK, 1, 200, 5, null, null, now).validate());
        assertThrows(ValidationException.class, () -> new RoastBatch(1, 1, "A", "x", null, 10, 5,
                RoastLevel.DARK, 1, 200, 5, null, null, now).validate());
        assertThrows(ValidationException.class, () -> new RoastBatch(1, 1, "A", "x", BeanProcess.HONEY, 10, 5,
                null, 1, 200, 5, null, null, now).validate());
    }

    @Test
    void brewRecipeValidation() {
        LocalDateTime now = LocalDateTime.now();
        recipe(1, BrewMethod.V60, 15, 240, 93, 180, now).validate();
        assertThrows(ValidationException.class, () -> recipe(1, null, 15, 240, 93, 180, now).validate());
        assertThrows(ValidationException.class, () -> recipe(1, BrewMethod.V60, 0, 240, 93, 180, now).validate());
        assertThrows(ValidationException.class, () -> recipe(1, BrewMethod.V60, 15, 0, 93, 180, now).validate());
        assertThrows(ValidationException.class, () -> recipe(1, BrewMethod.V60, 15, 240, 69, 180, now).validate());
        assertThrows(ValidationException.class, () -> recipe(1, BrewMethod.V60, 15, 240, 101, 180, now).validate());
        assertThrows(ValidationException.class, () -> recipe(1, BrewMethod.V60, 15, 240, 93, 0, now).validate());
        assertThrows(ValidationException.class, () -> new BrewRecipe(1, 0, null, BrewMethod.V60, 15, 240, 93, "m", 10, "s", null, now).validate());
        assertThrows(ValidationException.class, () -> new BrewRecipe(1, 1, 0, BrewMethod.V60, 15, 240, 93, "m", 10, "s", null, now).validate());
        assertThrows(ValidationException.class, () -> new BrewRecipe(1, 1, null, BrewMethod.V60, 15, 240, 93, " ", 10, "s", null, now).validate());
        assertThrows(ValidationException.class, () -> new BrewRecipe(1, 1, null, BrewMethod.V60, 15, 240, 93, "m", 10, " ", null, now).validate());
    }

    @Test
    void enumsParseAndFilter() {
        assertEquals(RoastLevel.DARK, RoastLevel.parse(" dark "));
        assertEquals(RoastLevel.LIGHT, RoastLevel.parse("Light"));
        assertThrows(ValidationException.class, () -> RoastLevel.parse("x"));
        assertThrows(ValidationException.class, () -> RoastLevel.parse(null));
        assertEquals(BeanProcess.HONEY, BeanProcess.parse("honey"));
        assertThrows(ValidationException.class, () -> BeanProcess.parse("zzz"));
        assertThrows(ValidationException.class, () -> BeanProcess.parse(null));
        assertEquals(BrewMethod.FRENCH_PRESS, BrewMethod.parse("french press"));
        assertEquals(BrewMethod.MOKA_POT, BrewMethod.parse("MOKA_POT"));
        assertEquals(BrewMethod.V60, BrewMethod.parse("v60"));
        assertThrows(ValidationException.class, () -> BrewMethod.parse("chemex"));
        assertThrows(ValidationException.class, () -> BrewMethod.parse(" "));
        assertTrue(RoastLevelFilter.ALL.matches(RoastLevel.DARK));
        assertTrue(RoastLevelFilter.DARK.matches(RoastLevel.DARK));
        assertFalse(RoastLevelFilter.LIGHT.matches(RoastLevel.DARK));
        assertTrue(BrewMethodFilter.ALL.matches(BrewMethod.V60));
        assertFalse(BrewMethodFilter.ESPRESSO.matches(BrewMethod.V60));
        assertEquals("Moka Pot", BrewMethodFilter.MOKA_POT.label());
        assertEquals("Semua level", RoastLevelFilter.ALL.label());
        assertEquals("Medium", RoastLevel.MEDIUM.label());
        assertEquals("Washed", BeanProcess.WASHED.label());
    }

    @Test
    void sortOptions() {
        LocalDateTime t = LocalDateTime.of(2026, 1, 1, 8, 0);
        List<RoastBatch> bs = new ArrayList<>(List.of(batch(1, "Zeta", 1000, 900, 100, 200, 600, t),
                batch(2, "alpha", 1000, 800, 100, 200, 600, t.plusDays(1)),
                batch(3, "Mid", 1000, 850, 100, 200, 600, t.plusDays(2))));
        bs.sort(SortOption.NEWEST_FIRST.batchComparator());
        assertEquals(3, bs.get(0).getId());
        bs.sort(SortOption.OLDEST_FIRST.batchComparator());
        assertEquals(1, bs.get(0).getId());
        bs.sort(SortOption.NAME_ASC.batchComparator());
        assertEquals(2, bs.get(0).getId());
        bs.sort(SortOption.WEIGHT_LOSS_DESC.batchComparator());
        assertEquals(2, bs.get(0).getId());
        bs.sort(SortOption.METHOD_ASC.batchComparator());
        assertEquals(3, bs.get(0).getId());

        List<BrewRecipe> rs = new ArrayList<>(List.of(recipe(1, BrewMethod.V60, 15, 240, 93, 100, t),
                recipe(2, BrewMethod.AEROPRESS, 15, 240, 93, 300, t.plusDays(1)),
                recipe(3, BrewMethod.ESPRESSO, 15, 240, 93, 30, t.plusDays(2))));
        rs.sort(SortOption.NEWEST_FIRST.recipeComparator());
        assertEquals(3, rs.get(0).getId());
        rs.sort(SortOption.OLDEST_FIRST.recipeComparator());
        assertEquals(1, rs.get(0).getId());
        rs.sort(SortOption.METHOD_ASC.recipeComparator());
        assertEquals(2, rs.get(0).getId());
        rs.sort(SortOption.BREW_TIME_DESC.recipeComparator());
        assertEquals(2, rs.get(0).getId());
        rs.sort(SortOption.NAME_ASC.recipeComparator());
        assertEquals(3, rs.get(0).getId());
        assertEquals(4, SortOption.batchOptions().size());
        assertEquals(4, SortOption.recipeOptions().size());
        assertEquals("Terbaru di atas", SortOption.NEWEST_FIRST.label());
    }

    @Test
    void helpersAndExceptions() {
        assertEquals(PasswordHasher.hash("admin"), PasswordHasher.hash("admin"));
        assertEquals(64, PasswordHasher.hash("admin").length());
        assertEquals("8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918", PasswordHasher.hash("admin"));
        assertEquals(PasswordHasher.hash(""), PasswordHasher.hash(null));
        assertTrue(PasswordHasher.matches("x", PasswordHasher.hash("x")));
        assertFalse(PasswordHasher.matches("y", PasswordHasher.hash("x")));

        assertEquals(1000, Validation.parseInt("Berat", "1,000"));
        assertThrows(ValidationException.class, () -> Validation.parseInt("Berat", "abc"));
        assertThrows(ValidationException.class, () -> Validation.parseInt("Berat", " "));
        assertThrows(ValidationException.class, () -> Validation.parseInt("Berat", null));
        Validation.requireId("x", 1);
        assertThrows(ValidationException.class, () -> Validation.requireId("x", 0));
        assertThrows(ValidationException.class, () -> Validation.requireId("x", null));
        assertEquals("a", Validation.requireText("N", " a "));
        assertThrows(ValidationException.class, () -> Validation.requireText("N", null));
        assertThrows(ValidationException.class, () -> Validation.requireText("N", " "));
        Validation.requirePositive("N", 1);
        assertThrows(ValidationException.class, () -> Validation.requirePositive("N", 0));

        assertTrue(new EntityNotFoundException("Batch", 9).getMessage().contains("9"));
        assertTrue(new ValidationException("x") instanceof DomainException);
        assertNotNull(new DomainException("m", new RuntimeException()).getCause());
    }

    @Test
    void userEntity() {
        User u = new User(null, "a", "A", "h", Role.ADMIN, null, null);
        u.setId(3);
        u.setName("B");
        u.setPasswordHash("h2");
        u.setPhotoPath("p.png");
        assertEquals(3, u.getId());
        assertTrue(u.isAdmin());
        assertEquals("B", u.getName());
        assertEquals("h2", u.getPasswordHash());
        assertEquals("p.png", u.getPhotoPath());
        assertNull(u.getCreatedAt());
        assertFalse(new User(1, "u", "U", "h", Role.USER, null, null).isAdmin());
    }
}
