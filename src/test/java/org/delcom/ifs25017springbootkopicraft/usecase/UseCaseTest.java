package org.delcom.ifs25017springbootkopicraft.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25017springbootkopicraft.adapter.ai.InMemoryBrewAiService;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.InMemoryRoastAiService;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.BrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.RoastBatchRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.UserRepository;
import org.delcom.ifs25017springbootkopicraft.domain.PasswordHasher;
import org.delcom.ifs25017springbootkopicraft.domain.entity.*;
import org.delcom.ifs25017springbootkopicraft.domain.exception.*;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewAiService;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastAiService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseCaseTest {
    UserRepository users;
    RoastBatchRepository batches;
    BrewRecipeRepository recipes;
    AuthUseCase auth;
    UserUseCase userUc;
    RoastUseCase roast;
    BrewUseCase brew;
    RoastAiUseCase roastAi;
    BrewAiUseCase brewAi;

    @BeforeEach
    void setUp() {
        users = new UserRepository();
        batches = new RoastBatchRepository();
        recipes = new BrewRecipeRepository();
        auth = new AuthUseCase(users);
        userUc = new UserUseCase(users);
        roast = new RoastUseCase(batches, recipes);
        brew = new BrewUseCase(recipes, batches);
        roastAi = new RoastAiUseCase(new InMemoryRoastAiService(), roast);
        brewAi = new BrewAiUseCase(new InMemoryBrewAiService(), brew, roast);
    }

    static RoastBatchInput input(String name, int green, int roasted, RoastLevel level) {
        return new RoastBatchInput(name, "Ethiopia", BeanProcess.NATURAL, green, roasted, level, 420, 205, 690,
                "catatan", null);
    }

    static BrewRecipeInput rin(Integer batchId, BrewMethod m) {
        return new BrewRecipeInput(batchId, m, 15, 240, 93, " medium-fine ", 180, "Bloom", "floral");
    }

    // ---------- auth & user
    @Test
    void registerLoginSeed() {
        User u = auth.register(" Budi ", "Budi S", "rahasia");
        assertEquals("budi", u.getUsername());
        assertEquals(Role.USER, u.getRole());
        assertNotEquals("rahasia", u.getPasswordHash());
        assertThrows(ValidationException.class, () -> auth.register("budi", "B", "rahasia"));
        assertThrows(ValidationException.class, () -> auth.register("", "B", "rahasia"));
        assertThrows(ValidationException.class, () -> auth.register("x", "", "rahasia"));
        assertThrows(ValidationException.class, () -> auth.register("x", "X", "123"));
        assertThrows(ValidationException.class, () -> auth.register("x", "X", null));
        assertEquals("budi", auth.login("BUDI", "rahasia").getUsername());
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("nobody", "x"));
        assertThrows(ValidationException.class, () -> auth.login(null, "x"));
        assertTrue(auth.seedRoot("admin", "admin"));
        assertFalse(auth.seedRoot("admin", "admin"));
        assertTrue(auth.login("admin", "admin").isAdmin());
        assertFalse(auth.seedRoot("admin", "baru1234"));
        assertTrue(auth.login("admin", "baru1234").isAdmin());
        String updatedAdminHash = auth.login("admin", "baru1234").getPasswordHash();
        assertFalse(auth.seedRoot("admin", null));
        assertEquals(updatedAdminHash, auth.login("admin", "baru1234").getPasswordHash());
        assertFalse(auth.seedRoot("budi", "lain1234"));
        assertEquals(PasswordHasher.hash("rahasia"), auth.login("budi", "rahasia").getPasswordHash());
        assertEquals("budi", auth.login("budi", "rahasia").getUsername());
        assertThrows(ValidationException.class, () -> auth.seedRoot(" ", "x"));
    }

    @Test
    void userUseCase() {
        User b = auth.register("budi", "Budi", "rahasia");
        auth.register("andi", "Andi", "rahasia");
        assertEquals("andi", userUc.list().get(0).getUsername());
        assertEquals("Budi", userUc.get(b.getId()).getName());
        assertThrows(EntityNotFoundException.class, () -> userUc.get(99));
        assertThrows(ValidationException.class, () -> userUc.get(0));
        User up = userUc.updateProfile(b.getId(), "Budi Baru", "passbaru", "f.png");
        assertEquals("Budi Baru", up.getName());
        assertEquals("f.png", up.getPhotoPath());
        assertEquals("Budi Baru", auth.login("budi", "passbaru").getName());
        userUc.updateProfile(b.getId(), "Budi 2", "", null);
        assertEquals("f.png", userUc.get(b.getId()).getPhotoPath());
        userUc.updateProfile(b.getId(), "Budi 3", null, null);
        assertThrows(ValidationException.class, () -> userUc.updateProfile(b.getId(), "Budi", "1", null));
        assertThrows(ValidationException.class, () -> userUc.updateProfile(b.getId(), " ", null, null));
    }

    // ---------- roast
    @Test
    void roastCrudFilterSortSummary() {
        User a = auth.register("a", "A", "pass1");
        User b = auth.register("b", "B", "pass1");
        RoastBatch b1 = roast.create(a.getId(), input("Guji", 1000, 840, RoastLevel.LIGHT));
        RoastBatch b2 = roast.create(a.getId(), input("Aceh", 1000, 800, RoastLevel.DARK));
        roast.create(b.getId(), input("Other", 500, 400, RoastLevel.MEDIUM));

        assertEquals(2, roast.list(a.getId(), null, null, null).size());
        assertEquals(1, roast.list(a.getId(), RoastLevelFilter.DARK, SortOption.NEWEST_FIRST, "").size());
        assertEquals("Aceh", roast.list(a.getId(), RoastLevelFilter.ALL, SortOption.NAME_ASC, null).get(0).getBeanName());
        assertEquals(1, roast.list(a.getId(), RoastLevelFilter.ALL, SortOption.NAME_ASC, "guj").size());
        assertEquals(2, roast.list(a.getId(), RoastLevelFilter.ALL, SortOption.NAME_ASC, "ethio").size());
        assertEquals(0, roast.list(a.getId(), RoastLevelFilter.ALL, SortOption.NAME_ASC, "zzz").size());

        ProductionSummary s = roast.summary(a.getId());
        assertEquals(2, s.totalBatches());
        assertEquals(2000, s.totalGreenWeightG());
        assertEquals(18.0, s.avgWeightLossPercent(), 0.0001);
        assertEquals(0, s.totalRecipes());
        ProductionSummary empty = roast.summary(999);
        assertEquals(0, empty.totalBatches());
        assertEquals(0.0, empty.avgDtrPercent(), 0.0001);

        RoastBatch upd = roast.update(a.getId(), b1.getId(), input("Guji Baru", 1000, 850, RoastLevel.LIGHT));
        assertEquals("Guji Baru", upd.getBeanName());
        assertEquals(b1.getCreatedAt(), upd.getCreatedAt());
        assertThrows(DomainException.class, () -> roast.update(b.getId(), b1.getId(), input("X", 1000, 850, RoastLevel.LIGHT)));
        assertThrows(ValidationException.class, () -> roast.update(a.getId(), b1.getId(), input("X", 1000, 1000, RoastLevel.LIGHT)));
        assertThrows(ValidationException.class, () -> roast.create(a.getId(), input(null, 1000, 800, RoastLevel.LIGHT)));
        assertThrows(EntityNotFoundException.class, () -> roast.get(777));
        assertThrows(DomainException.class, () -> roast.delete(b.getId(), b2.getId()));
        roast.delete(a.getId(), b2.getId());
        assertEquals(1, roast.list(a.getId(), null, null, null).size());
    }

    @Test
    void deleteBatchDetachesRecipes() {
        User a = auth.register("a", "A", "pass1");
        RoastBatch b = roast.create(a.getId(), input("Guji", 1000, 840, RoastLevel.LIGHT));
        BrewRecipe r = brew.create(a.getId(), rin(b.getId(), BrewMethod.V60));
        assertEquals(1, roast.summary(a.getId()).totalRecipes());
        roast.delete(a.getId(), b.getId());
        assertNull(brew.get(r.getId()).getBatchId());
    }

    // ---------- brew
    @Test
    void brewCrudFilterSort() {
        User a = auth.register("a", "A", "pass1");
        User b = auth.register("b", "B", "pass1");
        RoastBatch mine = roast.create(a.getId(), input("Guji", 1000, 840, RoastLevel.LIGHT));
        RoastBatch theirs = roast.create(b.getId(), input("Other", 1000, 840, RoastLevel.LIGHT));
        BrewRecipe r1 = brew.create(a.getId(), rin(mine.getId(), BrewMethod.V60));
        BrewRecipe r2 = brew.create(a.getId(), new BrewRecipeInput(null, BrewMethod.ESPRESSO, 18, 36, 93, "fine", 28, "s", null));

        assertEquals("medium-fine", r1.getGrindSize());
        assertEquals(2, brew.list(a.getId(), null, null, null).size());
        assertEquals(1, brew.list(a.getId(), BrewMethodFilter.ESPRESSO, SortOption.METHOD_ASC, "").size());
        assertEquals(1, brew.list(a.getId(), BrewMethodFilter.ALL, SortOption.BREW_TIME_DESC, "floral").size());
        assertEquals(1, brew.list(a.getId(), BrewMethodFilter.ALL, SortOption.NEWEST_FIRST, "espresso").size());
        assertEquals(0, brew.list(a.getId(), BrewMethodFilter.ALL, SortOption.NEWEST_FIRST, "zzz").size());
        assertEquals(r2.getId(), brew.list(a.getId(), null, SortOption.NEWEST_FIRST, null).get(0).getId());

        assertThrows(DomainException.class, () -> brew.create(a.getId(), rin(theirs.getId(), BrewMethod.V60)));
        assertThrows(EntityNotFoundException.class, () -> brew.create(a.getId(), rin(999, BrewMethod.V60)));
        assertThrows(ValidationException.class, () -> brew.create(a.getId(), new BrewRecipeInput(null, BrewMethod.V60, 0, 240, 93, "m", 10, "s", null)));
        assertThrows(ValidationException.class, () -> brew.create(a.getId(), new BrewRecipeInput(null, BrewMethod.V60, 15, 240, 120, "m", 10, "s", null)));
        assertThrows(ValidationException.class, () -> brew.create(a.getId(), new BrewRecipeInput(null, BrewMethod.V60, 15, 240, 93, null, 10, "s", null)));
        assertThrows(ValidationException.class, () -> brew.get(0));
        assertThrows(EntityNotFoundException.class, () -> brew.get(999));
        assertThrows(DomainException.class, () -> brew.delete(b.getId(), r1.getId()));
        brew.delete(a.getId(), r1.getId());
        assertEquals(1, brew.list(a.getId(), null, null, null).size());
    }

    // ---------- AI
    @Test
    void roastAiFlow() {
        User a = auth.register("a", "A", "pass1");
        List<AiGeneratedRoastProfile> ps = roastAi.generate("Ethiopia Guji natural");
        assertEquals(1, ps.size());
        RoastBatch saved = roastAi.save(a.getId(), ps.get(0), BeanProcess.NATURAL, 1000, 840);
        assertEquals(RoastLevel.LIGHT, saved.getRoastLevel());
        assertThrows(ValidationException.class, () -> roastAi.generate(" "));
        assertThrows(ValidationException.class, () -> roastAi.generate(null));
        assertThrows(ValidationException.class, () -> roastAi.save(a.getId(), ps.get(0), BeanProcess.NATURAL, 100, 100));
        assertEquals(RoastLevel.DARK, RoastLevel.parse(roastAi.generate("dark sumatra").get(0).roastLevel()));
        assertEquals("MEDIUM", roastAi.generate("medium blend").get(0).roastLevel());

        IRoastAiService empty = p -> List.of();
        IRoastAiService nullRes = p -> null;
        IRoastAiService bad = p -> List.of(new AiGeneratedRoastProfile("x", "y", "XXL", 1, 200, 5, null));
        IRoastAiService boom = p -> { throw new IllegalStateException("down"); };
        IRoastAiService dom = p -> { throw new ValidationException("v"); };
        assertThrows(ValidationException.class, () -> new RoastAiUseCase(empty, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new RoastAiUseCase(nullRes, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new RoastAiUseCase(bad, roast).generate("x"));
        assertThrows(DomainException.class, () -> new RoastAiUseCase(boom, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new RoastAiUseCase(dom, roast).generate("x"));
    }

    @Test
    void brewAiFlow() {
        User a = auth.register("a", "A", "pass1");
        User b = auth.register("b", "B", "pass1");
        RoastBatch batch = roast.create(a.getId(), input("Guji", 1000, 840, RoastLevel.LIGHT));
        List<AiGeneratedRecipe> rs = brewAi.generate("Buat 2 resep V60 untuk Ethiopia Guji, dosis 15 g");
        assertEquals(2, rs.size());
        BrewRecipe saved = brewAi.save(a.getId(), batch.getId(), rs.get(0));
        assertNull(brewAi.save(a.getId(), null, rs.get(1)).getBatchId());
        assertEquals(BrewMethod.V60, saved.getMethod());
        assertEquals(batch.getId(), saved.getBatchId());

        String prompt = brewAi.promptForBatch(a.getId(), batch.getId(), "Fokus rasa manis");
        assertTrue(prompt.contains("Guji"));
        assertTrue(prompt.contains("Ethiopia"));
        assertTrue(prompt.contains("Fokus rasa manis"));
        assertTrue(brewAi.promptForBatch(a.getId(), batch.getId(), " ").endsWith("%"));
        RoastBatch noOrigin = roast.create(a.getId(), new RoastBatchInput("Blend", "", BeanProcess.HONEY, 1000, 850, RoastLevel.DARK, 420, 205, 690, null, null));
        assertFalse(brewAi.promptForBatch(a.getId(), noOrigin.getId(), null).contains(" asal "));
        assertThrows(DomainException.class, () -> brewAi.promptForBatch(b.getId(), batch.getId(), null));
        assertThrows(ValidationException.class, () -> brewAi.generate(" "));
        assertThrows(ValidationException.class, () -> brewAi.generate(null));

        IBrewAiService empty = p -> List.of();
        IBrewAiService nullRes = p -> null;
        IBrewAiService badMethod = p -> List.of(new AiGeneratedRecipe("CHEMEX", 15, 240, 93, "m", 100, "s", null));
        IBrewAiService badNum = p -> List.of(new AiGeneratedRecipe("V60", -1, 240, 93, "m", 100, "s", null));
        IBrewAiService badTemp = p -> List.of(new AiGeneratedRecipe("V60", 15, 240, 130, "m", 100, "s", null));
        IBrewAiService boom = p -> { throw new IllegalStateException("down"); };
        IBrewAiService dom = p -> { throw new ValidationException("v"); };
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(empty, brew, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(nullRes, brew, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(badMethod, brew, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(badNum, brew, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(badTemp, brew, roast).generate("x"));
        assertThrows(DomainException.class, () -> new BrewAiUseCase(boom, brew, roast).generate("x"));
        assertThrows(ValidationException.class, () -> new BrewAiUseCase(dom, brew, roast).generate("x"));
    }
}
