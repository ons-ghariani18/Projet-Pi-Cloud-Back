package com.PodCarthage.FlexBidaya.Security.jwt;

import java.io.IOException;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.PodCarthage.FlexBidaya.Security.services.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AuthTokenFilter extends OncePerRequestFilter {

	@Autowired
	private JwtUtils jwtUtils;

	@Autowired
	private UserDetailsServiceImpl userDetailsService;

	private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

	private final AntPathMatcher pathMatcher = new AntPathMatcher();

	// ✅ UNIQUEMENT les routes vraiment publiques (sans JWT)
	private static final List<String> EXCLUDED_PATHS = List.of(
			"/api/auth/**",
			"/api/bmc/join",
			"/api/bmc/view",
			// accès par token magique
			"/api/bmc/propose",    // accès par token magique
			"/signup",
			"/signin",
			"/forgot-password",
			"/reset-password",
			"/ws/**",          // ← ajouter
			"/topic/**",       // ← ajouter
			"/app/**",         // ← ajouter
			"/error"
	);

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
		String path = request.getRequestURI();
		boolean excluded = EXCLUDED_PATHS.stream()
				.anyMatch(pattern -> pathMatcher.match(pattern, path));
		logger.debug("Path: {} - Excluded: {}", path, excluded);
		return excluded;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request,
									HttpServletResponse response,
									FilterChain filterChain)
			throws ServletException, IOException {
		try {
			String jwt = parseJwt(request);

			// ✅ Logs de débogage ajoutés
			logger.debug(">>> Authorization header: {}", request.getHeader("Authorization"));
			logger.debug(">>> JWT extrait: {}", jwt);

			if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
				String username = jwtUtils.getUserNameFromJwtToken(jwt);
				logger.debug(">>> Username extrait du JWT: {}", username);

				UserDetails userDetails = userDetailsService.loadUserByUsername(username);
				UsernamePasswordAuthenticationToken authentication =
						new UsernamePasswordAuthenticationToken(
								userDetails, null, userDetails.getAuthorities());
				authentication.setDetails(
						new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authentication);
				logger.debug(">>> Authentication set pour: {}", username);
			} else {
				logger.debug(">>> JWT null ou invalide — pas d'authentification");
			}
		} catch (Exception e) {
			logger.error("Cannot set user authentication: {}", e.getMessage());
		}
		filterChain.doFilter(request, response);
	}

	private String parseJwt(HttpServletRequest request) {
		String headerAuth = request.getHeader("Authorization");
		if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
			return headerAuth.substring(7);
		}
		return null;
	}
}