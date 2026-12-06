package tn.esprit.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CorsConfigTest {

    // getCorsConfigurations() is protected; expose it for the test
    static class ExposedCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }

    @Test
    void allowsOnlyConfiguredOriginsAndMethods() {
        ExposedCorsRegistry registry = new ExposedCorsRegistry();

        new CorsConfig(new String[]{"http://localhost:4200", "http://192.168.33.10:4200"})
                .addCorsMappings(registry);

        Map<String, CorsConfiguration> configs = registry.configurations();
        assertThat(configs).containsOnlyKeys("/**");
        CorsConfiguration cors = configs.get("/**");
        assertThat(cors.getAllowedOrigins())
                .containsExactly("http://localhost:4200", "http://192.168.33.10:4200")
                .doesNotContain("*");
        assertThat(cors.getAllowedOriginPatterns()).isNullOrEmpty();
        assertThat(cors.getAllowedMethods()).containsExactlyInAnyOrder("GET", "POST", "PUT", "DELETE", "OPTIONS");
        assertThat(cors.getAllowedHeaders()).containsExactly("*");
    }
}
