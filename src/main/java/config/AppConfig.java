package config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

/**
 * Spring Java-based configuration for Gym CRM application.
 * Component scanning is handled by GymCrmApplication's @SpringBootApplication.
 */
@Configuration
@PropertySource("classpath:application.properties")
public class AppConfig {

    // Component scanning is handled by GymCrmApplication's @SpringBootApplication
    // which scans: com.gymcrm, controller, service, dao, facade, config, filter,
    // exception, util, storage
    //
    // Hibernate SessionFactory is provided by JpaConfig (unwraps from Spring Boot's
    // EntityManagerFactory)
    // HibernateConfig is excluded - Spring Boot JPA auto-configuration handles
    // DataSource/EntityManagerFactory
}
