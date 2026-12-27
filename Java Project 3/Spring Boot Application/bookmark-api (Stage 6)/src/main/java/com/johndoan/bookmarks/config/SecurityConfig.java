package com.johndoan.bookmarks.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Application security: two more filter chains beyond the Authorization Server's.
 *
 *   chain #2 — the REST API (/api/**): stateless, protected by JWT bearer tokens
 *              and scopes (the resource server).
 *   chain #3 — everything else: a browser FORM LOGIN, which is what authenticates
 *              a human when they hit /oauth2/authorize during the login flow.
 *
 * Two in-memory users are provided to log in as.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Chain #2: the JSON API. Bearer-token only, no sessions. */
    @Bean
    @Order(2)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                // The second path is where a 401 from this API tells clients to look for
                // details about it. Spring Security answers it, but only on this chain;
                // left out, it would fall through to chain #3 and redirect to /login.
                .securityMatcher("/api/**", "/.well-known/oauth-protected-resource")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/bookmarks", "/api/bookmarks/**").hasAuthority("SCOPE_bookmark.read")
                        .requestMatchers(HttpMethod.POST, "/api/bookmarks", "/api/bookmarks/**").hasAuthority("SCOPE_bookmark.write")
                        .requestMatchers(HttpMethod.PUT, "/api/bookmarks/**").hasAuthority("SCOPE_bookmark.write")
                        .requestMatchers(HttpMethod.DELETE, "/api/bookmarks/**").hasAuthority("SCOPE_bookmark.write")
                        // denyAll, NOT authenticated(): the rules above enumerate
                        // GET/POST/PUT/DELETE, so anything else (HEAD, PATCH, OPTIONS, or a
                        // future /api path) used to fall through to "any logged-in caller".
                        // Combined with the session below that let a plain browser login
                        // reach /api/** with no scope checked at all.
                        .anyRequest().denyAll())
                // STATELESS is what actually makes this chain bearer-token-only. Without it
                // the browser form-login session is loaded here too, so a signed-in visitor
                // carried an authenticated principal into the API without any token.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Safe to disable ONLY because the chain is now genuinely stateless: with no
                // cookie-based authentication there is no ambient authority for a
                // cross-site request to ride on.
                .csrf(csrf -> csrf.disable())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    /**
     * Chain #3: the browser side. Serves the auto-generated /login page and
     * authenticates the user session used by the authorization endpoint.
     */
    @Bean
    @Order(3)
    public SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // "/actuator/health/**" — not just "/actuator/health" — is what makes
                        // the Kubernetes probes work. kubelet calls /actuator/health/liveness
                        // and /actuator/health/readiness with no credentials, and an
                        // exact-path rule answers those 401, which Kubernetes reads as
                        // "unhealthy" and restart-loops the pod.
                        // "/" is the public landing page. It must be permitAll, otherwise a
                        // signed-out visitor is bounced to /login, and after logging in
                        // Spring sends them back to "/" — fine here, but if "/" itself
                        // required auth on a service with no session yet it would just
                        // ping-pong. It also means the demo has a real front door.
                        // "/error" matters: Spring forwards every unhandled status there. Without it an
                        // anonymous 404 is itself "unauthorised", so the visitor is bounced to the
                        // sign-in page and, after signing in, dumped on the error page they never asked for.
                        .requestMatchers("/", "/login", "/error", "/public/**", "/actuator/health", "/actuator/health/**", "/authorized").permitAll()
                        .anyRequest().authenticated())
                // loginPage("/login") replaces Spring's generated form with
                // LoginController's, which shows the demo accounts — on a public
                // demo, a login box with no discoverable credentials is a dead end.
                // permitAll() on the form keeps the page and its POST reachable
                // while signed out.
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());
        return http.build();
    }

    /**
     * Two demo users. Passwords use the {noop} prefix (plain text) so they work
     * with the delegating password encoder below — fine for learning, never for
     * production.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails john = User.withUsername("john")
                .password("{noop}password")
                .roles("USER")
                .build();
        UserDetails jane = User.withUsername("jane")
                .password("{noop}password")
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(john, jane);
    }

    /**
     * A delegating encoder understands the {noop} / {bcrypt} prefixes. It is used
     * both for the user passwords above and for verifying the {noop} client secret
     * in the Authorization Server.
     *
     * Intentionally ONE shared bean: don't split this into separate encoders —
     * the Authorization Server resolves this same bean to check the
     * "{noop}bruno-secret" client secret, so replacing it with a plain
     * BCryptPasswordEncoder would break the client_credentials flow.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
