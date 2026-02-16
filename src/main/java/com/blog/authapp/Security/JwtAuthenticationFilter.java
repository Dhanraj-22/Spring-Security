package com.blog.authapp.Security;

import com.blog.authapp.Exception.ResourceNotFoundException;
import com.blog.authapp.Helper.UserHelper;
import com.blog.authapp.repositories.UserRepo;
import io.jsonwebtoken.*;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Getter
@Setter
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    private final UserRepo userRepo;

   private Logger logger = Logger.getLogger(JwtAuthenticationFilter.class.getName());
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String jwt  = request.getHeader("Authorization");
        logger.info("Authentication header: " + jwt);
        if (jwt != null && jwt.startsWith("Bearer ")) {
            String token = jwt.substring(7);

            try {
                if (!jwtService.isAccessTokenValid(token)) {
                    filterChain.doFilter(request, response);
                    return;
                }
                Jws<Claims> parse = jwtService.parse(token);
                Claims playload = parse.getPayload();

                String useriD = playload.getSubject();
                UUID userId = UserHelper.parseUUID(useriD);

                userRepo.findById(userId).ifPresent(user -> {
                  List<GrantedAuthority> authorities=user.getRoles()==null ? List.of():user.getRoles().stream()
                          .map(roles -> new SimpleGrantedAuthority(roles.getName())).collect(Collectors.toList());
                  UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                          user.getEmail(),null,authorities
                  );
                  authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                  SecurityContextHolder.getContext().setAuthentication(authentication);

                });



            } catch (ExpiredJwtException e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } catch (MalformedJwtException e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } catch (JwtException e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            } catch (InsufficientAuthenticationException e) {
               throw new ResourceNotFoundException("User Are not Found");
            }
            catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            }

        }
        filterChain.doFilter(request, response);
    }
        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
            return request.getRequestURI().startsWith("/login");


    }
}
