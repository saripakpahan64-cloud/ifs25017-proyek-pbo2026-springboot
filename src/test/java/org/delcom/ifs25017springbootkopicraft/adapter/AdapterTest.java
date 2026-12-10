package org.delcom.ifs25017springbootkopicraft.adapter;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25017springbootkopicraft.DotEnv;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.*;
import org.delcom.ifs25017springbootkopicraft.adapter.presenter.BrewPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.presenter.RoastPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.BrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.RoastBatchRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.UserRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import org.delcom.ifs25017springbootkopicraft.domain.entity.*;
import org.delcom.ifs25017springbootkopicraft.domain.exception.*;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AdapterTest {
    // ---------- Json
    @Test
    @SuppressWarnings("unchecked")
    void jsonParsing() {
        Map<String, Object> m = (Map<String, Object>) Json.parse(
                " {\"a\":1.5,\"b\":[true,false,null,\"x\\n\\u0041\\t\\r\\b\\f\\\\\\\"\"],\"c\":{},\"d\":[],\"e\":-2e2} ");
        assertEquals(1.5, (Double) m.get("a"), 0.0001);
        List<Object> b = (List<Object>) m.get("b");
        assertEquals(Boolean.TRUE, b.get(0));
        assertEquals(Boolean.FALSE, b.get(1));
        assertNull(b.get(2));
        assertEquals("x\nA\t\r\b\f\\\"", b.get(3));
        assertTrue(((Map<String, Object>) m.get("c")).isEmpty());
        assertTrue(((List<Object>) m.get("d")).isEmpty());
        assertEquals(-200.0, (Double) m.get("e"), 0.0001);
        for (String bad : new String[] {"", "{", "{\"a\"}", "{a:1}", "[1,", "[1 2]", "\"abc", "\"a\\", "\"\\u12", "\"\\uZZZZ\"",
                "@", "1.2.3", "[] x", "{\"a\":1 \"b\":2}", "{\"a\":1,"}) {
            assertThrows(ValidationException.class, () -> Json.parse(bad));
        }
        assertEquals("\"a\\\"b\\\\c\\n\\r\\t\\u0001\"", Json.quote("a\"b\\c\n\r\t\u0001"));
    }

    @Test
    void extractArray() {
        List<Map<String, Object>> l = Json.extractObjectArray("Berikut:\n```json\n[{\"a\":1},{\"a\":2}]\n```");
        assertEquals(2, l.size());
        assertThrows(ValidationException.class, () -> Json.extractObjectArray(null));
        assertThrows(ValidationException.class, () -> Json.extractObjectArray("tidak ada array"));
        assertThrows(ValidationException.class, () -> Json.extractObjectArray("[1,2]"));
    }

    // ---------- OpenAI services with fake transport
    @Test
    void openAiBrewService() {
        String json = "[{\"method\":\"V60\",\"doseG\":15,\"waterMl\":240.0,\"waterTempC\":93,\"grindSize\":\"medium-fine\","
                + "\"brewSec\":180,\"steps\":\"Bloom\",\"flavorNotes\":\"floral\"}]";
        List<AiGeneratedRecipe> r = new OpenAiBrewService((s, u) -> "Ini hasilnya " + json).generateRecipes("x");
        assertEquals("V60", r.get(0).method());
        assertEquals(240, r.get(0).waterMl());
        assertEquals("floral", r.get(0).flavorNotes());
        assertNull(new OpenAiBrewService((s, u) -> json.replace(",\"flavorNotes\":\"floral\"", "")).generateRecipes("x").get(0).flavorNotes());
        assertThrows(ValidationException.class, () -> new OpenAiBrewService((s, u) -> json.replace("\"method\":\"V60\",", "")).generateRecipes("x"));
        assertThrows(ValidationException.class, () -> new OpenAiBrewService((s, u) -> json.replace("15,", "\"lima\",")).generateRecipes("x"));
    }

    @Test
    void openAiRoastService() {
        String json = "[{\"beanName\":\"Guji\",\"origin\":\"Ethiopia\",\"roastLevel\":\"LIGHT\",\"firstCrackSec\":420,"
                + "\"dropTempC\":200,\"durationSec\":600,\"notes\":\"floral\"}]";
        List<AiGeneratedRoastProfile> r = new OpenAiRoastService((s, u) -> json).generateProfiles("x");
        assertEquals("Guji", r.get(0).beanName());
        assertEquals(600, r.get(0).durationSec());
        assertNull(new OpenAiRoastService((s, u) -> json.replace(",\"notes\":\"floral\"", "").replace("\"origin\":\"Ethiopia\",", "")).generateProfiles("x").get(0).origin());
        assertThrows(ValidationException.class, () -> new OpenAiRoastService((s, u) -> json.replace("\"beanName\":\"Guji\",", "")).generateProfiles("x"));
    }

    @Test
    void inMemoryAiServices() {
        InMemoryBrewAiService b = new InMemoryBrewAiService();
        assertEquals(2, b.generateRecipes("Buat 2 resep V60 dosis 20 g").size());
        assertEquals(20, b.generateRecipes("v60 dosis 20 g").get(0).doseG());
        assertEquals("FRENCH_PRESS", b.generateRecipes("french press").get(0).method());
        assertEquals(225, b.generateRecipes("french press 15 g").get(0).waterMl());
        assertEquals("AEROPRESS", b.generateRecipes("aeropress").get(0).method());
        assertEquals(30, b.generateRecipes("espresso 15 g").get(0).waterMl());
        assertEquals(120, b.generateRecipes("moka 15 g").get(0).waterMl());
        assertEquals(5, b.generateRecipes("99 resep").size());
        assertEquals(15, b.generateRecipes("apa saja").get(0).doseG());
        InMemoryRoastAiService r = new InMemoryRoastAiService();
        assertEquals("DARK", r.generateProfiles("dark sumatra").get(0).roastLevel());
        assertEquals("MEDIUM", r.generateProfiles("medium").get(0).roastLevel());
        assertEquals("LIGHT", r.generateProfiles("guji").get(0).roastLevel());
    }

    // ---------- HTTP client against a local mock server
    @Test
    void openAiChatClient() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        final String[] seen = new String[2];
        server.createContext("/v1/chat/completions", ex -> {
            seen[0] = ex.getRequestHeaders().getFirst("Authorization");
            seen[1] = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] out = "{\"choices\":[{\"message\":{\"content\":\"[{\\\"a\\\":1}]\"}}]}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.createContext("/err/chat/completions", ex -> {
            ex.sendResponseHeaders(500, -1);
            ex.close();
        });
        server.createContext("/bad/chat/completions", ex -> {
            byte[] out = "{\"nothing\":1}".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            OpenAiChatClient ok = new OpenAiChatClient(base + "/v1/", "kunci", "model-x");
            assertEquals("[{\"a\":1}]", ok.complete("sys", "halo \"dunia\""));
            assertEquals("Bearer kunci", seen[0]);
            assertTrue(seen[1].contains("\"model\":\"model-x\""));
            assertTrue(seen[1].contains("halo \\\"dunia\\\""));
            assertThrows(DomainException.class, () -> new OpenAiChatClient(base + "/err", "k", "m").complete("s", "u"));
            assertThrows(DomainException.class, () -> new OpenAiChatClient(base + "/bad", "k", "m").complete("s", "u"));
        } finally {
            server.stop(0);
        }
        assertThrows(DomainException.class, () -> new OpenAiChatClient("http://127.0.0.1:1", "k", "m").complete("s", "u"));
        assertThrows(DomainException.class, () -> new OpenAiChatClient(null, "k", "m").complete("s", "u"));
    }

    // ---------- presenters
    @Test
    void presenters() {
        RoastBatch b = new RoastBatch(7, 1, "Guji", "Ethiopia", BeanProcess.NATURAL, 1000, 840, RoastLevel.MEDIUM,
                535, 205, 690, null, null, LocalDateTime.now());
        RoastPresenter rp = new RoastPresenter();
        assertEquals("[7] Guji | 1,000.00 g -> 840.00 g | Loss 16.00% | [Medium]" + System.lineSeparator()
                + "DTR: 22.46% | Drop: 205 °C | Durasi: 11:30", rp.format(b).replace("\n", System.lineSeparator()));
        assertEquals("15.80%", rp.percent(15.8));
        assertEquals("Rata-rata Weight Loss: 15.80% | Rata-rata DTR: 21.40%",
                rp.summaryLine(new ProductionSummary(1, 1, 15.8, 21.4, 0)));
        BrewRecipe r = new BrewRecipe(1, 1, null, BrewMethod.V60, 15, 240, 93, "m", 180, "s", null, null);
        BrewPresenter bp = new BrewPresenter();
        assertEquals("1:16.00", bp.ratio(r));
        assertEquals("03:00", bp.duration(180));
        assertEquals("Resep: V60 | 15.00 g : 240.00 ml (1:16.00) | 93 °C | 03:00", bp.format(r));
    }

    // ---------- storage
    @Test
    void fileStorage() throws Exception {
        Path dir = Files.createTempDirectory("kc-upload");
        FileStorage fs = new FileStorage(dir.toString());
        assertEquals(dir.toRealPath(), fs.root().toRealPath());
        String name = fs.save("Foto.PNG", new byte[] {1, 2, 3});
        assertTrue(name.endsWith(".png"));
        assertTrue(fs.exists(name));
        assertEquals("/uploads/" + name, fs.url(name));
        assertNull(fs.url(null));
        assertNull(fs.url(" "));
        assertFalse(fs.exists(null));
        assertFalse(fs.exists(" "));
        assertFalse(fs.exists("tidak-ada.png"));
        assertTrue(fs.delete(name));
        assertFalse(fs.delete(name));
        assertFalse(fs.delete(null));
        assertFalse(fs.delete("../../etc/passwd"));
        assertThrows(ValidationException.class, () -> fs.save("a.png", null));
        assertThrows(ValidationException.class, () -> fs.save("a.png", new byte[0]));
        assertThrows(ValidationException.class, () -> fs.save("a.exe", new byte[] {1}));
        assertThrows(ValidationException.class, () -> fs.save(null, new byte[] {1}));
        assertThrows(ValidationException.class, () -> fs.save("noext", new byte[] {1}));
        assertThrows(ValidationException.class, () -> fs.save("a.png", new byte[(int) FileStorage.MAX_BYTES + 1]));
        // folder dibuat otomatis saat belum ada
        FileStorage lazy = new FileStorage(dir.resolve("sub").toString());
        assertTrue(lazy.exists(lazy.save("x.jpg", new byte[] {9})));
    }

    // ---------- in-memory repositories
    @Test
    void inMemoryRepositories() {
        UserRepository users = new UserRepository();
        User u = users.save(new User(null, "Budi", "B", "h", Role.USER, null, null));
        assertEquals(1, u.getId());
        assertTrue(users.findByUsername("budi").isPresent());
        assertTrue(users.findByUsername("zzz").isEmpty());
        users.save(u);
        assertEquals(1, users.findAll().size());
        assertTrue(users.findById(1).isPresent());
        assertTrue(users.deleteById(1));
        assertFalse(users.deleteById(1));

        RoastBatchRepository batches = new RoastBatchRepository();
        batches.save(new RoastBatch(null, 5, "A", null, BeanProcess.WASHED, 10, 5, RoastLevel.DARK, 1, 200, 5, null, null, null));
        assertEquals(1, batches.findByUserId(5).size());
        assertEquals(0, batches.findByUserId(6).size());

        BrewRecipeRepository recipes = new BrewRecipeRepository();
        recipes.save(new BrewRecipe(null, 5, 1, BrewMethod.V60, 15, 240, 93, "m", 100, "s", null, null));
        recipes.save(new BrewRecipe(null, 5, null, BrewMethod.V60, 15, 240, 93, "m", 100, "s", null, null));
        assertEquals(2, recipes.findByUserId(5).size());
        assertEquals(1, recipes.detachBatch(1));
        assertEquals(0, recipes.detachBatch(1));
    }

    // ---------- DotEnv
    @Test
    void dotEnv() throws Exception {
        assertEquals(0, DotEnv.load(Path.of("tidak-ada.env")));
        Path f = Files.createTempFile("kc", ".env");
        Files.writeString(f, "# komentar\n\nKC_TEST_A=satu\nKC_TEST_B=\"dua dua\"\nKC_TEST_C='tiga'\nrusak\n=x\nKC_TEST_D=\"\n");
        System.clearProperty("KC_TEST_A");
        assertEquals(4, DotEnv.load(f));
        assertEquals("satu", System.getProperty("KC_TEST_A"));
        assertEquals("dua dua", System.getProperty("KC_TEST_B"));
        assertEquals("tiga", System.getProperty("KC_TEST_C"));
        assertEquals("\"", System.getProperty("KC_TEST_D"));
        assertEquals(0, DotEnv.load(f));
        DotEnv.load();
    }
}
