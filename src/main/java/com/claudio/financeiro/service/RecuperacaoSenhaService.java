package com.claudio.financeiro.service;

import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

/** Recuperação e redefinição de senha por código enviado ao e-mail da conta. */
@Service
public class RecuperacaoSenhaService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom SORTEIO = new SecureRandom();
    private static final int MENOR_CODIGO = 100_000;
    private static final int TOTAL_DE_CODIGOS = 900_000;
    private static final int MINUTOS_DE_VALIDADE = 15;
    private static final int PEDIDOS_POR_CONTA = 3;
    private static final int TENTATIVAS_POR_CONTA = 5;
    private static final String CODIGO_INVALIDO = "Código inválido ou expirado. Solicite um novo.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;
    private final RateLimiterService rateLimiterService;

    public RecuperacaoSenhaService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                                   JavaMailSender mailSender, RateLimiterService rateLimiterService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.rateLimiterService = rateLimiterService;
    }

    // Não informa se o e-mail existe: acima do limite ou sem conta, termina em silêncio
    public void enviarCodigo(String email) {
        if (rateLimiterService.excedeuLimite(chave("codigo-conta", email), PEDIDOS_POR_CONTA)) {
            return;
        }
        usuarioRepository.findByEmail(email).ifPresent(this::gerarEEnviar);
    }

    public void redefinir(String email, String codigo, String novaSenha) {
        if (rateLimiterService.excedeuLimite(chave("redefinir-conta", email), TENTATIVAS_POR_CONTA)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Muitas tentativas. Aguarde 15 minutos antes de tentar novamente.");
        }
        Usuario usuario = usuarioRepository.findByEmail(email)
                .filter(encontrado -> codigoConfere(encontrado, codigo))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, CODIGO_INVALIDO));

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuario.setSenhaAlteradaEm(LocalDateTime.now());
        usuario.setCodigoRecuperacao(null);
        usuario.setCodigoRecuperacaoExpiracao(null);
        usuarioRepository.save(usuario);
    }

    private void gerarEEnviar(Usuario usuario) {
        String codigo = String.valueOf(SORTEIO.nextInt(TOTAL_DE_CODIGOS) + MENOR_CODIGO);
        usuario.setCodigoRecuperacao(passwordEncoder.encode(codigo));
        usuario.setCodigoRecuperacaoExpiracao(LocalDateTime.now().plusMinutes(MINUTOS_DE_VALIDADE));
        usuarioRepository.save(usuario);

        SimpleMailMessage mensagem = new SimpleMailMessage();
        mensagem.setTo(usuario.getEmail());
        mensagem.setSubject("Recuperação de senha");
        mensagem.setText("Seu código de recuperação é: " + codigo
                + "\nEle expira em " + MINUTOS_DE_VALIDADE + " minutos.");
        try {
            mailSender.send(mensagem);
        } catch (MailException e) {
            log.warn("Falha ao enviar o código de recuperação para o usuário id={}: {}",
                    usuario.getId(), e.getClass().getSimpleName());
        }
    }

    private boolean codigoConfere(Usuario usuario, String codigo) {
        return usuario.getCodigoRecuperacao() != null
                && usuario.getCodigoRecuperacaoExpiracao() != null
                && LocalDateTime.now().isBefore(usuario.getCodigoRecuperacaoExpiracao())
                && passwordEncoder.matches(codigo, usuario.getCodigoRecuperacao());
    }

    private String chave(String finalidade, String email) {
        return finalidade + "|" + email.trim().toLowerCase(Locale.ROOT);
    }
}
