package config;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * JPA Configuration to expose SessionFactory for Hibernate-based DAOs.
 * This provides backward compatibility with existing DAO implementations.
 */
@Configuration
public class JpaConfig {

    private static final Logger logger = LoggerFactory.getLogger(JpaConfig.class);

    /**
     * Creates SessionFactory by unwrapping from EntityManagerFactory.
     * The EntityManagerFactory is created by Spring Boot's JPA auto-configuration.
     * @Lazy ensures this bean is created after EntityManagerFactory is available.
     * @ConditionalOnBean ensures it only creates when EntityManagerFactory exists.
     */
    @Bean
    @Lazy
    @ConditionalOnBean(EntityManagerFactory.class)
    public SessionFactory sessionFactory(EntityManagerFactory emf) {
        logger.info("Creating SessionFactory from EntityManagerFactory...");
        SessionFactory sf = emf.unwrap(SessionFactory.class);
        logger.info("SessionFactory created successfully");
        return sf;
    }
}
