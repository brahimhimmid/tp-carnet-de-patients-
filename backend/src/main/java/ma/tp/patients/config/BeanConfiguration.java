package ma.tp.patients.config;


import ma.tp.patients.application.port.out.PatientRepositoryPort;
import ma.tp.patients.application.service.PatientService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Assemblage : c'est ici, et seulement ici, que Spring branche l'application sur ses adaptateurs. */
@Configuration
public class BeanConfiguration {
    /** L'heure du cabinet : Casablanca, quelle que soit l'heure du serveur. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Africa/Casablanca"));
    }
    /** Spring fournit le PatientRepositoryPort trouvé (notre adaptateur JPA) : c'est le branchement du port. */
    @Bean
    PatientService patientService(PatientRepositoryPort repository, Clock clock) {
        return new PatientService(repository, clock);
    }
}
