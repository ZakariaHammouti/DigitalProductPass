package org.dpp.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.dpp.backend.user.AccountStatus;
import org.dpp.backend.user.AppUser;
import org.dpp.backend.user.UserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

// Prüft bei jeder Anfrage, ob der angemeldete User noch ACTIVE ist.
// Wenn nicht: Session beenden → Anfrage gilt als "nicht angemeldet" → 401.
public class AccountStatusFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    public AccountStatusFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null) {
            Optional<AppUser> user = userRepository.findByUsername(authentication.getName());

            if (user.isEmpty() || user.get().accountStatus() != AccountStatus.ACTIVE) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                SecurityContextHolder.clearContext();
            } else if (Boolean.TRUE.equals(user.get().mustChangePassword())
                    && isBlockedPath(request.getRequestURI())) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("""
                        {"status":403,"title":"Forbidden","detail":"Bitte zuerst das Passwort ändern"}""");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isBlockedPath(String uri) {
        return uri.startsWith("/api/")
                && !uri.equals("/api/auth/me")
                && !uri.equals("/api/auth/password")
                && !uri.equals("/api/auth/logout");
    }
}
