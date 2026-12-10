package org.delcom.ifs25017springbootkopicraft;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25017springbootkopicraft.domain.entity.Role;
import org.delcom.ifs25017springbootkopicraft.usecase.AuthUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Konteks Spring penuh dengan H2 (mode PostgreSQL); menguji wiring AppConfig dan seed admin. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:apptest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "app.root-username=admin",
        "app.root-password=admin",
        "app.upload-dir=target/test-uploads",
        "app.openai.endpoint=",
        "vaadin.frontend.hotdeploy=false"
})
class AppTest {
    @Autowired
    AuthUseCase auth;

    @Test
    void contextLoadsAndSeedsAdmin() {
        assertEquals(Role.ADMIN, auth.login("admin", "admin").getRole());
    }
}
