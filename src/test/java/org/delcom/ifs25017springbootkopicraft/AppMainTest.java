package org.delcom.ifs25017springbootkopicraft;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;

/** Menjalankan App.main agar entry point ikut tercakup (JaCoCo/Sonar tidak mengecualikan App). */
class AppMainTest {
    @Test
    void mainStartsApplication() {
        assertDoesNotThrow(() -> App.main(new String[] {
                "--spring.datasource.url=jdbc:h2:mem:maintest;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
                "--spring.datasource.username=sa",
                "--spring.datasource.password=",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--app.upload-dir=target/test-uploads",
                "--app.openai.endpoint=",
                "--server.port=0",
                "--vaadin.frontend.hotdeploy=false"
        }));
    }
}
