package com.example.security;

import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;

/**
 * Registers the Spring Security filter chain in the servlet container (no {@code web.xml}).
 */
public class SecurityWebApplicationInitializer extends AbstractSecurityWebApplicationInitializer {}
