package com.ecommerce.gateway;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import reactor.core.publisher.Mono;

@Configuration
public class GatewayConfig {

    @Bean
    public RedisRateLimiter redisRateLimiter(){
        return new RedisRateLimiter(15,30,1);
    }

    @Bean
    public KeyResolver hostNameKeyResolver() {
        return exchange -> exchange.getPrincipal()
                .map(principal -> principal.getName())
                .switchIfEmpty(Mono.just(exchange.getRequest().getRemoteAddress() == null
                        ? "anonymous" : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()));
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder){
        return builder.routes()
                .route("product-service", r ->
                        r.path("/products/**")
                                .filters(f -> f.retry(retryConfig -> retryConfig
                                                .setRetries(2)
                                                .setMethods(HttpMethod.GET)
                                        )
                                        .requestRateLimiter(config -> config
                                                .setRateLimiter(redisRateLimiter())
                                                .setKeyResolver(hostNameKeyResolver()))
                                        .circuitBreaker(config -> config
                                                .setName("ecomBreaker").setFallbackUri("forward:/fallback/products"))
                                        .rewritePath("/products(?<segment>/?.*)", "/api/products${segment}"))
                                .uri("lb://PRODUCT-SERVICE"))
                .route("user-service",r->
                        r.path("/users/**")
                                .filters(f->f.rewritePath("/users(?<segment>/?.*)",
                                        "/api/users${segment}"))
                                .uri("lb://USER-SERVICE"))
                .route("order-service",r->
                        r.path("/orders/**","/cart/**")
                                .filters(f->f.rewritePath("/(?<segment>.*)",
                                        "/api/${segment}"))
                                .uri("lb://ORDER-SERVICE"))
                .route("eureka-server",r->
                        r.path("/eureka/main")
                                .filters(f->f.rewritePath("/eureka/main","/"))
                                .uri("http://localhost:8761"))
                .route("eureka-server-static",r->
                        r.path("/eureka/**")
                                .uri("http://localhost:8761"))
                .build();
    }
}
