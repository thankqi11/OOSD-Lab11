package vn.lab11.bookstore;

import org.springframework.boot.web.servlet.ServletListenerRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.util.HttpSessionMutexListener;

@Configuration
class SecurityConfiguration {
    @Bean
    SecurityFilterChain bookstoreSecurity(HttpSecurity http, UserDetailsService accounts) throws Exception {
        return http.userDetailsService(accounts)
                .authorizeHttpRequests(rules -> rules
                        .requestMatchers("/", "/books/**", "/cart", "/cart/**", "/assets/**",
                                "/login", "/error").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/orders", false))
                .logout(logout -> logout.logoutSuccessUrl("/"))
                .build();
    }

    @Bean
    ServletListenerRegistrationBean<HttpSessionMutexListener> cartMutex() {
        return new ServletListenerRegistrationBean<>(new HttpSessionMutexListener());
    }
}