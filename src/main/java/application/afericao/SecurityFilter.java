package application.afericao;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class SecurityFilter extends OncePerRequestFilter {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private AppUserDataService userDataService;

    /**
     * Extrai o token JWT do cabeçalho Authorization (Bearer <token>)
     */
    private String getToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        try {
            String token = this.getToken(request);

            if (token != null) {
                String subject = tokenService.getSubject(token); // extrai o usuário do token

                if (subject != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails usuario = userDataService.loadUserByUsername(subject);

                    // Cria objeto de autenticação
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    usuario, null, usuario.getAuthorities());

                    // Registra autenticação no contexto do Spring Security
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception e) {
            // Caso o token seja inválido ou expirado
            System.out.println("❌ Erro ao validar token: " + e.getMessage());
            SecurityContextHolder.clearContext(); // limpa o contexto
        }

        filterChain.doFilter(request, response);
    }
}
