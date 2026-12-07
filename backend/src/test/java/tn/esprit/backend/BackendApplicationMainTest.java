package tn.esprit.backend;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;

class BackendApplicationMainTest {

    @Test
    void mainStartsWithoutWebServer() {
        // own H2 database so it does not clash with the @SpringBootTest context's testdb
        assertThatCode(() -> BackendApplication.main(new String[]{
                "--spring.main.web-application-type=none",
                "--spring.datasource.url=jdbc:h2:mem:maintest;MODE=MySQL"
        })).doesNotThrowAnyException();
    }
}
