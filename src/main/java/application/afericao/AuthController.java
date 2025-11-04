package application.afericao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    /**
     * Endpoint de autenticação.
     * Recebe nomeDeUsuario e senha, e retorna um token JWT válido por 2 horas.
     */
    @PostMapping
    public ResponseEntity<?> login(@RequestBody Usuario usuario) {
        try {
            // Cria o token de autenticação
            UsernamePasswordAuthenticationToken authRequest =
                    new UsernamePasswordAuthenticationToken(
                            usuario.getNomeDeUsuario(),
                            usuario.getSenha());

            // Autentica o usuário usando o AuthenticationManager
            Authentication authentication = authenticationManager.authenticate(authRequest);

            // Recupera o usuário autenticado (UserDetails)
            Usuario usuarioAutenticado = (Usuario) authentication.getPrincipal();

            // Gera o token JWT
            String token = tokenService.generateToken(usuarioAutenticado);

            // Retorna o token no corpo da resposta (JSON)
            return ResponseEntity.ok(new TokenResponse(token));

        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("❌ Credenciais inválidas");
        }
    }

    // Classe auxiliar para retornar JSON de forma mais limpa
    private record TokenResponse(String token) {}
}
