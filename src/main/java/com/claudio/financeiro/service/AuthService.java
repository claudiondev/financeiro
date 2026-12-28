package com.claudio.financeiro.service;

import com.claudio.financeiro.config.DemoDataSeeder;
import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;

@Service
public class AuthService {

    private static final int SENHAS_ERRADAS_POR_CONTA = 5;

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final RateLimiterService rateLimiterService;

    public AuthService(UsuarioRepository usuarioRepository, JwtService jwtService,
                       PasswordEncoder passwordEncoder, RateLimiterService rateLimiterService) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.rateLimiterService = rateLimiterService;
    }

    public void registrar(String email, String senha, String nome) {
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(senha));
        usuario.setNome(nome);
        usuarioRepository.save(usuario);
    }

    public String login(String email, String senha) {
        // Conta toda tentativa antes de conferir a senha; o acerto zera a contagem
        String chave = "login-conta|" + email.trim().toLowerCase(Locale.ROOT);
        if (rateLimiterService.excedeuLimite(chave, SENHAS_ERRADAS_POR_CONTA)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas. Aguarde 15 minutos antes de tentar novamente.");
        }
        Usuario encontrado = usuarioRepository.findByEmail(email).orElse(null);

        if (encontrado == null || !passwordEncoder.matches(senha, encontrado.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        rateLimiterService.limpar(chave);
        return jwtService.gerarToken(encontrado.getEmail());
    }

    // Sem senha: qualquer visitante pode entrar na conta demo pra avaliar o app. A escrita
    // fica bloqueada pelo DemoReadOnlyInterceptor, então não há risco em pular a checagem aqui.
    public String loginDemo() {
        Usuario demo = usuarioRepository.findByEmail(DemoDataSeeder.EMAIL_DEMO)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Conta demo indisponível no momento"));
        return jwtService.gerarToken(demo.getEmail());
    }
}
