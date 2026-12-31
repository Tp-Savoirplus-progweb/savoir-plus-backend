package cm.savoirplus.auth.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /** L'heure actuelle. Les tests la remplacent par une horloge arrêtée. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
