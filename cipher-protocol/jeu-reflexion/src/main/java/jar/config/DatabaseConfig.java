package jar.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;

/**
 * ✅ Replaces Spring Boot's JPA/Datasource auto-configuration.
 *    Configures:
 *      - H2 DataSource (file-based, persists between restarts)
 *      - Hibernate as the JPA provider
 *      - Spring Data JPA repositories
 *      - Transaction manager
 */
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "jar.repository")
public class DatabaseConfig {

    // ── H2 DataSource ────────────────────────────────────────────
    @Bean
    public DataSource dataSource() {
        HikariDataSource ds = new HikariDataSource();
        // Saves the DB file in the user's home folder (e.g. C:\Users\YourName\jeudb)
        ds.setJdbcUrl("jdbc:h2:file:" + System.getProperty("user.home") + "/jeudb");
        ds.setDriverClassName("org.h2.Driver");
        ds.setUsername("sa");
        ds.setPassword("");
        return ds;
    }

    // ── Hibernate EntityManagerFactory ───────────────────────────
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource());
        em.setPackagesToScan("jar.model");           // scan @Entity classes
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Properties props = new Properties();
        props.setProperty("hibernate.hbm2ddl.auto", "update");   // create tables automatically
        props.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        props.setProperty("hibernate.show_sql", "false");
        em.setJpaProperties(props);

        return em;
    }

    // ── Transaction Manager ───────────────────────────────────────
    @Bean
    public PlatformTransactionManager transactionManager() {
        JpaTransactionManager tm = new JpaTransactionManager();
        tm.setEntityManagerFactory(entityManagerFactory().getObject());
        return tm;
    }
}
