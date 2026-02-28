package com.internship.tracking.project.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.internship.tracking.project.entity.User;

import com.internship.tracking.project.repository.UserRepository;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtFilter extends GenericFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    public void doFilter(ServletRequest request,
                         ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String authHeader = httpRequest.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            // 🔥 FORCE CLEAN: Remove all double quotes from the string
            token = token.replace("\"", "").trim(); 
            
            System.out.println("DEBUG: Cleaned Token: [" + token + "]"); // Check your console for this!

            try {
                String email = jwtService.extractEmail(token);
                User user = userRepository.findByEmail(email).orElse(null);

                if (user != null && org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null) {
                    org.springframework.security.authentication.UsernamePasswordAuthenticationToken authToken = 
                        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                            user, null, new java.util.ArrayList<>()
                        );
                    authToken.setDetails(new org.springframework.security.web.authentication.WebAuthenticationDetailsSource().buildDetails(httpRequest));
                    org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    httpRequest.setAttribute("user", user);
                }
            } catch (Exception e) {
                // 🛡️ If token is still bad, just ignore it and let the request fail as "Unauthenticated"
                // rather than throwing a 500 error.
                System.err.println("JWT Parsing failed: " + e.getMessage());
            }
        }

        chain.doFilter(request, response);
    }
}