package config;

import org.springframework.context.annotation.Configuration;

/**
 * JPA Configuration.
 *
 * DAOs obtain the Hibernate Session by injecting JPA EntityManager
 * and calling entityManager.unwrap(Session.class).
 * This avoids the circular reference that occurs when declaring a
 * SessionFactory @Bean (since SessionFactory extends EntityManagerFactory
 * in Hibernate 6, Spring Boot's auto-configuration backs off).
 */
@Configuration
public class JpaConfig {
    // No @Bean definitions needed — DAOs use @PersistenceContext EntityManager
    // directly.
}
