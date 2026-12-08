package com.ecommerce.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http){
        return http
                .csrf(csrf-> csrf.disable())
                .authorizeExchange(exchange-> exchange
//                        chechk this pattern part if error fix will be /api/products/** mostly
                        .pathMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers(org.springframework.http.HttpMethod.GET, "/products", "/products/**").permitAll()
                        .pathMatchers("/products", "/products/**").hasRole("ADMIN")
                        .pathMatchers(org.springframework.http.HttpMethod.POST, "/users", "/users/").permitAll()
                        .pathMatchers("/users/me", "/orders", "/orders/**", "/cart", "/cart/**").authenticated()
                        .anyExchange().denyAll())
                .oauth2ResourceServer(oauth2->oauth2.jwt(jwt->
                        jwt.jwtAuthenticationConverter(grantedAuthoritiesExtractor())))
                .build();
    }

    private Converter<Jwt, Mono<AbstractAuthenticationToken>> grantedAuthoritiesExtractor(){
        ReactiveJwtAuthenticationConverter jwtAuthenticationConverter=
                new ReactiveJwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(jwt->{
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            if (realmAccess == null || !(realmAccess.get("roles") instanceof java.util.Collection<?> roles)) {
                return Flux.empty();
            }
            return Flux.fromIterable(roles)
                    .filter(String.class::isInstance)
                    .cast(String.class)
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toUpperCase(java.util.Locale.ROOT)));
        });

        return jwtAuthenticationConverter;
    }
}
