package com.flightbookingsystem.adminservice.filter;
import com.flightbookingsystem.adminservice.feign.AuthClient;
import com.flightbookingsystem.adminservice.model.ValidationResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;


@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private AuthClient userClient;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;

        // Extract token from Authorization header
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7).trim();
        }

        // If token is present and the user is not already authenticated
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                // Call the validateToken endpoint in User Service using Feign Client
                ResponseEntity<ValidationResponse> validationResponse = userClient.validate("Bearer " + token);

                // If the response is successful, proceed with authentication
                if (validationResponse.getStatusCode().is2xxSuccessful()) {
                    ValidationResponse responseBody = validationResponse.getBody();
                    String username = responseBody.getUsername();
                    String role = responseBody.getRole();

                    // Ensure the role has the correct "ROLE_" prefix
                    String formattedRole = role.startsWith("ROLE_") ? role : "ROLE_" + role;
                    // Create UserDetails object
                    UserDetails userDetails = new User(username, "", List.of(new SimpleGrantedAuthority(formattedRole)));

                    // Create authentication token
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication context
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            } catch (Exception e) {
                // If validation fails, return unauthorized status
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs");
    }
}
