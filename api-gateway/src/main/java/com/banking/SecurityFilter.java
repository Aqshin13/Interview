package com.banking;


import io.jsonwebtoken.*;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import io.jsonwebtoken.security.Keys;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Configuration
public class SecurityFilter implements GatewayFilter {

    SecretKey key = Keys.hmacShaKeyFor("secret-must-be-at-least-32-chars".getBytes());


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {


        String token = extractJwtFromRequest(exchange
                .getRequest()
                .getHeaders()
                .getFirst("Authorization"));

        if (token==null || token.isEmpty()) {
            return reject(exchange, HttpStatus.UNAUTHORIZED);
        }
        User user=null;
        try{
            user = verifyToken(token);
        } catch (ExpiredJwtException e) {
            return rejectWithBody(exchange, HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED");
        } catch (JwtException e) {
            return rejectWithBody(exchange, HttpStatus.UNAUTHORIZED, "INVALID_TOKEN");
        }

        ServerHttpRequest mutatedRequest = exchange.getRequest()
                .mutate()
                .header("customer-id", user.customerId()+"")
                .build();

        ServerWebExchange mutatedExchange = exchange
                .mutate()
                .request(mutatedRequest)
                .build();
        return chain.filter(mutatedExchange);
    }

    private Mono<Void> rejectWithBody(ServerWebExchange exchange,
                                      HttpStatus status,
                                      String errorCode) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        String body = """
        {"status": %d, "code": "%s"}
        """.formatted(status.value(), errorCode);

        DataBuffer buffer = response.bufferFactory()
                .wrap(body.getBytes(StandardCharsets.UTF_8));

        return response.writeWith(Mono.just(buffer));
    }

    private String extractJwtFromRequest(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        return exchange.getResponse().setComplete();
    }

    public User verifyToken(String token) {
        ObjectMapper mapper = new ObjectMapper();
        JwtParser parser = Jwts.parserBuilder().setSigningKey(key).build();
        Jws<Claims> claims = parser.parseClaimsJws(token);
        var subject = claims.getBody().getSubject();
        var tokenSubject = mapper.readValue(subject, TokenSubject.class);
        return new User(tokenSubject.id(),tokenSubject.customerId());

    }


    public record TokenSubject(UUID id, long customerId) {
    }

    public record User(UUID id,long customerId) {
    }
}
