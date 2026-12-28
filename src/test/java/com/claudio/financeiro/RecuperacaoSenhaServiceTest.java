package com.claudio.financeiro;

import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.UsuarioRepository;
import com.claudio.financeiro.service.RateLimiterService;
import com.claudio.financeiro.service.RecuperacaoSenhaService;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RecuperacaoSenhaServiceTest {

    private static final String EMAIL = "claudio@teste.com";

    private final UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
    private final JavaMailSender mailSender = mock(JavaMailSender.class);
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final RecuperacaoSenhaService servico = new RecuperacaoSenhaService(usuarioRepository, encoder,
            mailSender, new RateLimiterService());

    @Test
    void deveTrocarASenhaERegistrarOMomento() {
        Usuario usuario = contaComCodigo("123456", 10);

        servico.redefinir(EMAIL, "123456", "SenhaNova1");

        assertTrue(encoder.matches("SenhaNova1", usuario.getSenha()));
        assertNotNull(usuario.getSenhaAlteradaEm());
        assertNull(usuario.getCodigoRecuperacao());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void naoDeveAceitarOCodigoDeOutraConta() {
        contaComCodigo("123456", 10);

        assertEquals(400, status(() -> servico.redefinir("outra@teste.com", "123456", "SenhaNova1")));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void naoDeveAceitarCodigoExpirado() {
        contaComCodigo("123456", -1);

        assertEquals(400, status(() -> servico.redefinir(EMAIL, "123456", "SenhaNova1")));
    }

    @Test
    void deveBloquearDepoisDeCincoTentativas() {
        contaComCodigo("123456", 10);
        for (int i = 0; i < 5; i++) {
            assertEquals(400, status(() -> servico.redefinir(EMAIL, "000000", "SenhaNova1")));
        }

        assertEquals(429, status(() -> servico.redefinir(EMAIL.toUpperCase(), "123456", "SenhaNova1")));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveGuardarOCodigoApenasComoHash() {
        Usuario usuario = contaComCodigo("123456", 10);

        servico.enviarCodigo(EMAIL);

        assertTrue(usuario.getCodigoRecuperacao().startsWith("$2"));
    }

    @Test
    void naoDeveFalharQuandoOEmailNaoPodeSerEnviado() {
        contaComCodigo("123456", 10);
        doThrow(new MailSendException("indisponível")).when(mailSender).send(any(SimpleMailMessage.class));

        assertDoesNotThrow(() -> servico.enviarCodigo(EMAIL));
    }

    @Test
    void deveLimitarOsPedidosDeCodigoPorConta() {
        contaComCodigo("123456", 10);

        for (int i = 0; i < 5; i++) {
            servico.enviarCodigo(EMAIL);
        }

        verify(mailSender, times(3)).send(any(SimpleMailMessage.class));
    }

    private Usuario contaComCodigo(String codigo, int minutosDeValidade) {
        Usuario usuario = new Usuario();
        usuario.setEmail(EMAIL);
        usuario.setSenha("hashAntigo");
        usuario.setCodigoRecuperacao(encoder.encode(codigo));
        usuario.setCodigoRecuperacaoExpiracao(LocalDateTime.now().plusMinutes(minutosDeValidade));
        when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(usuario));
        return usuario;
    }

    private int status(Runnable chamada) {
        return assertThrows(ResponseStatusException.class, chamada::run).getStatusCode().value();
    }
}
