package com.billing.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.config.ConfigDataEnvironmentPostProcessor;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Converts a DATABASE_URL (postgresql://user:pass@host:port/dbname) from platforms like
 * Render into Spring datasource settings automatically.
 * Local MySQL and Docker Compose (which use SPRING_DATASOURCE_URL) are unaffected.
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // Respect explicit SPRING_DATASOURCE_URL env override (e.g. MySQL in docker-compose).
        // Otherwise a PostgreSQL DATABASE_URL takes priority even over the h2 profile.
        Object explicitSpringUrl = environment.getSystemEnvironment().get("SPRING_DATASOURCE_URL");
        if (explicitSpringUrl != null && StringUtils.hasText(explicitSpringUrl.toString())) {
            return;
        }

        String databaseUrl = environment.getProperty("DATABASE_URL");
        if (!StringUtils.hasText(databaseUrl)) {
            return;
        }
        databaseUrl = databaseUrl.trim();

        try {
            String jdbcUrl;
            String username = null;
            String password = null;

            if (databaseUrl.startsWith("jdbc:postgresql://") || databaseUrl.startsWith("jdbc:postgres://")) {
                jdbcUrl = databaseUrl;
            } else {
                URI uri = URI.create(databaseUrl);
                String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
                if (!scheme.equals("postgres") && !scheme.equals("postgresql")) {
                    // Ignore non-PostgreSQL DATABASE_URL values (e.g. Redis)
                    return;
                }

                String host = uri.getHost();
                int port = uri.getPort() > 0 ? uri.getPort() : 5432;
                String rawPath = uri.getPath() == null ? "" : uri.getPath();
                String dbName = rawPath.startsWith("/") ? rawPath.substring(1) : rawPath;

                if (uri.getUserInfo() != null) {
                    String userInfo = uri.getUserInfo();
                    int colon = userInfo.indexOf(':');
                    if (colon >= 0) {
                        username = UriUtils.decode(userInfo.substring(0, colon), StandardCharsets.UTF_8);
                        password = UriUtils.decode(userInfo.substring(colon + 1), StandardCharsets.UTF_8);
                    } else {
                        username = UriUtils.decode(userInfo, StandardCharsets.UTF_8);
                    }
                }

                jdbcUrl = "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
                String query = uri.getRawQuery();
                if (StringUtils.hasText(query)) {
                    jdbcUrl += "?" + query;
                } else if (host != null && host.endsWith(".render.com")) {
                    // Render external PostgreSQL endpoints require SSL; internal ones auto-negotiate
                    jdbcUrl += "?sslmode=require";
                }
            }

            Map<String, Object> props = new LinkedHashMap<>();
            props.put("spring.datasource.url", jdbcUrl);
            if (username != null) {
                props.put("spring.datasource.username", username);
            }
            if (password != null) {
                props.put("spring.datasource.password", password);
            }
            props.put("spring.datasource.driver-class-name", "org.postgresql.Driver");
            props.put("spring.jpa.properties.hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");

            environment.getPropertySources().addFirst(new MapPropertySource("databaseUrlConfig", props));
            System.out.println("[DatabaseUrlEnvironmentPostProcessor] Configured PostgreSQL datasource from DATABASE_URL -> " + jdbcUrl);
        } catch (Exception ex) {
            System.err.println("[DatabaseUrlEnvironmentPostProcessor] Failed to parse DATABASE_URL: " + ex.getMessage());
        }
    }

    @Override
    public int getOrder() {
        // Run after application.properties / application-*.properties have been loaded
        return ConfigDataEnvironmentPostProcessor.ORDER + 1;
    }
}
