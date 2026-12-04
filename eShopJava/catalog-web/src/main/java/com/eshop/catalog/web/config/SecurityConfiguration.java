package com.eshop.catalog.web.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.util.StringUtils;

/**
 * Replaces Microsoft.Identity.Web / cookie auth from Program.cs.
 * <ul>
 *   <li>{@code UseAzureActiveDirectory=false} (default, local dev): form login at /Account/Login that accepts any
 *   non-empty user name and password, exactly like the .NET AccountController.</li>
 *   <li>{@code UseAzureActiveDirectory=true}: OpenID Connect sign-in against Microsoft Entra ID using the same
 *   Azure:ActiveDirectory settings (Instance, TenantId, ClientId, ClientSecret).</li>
 * </ul>
 * Catalog Create/Edit/Delete require an authenticated user via {@code @PreAuthorize} (the [Authorize] equivalent).
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

    private static void common(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        new AntPathRequestMatcher("/api/**"),
                        new AntPathRequestMatcher("/uploadimage")))
                .exceptionHandling(e -> e.accessDeniedPage("/Account/AccessDenied"))
                .logout(logout -> logout
                        .logoutRequestMatcher(new OrRequestMatcher(
                                new AntPathRequestMatcher("/Account/Logout"),
                                new AntPathRequestMatcher("/Account/LogOff")))
                        .logoutSuccessUrl("/Catalog"));
    }

    @Bean
    @ConditionalOnProperty(name = "eshop.use-azure-active-directory", havingValue = "false", matchIfMissing = true)
    SecurityFilterChain localSecurityFilterChain(HttpSecurity http) throws Exception {
        common(http);
        http.formLogin(form -> form
                .loginPage("/Account/Login")
                .loginProcessingUrl("/Account/Login")
                .failureUrl("/Account/Login?error")
                .defaultSuccessUrl("/Catalog"));
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "eshop.use-azure-active-directory", havingValue = "false", matchIfMissing = true)
    AuthenticationProvider anyNonEmptyCredentialsProvider() {
        return new AuthenticationProvider() {
            @Override
            public Authentication authenticate(Authentication authentication) {
                String username = authentication.getName();
                Object password = authentication.getCredentials();
                if (!StringUtils.hasText(username) || password == null || !StringUtils.hasText(password.toString())) {
                    throw new BadCredentialsException("Invalid login attempt.");
                }
                var authorities = AuthorityUtils.createAuthorityList("ROLE_USER");
                var principal = new User(username, "", authorities);
                return UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);
            }

            @Override
            public boolean supports(Class<?> authentication) {
                return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
            }
        };
    }

    @Bean
    @ConditionalOnProperty(name = "eshop.use-azure-active-directory", havingValue = "true")
    SecurityFilterChain azureAdSecurityFilterChain(HttpSecurity http) throws Exception {
        common(http);
        http.oauth2Login(oauth -> oauth.loginPage("/oauth2/authorization/azure").defaultSuccessUrl("/Catalog"));
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(name = "eshop.use-azure-active-directory", havingValue = "true")
    ClientRegistrationRepository azureAdClientRegistrations(CatalogSettings settings) {
        CatalogSettings.AzureAd ad = settings.azureAd();
        String instance = StringUtils.hasText(ad.instance()) ? ad.instance() : "https://login.microsoftonline.com/";
        if (!instance.endsWith("/")) {
            instance += "/";
        }
        String tenant = StringUtils.hasText(ad.tenantId()) ? ad.tenantId() : "common";
        String base = instance + tenant;
        ClientRegistration registration = ClientRegistration.withRegistrationId("azure")
                .clientName("Microsoft Entra ID")
                .clientId(ad.clientId())
                .clientSecret(ad.clientSecret())
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_POST)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/signin-oidc")
                .scope("openid", "profile", "email")
                .authorizationUri(base + "/oauth2/v2.0/authorize")
                .tokenUri(base + "/oauth2/v2.0/token")
                .jwkSetUri(base + "/discovery/v2.0/keys")
                .issuerUri(base + "/v2.0")
                .userNameAttributeName("name")
                .build();
        return new InMemoryClientRegistrationRepository(registration);
    }
}
