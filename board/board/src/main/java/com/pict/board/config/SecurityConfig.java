package com.pict.board.config;

import com.pict.board.service.AuthService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

	public static final String AUTHENTICATED_USER_ID = "authenticatedUserId";

	@Bean
	Clock tokenClock() {
		return Clock.systemUTC();
	}

	@Bean
	FilterRegistrationBean<BoardAuthenticationFilter> boardAuthentication(AuthService authService, JsonMapper jsonMapper) {
		var registration = new FilterRegistrationBean<>(new BoardAuthenticationFilter(authService, jsonMapper));
		registration.addUrlPatterns("/api/boards/*");
		return registration;
	}
}
