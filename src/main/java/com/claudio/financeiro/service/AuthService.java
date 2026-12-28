package com.claudio.financeiro.service;

import com.claudio.financeiro.config.DemoDataSeeder;
import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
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
        Usuario encontrado = usuarioRepository.findByEmail(email).orElse(null);

        if (encontrado == null || !passwordEncoder.matches(senha, encontrado.getSenha())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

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
