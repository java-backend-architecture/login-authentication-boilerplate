package dev.dmitriirussu.securitybase.support;

import dev.dmitriirussu.securitybase.application.support.Logins;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import javax.sql.DataSource;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/register", "/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true))
                .build();
    }

    // Standard manager: works with the users/authorities schema as is.
    // Used for registration (createUser) and password change (changePassword).
    @Bean
    JdbcUserDetailsManager jdbcUserDetailsManager(
            DataSource dataSource,
            PasswordEncoder passwordEncoder) {

        var users = new JdbcUserDetailsManager(dataSource);

        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(passwordEncoder);

        users.setAuthenticationManager(new ProviderManager(provider));

        return users;
    }

    // Bridge between what a person types (any of their logins) and the account key
    // (UUID in users.username). loadUserByUsername(UUID) returns a regular User whose
    // getUsername() is the UUID, so the principal name and the token "sub" are the UUID
    // and do not depend on adding, removing or changing logins.
    @Bean
    UserDetailsService loginUserDetailsService(JdbcClient jdbc, JdbcUserDetailsManager users) {
        return login -> {
            String userId = jdbc.sql("select user_id from logins where login = :login")
                    .param("login", Logins.normalize(login))
                    .query(String.class)
                    .optional()
                    .orElseThrow(() -> new UsernameNotFoundException(login));
            return users.loadUserByUsername(userId);
        };
    }

    // Two UserDetailsService beans (the manager and our bridge) cannot be resolved
    // automatically, so the provider is configured explicitly.
    @Bean
    DaoAuthenticationProvider daoAuthenticationProvider(
            @Qualifier("loginUserDetailsService") UserDetailsService loginUserDetailsService,
            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(loginUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}