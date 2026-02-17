package com.dev.usertask.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("securityUtils")
public class SecurityUtils {

	public String getLoggedUserId() {
		var auth = SecurityContextHolder.getContext().getAuthentication();

		if (auth == null || auth.getPrincipal() == null || auth.getPrincipal().equals("anonymousUser")) {
			throw new RuntimeException("User not authenticated");
		}

		return (String) auth.getPrincipal();
	}

	public String getRole() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		return auth.getAuthorities().iterator().next().getAuthority();
	}
}
