package org.delcom.ifs25017springbootkopicraft.config;

import org.delcom.ifs25017springbootkopicraft.adapter.ai.ChatTransport;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.InMemoryBrewAiService;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.InMemoryRoastAiService;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.OpenAiBrewService;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.OpenAiChatClient;
import org.delcom.ifs25017springbootkopicraft.adapter.ai.OpenAiRoastService;
import org.delcom.ifs25017springbootkopicraft.adapter.presenter.BrewPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.presenter.RoastPresenter;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.JdbcBrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.JdbcRoastBatchRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25017springbootkopicraft.adapter.repository.SchemaInitializer;
import org.delcom.ifs25017springbootkopicraft.adapter.storage.FileStorage;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewAiService;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IBrewRecipeRepository;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastAiService;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IRoastBatchRepository;
import org.delcom.ifs25017springbootkopicraft.domain.repository.IUserRepository;
import org.delcom.ifs25017springbootkopicraft.usecase.AuthUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.BrewAiUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.BrewUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastAiUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.RoastUseCase;
import org.delcom.ifs25017springbootkopicraft.usecase.UserUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Composition root: seluruh wiring dependency aplikasi ada di sini. */
@Configuration
public class AppConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(AppConfig.class);

    // ---- persistence
    @Bean
    public SchemaInitializer schemaInitializer(JdbcTemplate jdbc) {
        SchemaInitializer initializer = new SchemaInitializer(jdbc);
        initializer.initWithRetry(10, 3000);
        return initializer;
    }

    @Bean
    public IUserRepository userRepository(JdbcTemplate jdbc, SchemaInitializer schema) {
        return new JdbcUserRepository(jdbc);
    }

    @Bean
    public IRoastBatchRepository roastBatchRepository(JdbcTemplate jdbc, SchemaInitializer schema) {
        return new JdbcRoastBatchRepository(jdbc);
    }

    @Bean
    public IBrewRecipeRepository brewRecipeRepository(JdbcTemplate jdbc, SchemaInitializer schema) {
        return new JdbcBrewRecipeRepository(jdbc);
    }

    // ---- storage
    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public WebMvcConfigurer uploadsMapping(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations(storage.root().toUri().toString());
            }
        };
    }

    // ---- AI (OpenAI-compatible; fallback ke AI palsu bila OPENAI_* belum diisi)
    private static ChatTransport transport(String endpoint, String key, String model) {
        if (endpoint.isBlank() || key.isBlank() || model.isBlank()) {
            return null;
        }
        return new OpenAiChatClient(endpoint, key, model);
    }

    @Bean
    public IRoastAiService roastAiService(@Value("${app.openai.endpoint:}") String endpoint,
                                          @Value("${app.openai.key:}") String key,
                                          @Value("${app.openai.model:}") String model) {
        ChatTransport t = transport(endpoint, key, model);
        return t == null ? new InMemoryRoastAiService() : new OpenAiRoastService(t);
    }

    @Bean
    public IBrewAiService brewAiService(@Value("${app.openai.endpoint:}") String endpoint,
                                        @Value("${app.openai.key:}") String key,
                                        @Value("${app.openai.model:}") String model) {
        ChatTransport t = transport(endpoint, key, model);
        return t == null ? new InMemoryBrewAiService() : new OpenAiBrewService(t);
    }

    // ---- use case
    @Bean
    public AuthUseCase authUseCase(IUserRepository users) {
        return new AuthUseCase(users);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository users) {
        return new UserUseCase(users);
    }

    @Bean
    public RoastUseCase roastUseCase(IRoastBatchRepository batches, IBrewRecipeRepository recipes) {
        return new RoastUseCase(batches, recipes);
    }

    @Bean
    public BrewUseCase brewUseCase(IBrewRecipeRepository recipes, IRoastBatchRepository batches) {
        return new BrewUseCase(recipes, batches);
    }

    @Bean
    public RoastAiUseCase roastAiUseCase(IRoastAiService ai, RoastUseCase roast) {
        return new RoastAiUseCase(ai, roast);
    }

    @Bean
    public BrewAiUseCase brewAiUseCase(IBrewAiService ai, BrewUseCase brew, RoastUseCase roast) {
        return new BrewAiUseCase(ai, brew, roast);
    }

    // ---- presenter
    @Bean
    public RoastPresenter roastPresenter() {
        return new RoastPresenter();
    }

    @Bean
    public BrewPresenter brewPresenter() {
        return new BrewPresenter();
    }

    // ---- seed admin dari ROOT_*
    @Bean
    public ApplicationRunner rootSeeder(AuthUseCase auth, @Value("${app.root-username}") String username,
                                        @Value("${app.root-password}") String password) {
        return args -> {
            try {
                auth.seedRoot(username, password);
            } catch (RuntimeException e) {
                LOGGER.error("[SEED] gagal membuat admin", e);
            }
        };
    }
}
