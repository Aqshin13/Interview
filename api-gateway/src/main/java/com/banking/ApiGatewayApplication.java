package com.banking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayApplication {


	@Autowired
	private  SecurityFilter securityFilter;

	public static void main(String[] args) {
		SpringApplication.run(ApiGatewayApplication.class, args);
	}



	@Bean
	public RouteLocator router(RouteLocatorBuilder routeLocatorBuilder) {
		return routeLocatorBuilder.routes()
				.route(p -> p
						.path("/api/v1/customer/add")
						.uri("http://localhost:8080"))
				.route(p -> p
						.path("/api/v1/customer/**")
						.filters(f->f.filter(securityFilter))
						.uri("http://localhost:8080"))
				.route(p -> p
						.path("/api/v1/transaction/**")
						.filters(f->f.filter(securityFilter))
						.uri("http://localhost:8084"))
				.route(p -> p
						.path("/api/v1/auth/**")
						.uri("http://localhost:8085"))
				.route(p -> p
						.path("/api/v1/transfer/**")
						.filters(f->f.filter(securityFilter))
						.uri("http://localhost:8082")).build();

	}
}
