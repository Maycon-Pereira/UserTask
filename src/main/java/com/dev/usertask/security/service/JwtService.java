package com.dev.usertask.security.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.dev.usertask.model.User;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secret;

	private static final String ISSUER = "usertask-api";

	// ACCESS TOKEN (15 min)
	public String generateAccessToken(User user) {
		Algorithm algorithm = Algorithm.HMAC256(secret);

		return JWT.create().withIssuer(ISSUER).withSubject(user.getId()).withClaim("role", user.getRole().name())
				.withExpiresAt(accessExpiration()).sign(algorithm);
	}

	// REFRESH TOKEN (7 dias)
	public String generateRefreshToken(User user) {
		Algorithm algorithm = Algorithm.HMAC256(secret);

		return JWT.create().withIssuer(ISSUER).withSubject(user.getId()).withExpiresAt(refreshExpiration())
				.sign(algorithm);
	}

	public String validateToken(String token) {
		Algorithm algorithm = Algorithm.HMAC256(secret);

		return JWT.require(algorithm).withIssuer(ISSUER).build().verify(token).getSubject();
	}

	public String getRole(String token) {
		Algorithm algorithm = Algorithm.HMAC256(secret);

		return JWT.require(algorithm).withIssuer(ISSUER).build().verify(token).getClaim("role").asString();
	}

	private Instant accessExpiration() {
		return LocalDateTime.now().plusMinutes(15).toInstant(ZoneOffset.of("-03:00"));
	}

	private Instant refreshExpiration() {
		return LocalDateTime.now().plusDays(7).toInstant(ZoneOffset.of("-03:00"));
	}
}
