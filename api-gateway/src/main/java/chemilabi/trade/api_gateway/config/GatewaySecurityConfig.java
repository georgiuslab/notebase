package chemilabi.trade.api_gateway.config;

import chemilabi.trade.api_gateway.filter.RevokedSessionWebFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.oidc.web.server.logout.OidcClientInitiatedServerLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ReactiveClientRegistrationRepository;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.WebFilterExchange;
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationFailureHandler;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.web.server.WebSession;

@RequiredArgsConstructor
@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

    @Value("${app.frontend-url}")
    private String frontendUrl;
    private final ReactiveStringRedisTemplate redisTemplate;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http,
            ReactiveClientRegistrationRepository clientRegistrationRepository) {

        OidcClientInitiatedServerLogoutSuccessHandler logoutSuccessHandler =
                new OidcClientInitiatedServerLogoutSuccessHandler(clientRegistrationRepository);
        logoutSuccessHandler.setPostLogoutRedirectUri(frontendUrl);

        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/login/oauth2/code/**", "/oauth2/**", "/login/**",
                                "/v3/api-docs/**", "/api/v3/api-docs/**", "/swagger-ui/**", "/webjars/**").permitAll()
                        .anyExchange().authenticated()
                )
                .oauth2Login(login -> login
                        .authenticationSuccessHandler(
                                new RedirectServerAuthenticationSuccessHandler(frontendUrl))
                        .authenticationFailureHandler((WebFilterExchange webFilterExchange,
                                                       AuthenticationException exception) ->
                                webFilterExchange.getExchange().getSession()
                                        .flatMap(WebSession::invalidate)
                                        .then(new RedirectServerAuthenticationFailureHandler("/oauth2/authorization/keycloak")
                                                .onAuthenticationFailure(webFilterExchange, exception)))
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                )
                .addFilterAfter(new RevokedSessionWebFilter(redisTemplate), SecurityWebFiltersOrder.AUTHENTICATION)
                .logout(logout -> logout
                        .logoutSuccessHandler(logoutSuccessHandler)
                )
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED))
                );

        return http.build();
    }
}