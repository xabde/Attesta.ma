
package ma.attesta.document.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import ma.attesta.document.client.AuthServiceClient;
import ma.attesta.document.dto.AuthUserResponse;
import ma.attesta.document.exception.ServiceUnavailableException;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    private static final Set<String> ALLOWED_ROLES = Set.of(
            "ADMIN",
            "COMPANY_ADMIN",
            "EMPLOYEE",
            "CLIENT"
    );

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        log.info("========== JWT FILTER START ==========");

        log.info("Request: {} {}",
                request.getMethod(),
                request.getRequestURI());

        String authorization =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        log.info("Authorization header present: {}",
                authorization != null);

        log.info("Bearer prefix valid: {}",
                authorization != null
                        && authorization.startsWith("Bearer "));

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {

            log.warn("Authorization header missing or invalid");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7).trim();

        AuthUserResponse user;

        try {

            log.info("Calling Auth Service...");

            user = authServiceClient.getCurrentUser(token);

            log.info("Auth Service user received: {}",
                    user != null);

            if (user != null) {

                log.info("User ID: {}", user.getId());
                log.info("User Role: {}", user.getRole());
            }

        } catch (ServiceUnavailableException ex) {

            log.error("Authentication service unavailable");

            SecurityContextHolder.clearContext();

            response.setStatus(503);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    "{\"status\":503,"
                            + "\"message\":\"Authentication service unavailable\"}"
            );

            return;
        }

        if (user == null
                || user.getId() == null
                || user.getRole() == null
                || !ALLOWED_ROLES.contains(user.getRole())) {

            log.warn("Authentication rejected: invalid user or role");

            SecurityContextHolder.clearContext();

            response.setStatus(401);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            response.getWriter().write(
                    "{\"status\":401,"
                            + "\"message\":\"Invalid or expired token\"}"
            );

            return;
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        user,
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" + user.getRole()
                                )
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        log.info("Security context authenticated: {}",
                authentication.isAuthenticated());

        log.info("Granted authorities: {}",
                authentication.getAuthorities());

        log.info("========== JWT FILTER END ==========");

        filterChain.doFilter(request, response);
    }
}
