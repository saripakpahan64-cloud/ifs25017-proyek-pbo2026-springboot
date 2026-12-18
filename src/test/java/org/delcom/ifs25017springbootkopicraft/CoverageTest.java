package org.delcom.ifs25017springbootkopicraft;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.sun.net.httpserver.HttpServer;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Provider;
import java.security.Security;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.*;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.*;
import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import org.delcom.ifs25017springbootkopicraft.config.AppConfig;
import org.delcom.ifs25017springbootkopicraft.domain.PasswordHasher;
import org.delcom.ifs25017springbootkopicraft.domain.entity.*;
import org.delcom.ifs25017springbootkopicraft.domain.exception.DomainException;
import org.delcom.ifs25017springbootkopicraft.domain.exception.ValidationException;
import org.delcom.ifs25017springbootkopicraft.usecase.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.JdbcTemplate;

/** Menguji cabang error dan kasus tepi agar coverage JaCoCo mencapai 100%. */
class CoverageTest {

    @TempDir
    Path dir;

    @Test
    void rootSeederMenanganiKegagalanSeed() {
        AuthUseCase auth = mock(AuthUseCase.class);
        org.mockito.Mockito.doThrow(new IllegalStateException("database down"))
                .when(auth).seedRoot("admin", "admin");
        AppConfig config = new AppConfig();

        assertDoesNotThrow(() -> config.rootSeeder(auth, "admin", "admin").run(null));
    }

    @Test
    void aiServiceDipilihDariKonfigurasi() {
        AppConfig config = new AppConfig();
        assertInstanceOf(OpenAiRoastService.class, config.roastAiService("http://x", "k", "m"));
        assertInstanceOf(InMemoryRoastAiService.class, config.roastAiService("http://x", "", "m"));
        assertInstanceOf(InMemoryRoastAiService.class, config.roastAiService("http://x", "k", ""));
        assertInstanceOf(OpenAiBrewService.class, config.brewAiService("http://x", "k", "m"));
        assertInstanceOf(InMemoryBrewAiService.class, config.brewAiService("", "k", "m"));
    }

    @Test
    void dotEnvKasusTepi() throws Exception {
        Path env = dir.resolve("a.env");
        Files.writeString(env, "PATH=abaikan\nKC_COV_A=\"abc\nKC_COV_B='abc\n");
        assertEquals(2, DotEnv.load(env));
        assertEquals("\"abc", System.getProperty("KC_COV_A"));

        Path rusak = dir.resolve("rusak.env");
        Files.write(rusak, new byte[] {(byte) 0xC3, (byte) 0x28});
        assertThrows(UncheckedIOException.class, () -> DotEnv.load(rusak));
    }

    @Test
    void fileStorageGagalIo() throws Exception {
        Path file = Files.writeString(dir.resolve("bukan-folder"), "x");
        FileStorage salah = new FileStorage(file.toString());
        assertThrows(UncheckedIOException.class, () -> salah.save("a.png", new byte[] {1}));

        FileStorage storage = new FileStorage(dir.toString());
        assertFalse(storage.delete(" "));
        Files.createDirectory(dir.resolve("isi"));
        Files.writeString(dir.resolve("isi/a.txt"), "x");
        assertThrows(UncheckedIOException.class, () -> storage.delete("isi"));
    }

    @Test
    void sha256TidakTersedia() {
        Provider[] providers = Security.getProviders();
        try {
            for (Provider p : providers) {
                Security.removeProvider(p.getName());
            }
            assertThrows(IllegalStateException.class, () -> PasswordHasher.hash("x"));
        } finally {
            for (Provider p : providers) {
                Security.addProvider(p);
            }
        }
    }

    @Test
    void chatClientDibatalkanDanBalasanBukanJson() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/chat/completions", ex -> {
            byte[] out = "bukan json".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        try {
            OpenAiChatClient client = new OpenAiChatClient(
                    "http://127.0.0.1:" + server.getAddress().getPort(), "k", "m");
            assertThrows(ValidationException.class, () -> client.complete("s", "u"));

            Thread.currentThread().interrupt();
            assertThrows(DomainException.class, () -> client.complete("s", "u"));
            assertTrue(Thread.interrupted());
        } finally {
            server.stop(0);
        }
    }

    @Test
    void jsonArrayTidakDitutup() {
        assertThrows(ValidationException.class, () -> Json.extractObjectArray("[abc"));
    }

    @Test
    void insertTanpaIdDanTanpaTanggal() {
        JdbcUserRepository users = new JdbcUserRepository(mock(JdbcTemplate.class));
        User user = new User(null, "a", "A", "h", Role.USER, null, null);
        assertThrows(IllegalStateException.class, () -> users.save(user));

        org.springframework.jdbc.datasource.DriverManagerDataSource ds =
                new org.springframework.jdbc.datasource.DriverManagerDataSource(
                        "jdbc:h2:mem:coverage;MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        JdbcTemplate jdbc = new JdbcTemplate(ds);
        new SchemaInitializer(jdbc).init();
        assertTrue(new JdbcUserRepository(jdbc).save(user).getId() > 0);
    }

    @Test
    void asalKosongDanPencarianGilingan() {
        RoastBatchRepository batches = new RoastBatchRepository();
        BrewRecipeRepository recipes = new BrewRecipeRepository();
        RoastUseCase roast = new RoastUseCase(batches, recipes);
        BrewUseCase brew = new BrewUseCase(recipes, batches);
        BrewAiUseCase brewAi = new BrewAiUseCase(new InMemoryBrewAiService(), brew, roast);

        RoastBatch batch = roast.create(1, new RoastBatchInput("Blend", null, BeanProcess.HONEY,
                1000, 850, RoastLevel.DARK, 420, 205, 690, null, null));
        assertTrue(roast.list(1, null, null, "zzz").isEmpty());
        assertFalse(brewAi.promptForBatch(1, batch.getId(), null).contains(" asal "));

        brew.create(1, new BrewRecipeInput(batch.getId(), BrewMethod.V60, 15, 240, 93,
                "halus", 180, "Bloom", null));
        assertEquals(1, brew.list(1, null, null, "halus").size());
        assertEquals(0, recipes.detachBatch(batch.getId() + 1));
        // resep milik pengguna lain tidak ikut terambil
        assertTrue(recipes.findByUserId(2).isEmpty());
    }

    @Test
    void nilaiNull() {
        assertThrows(ValidationException.class, () -> BrewMethod.parse(null));
        BrewRecipe tanpaLangkah = new BrewRecipe(null, 1, null, BrewMethod.V60, 15, 240, 93,
                "m", 10, null, null, null);
        assertThrows(ValidationException.class, tanpaLangkah::validate);
    }
}
