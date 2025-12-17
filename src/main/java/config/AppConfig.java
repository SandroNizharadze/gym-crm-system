package config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;

/**
 * Spring Java-based configuration for Gym CRM application.
 */
@Configuration
@ComponentScan(basePackages = {
        "storage",
        "dao",
        "service",
        "util",
        "facade",
        "config"
}, excludeFilters = @ComponentScan.Filter(type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE, classes = config.WebConfig.class))
@PropertySource("classpath:application.properties")
@Import(HibernateConfig.class)
public class AppConfig {

    // All beans are configured via annotations
    // Component scanning will automatically detect:
    // - @Component (Storage, Utilities, DataInitializer)
    // - @Repository (DAOs)
    // - @Service (Services)
    //
    // Hibernate configuration imported from HibernateConfig
}
