package com.claudio.financeiro;

import com.claudio.financeiro.model.CategoriaGasto;
import com.claudio.financeiro.model.GastoFixo;
import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.GastoFixoRepository;
import com.claudio.financeiro.repository.GastoRepository;
import com.claudio.financeiro.repository.UsuarioRepository;
import com.claudio.financeiro.service.GeracaoContasFixasService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mail.javamail.JavaMailSender;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class GeracaoContasFixasConcorrenciaTest {

    private static final int SIMULTANEAS = 4;

    @Autowired private GeracaoContasFixasService servico;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private GastoFixoRepository gastoFixoRepository;
    @Autowired private GastoRepository gastoRepository;
    @Autowired private Clock relogio;

    @MockBean private JavaMailSender mailSender;

    @Test
    void chamadasSimultaneasGeramUmUnicoLancamentoSemErro() throws Exception {
        Usuario usuario = new Usuario();
        usuario.setEmail("corrida" + System.nanoTime() + "@teste.com");
        usuario.setSenha("senha-irrelevante");
        usuario = usuarioRepository.save(usuario);
        LocalDate hoje = LocalDate.now(relogio);

        GastoFixo fixo = new GastoFixo();
        fixo.setUsuario(usuario);
        fixo.setCategoria(CategoriaGasto.MORADIA);
        fixo.setValor(new BigDecimal("500.00"));
        fixo.setDescricao("Aluguel");
        fixo.setDiaVencimento(28);
        fixo.setDataInicio(hoje.withDayOfMonth(1));
        fixo = gastoFixoRepository.save(fixo);

        Long usuarioId = usuario.getId();
        ExecutorService executor = Executors.newFixedThreadPool(SIMULTANEAS);
        List<Future<?>> chamadas = new ArrayList<>();
        for (int i = 0; i < SIMULTANEAS; i++) {
            chamadas.add(executor.submit(() ->
                    servico.garantirGastosDoMesGerados(usuarioId, hoje.getMonthValue(), hoje.getYear())));
        }
        for (Future<?> chamada : chamadas) {
            chamada.get();
        }
        executor.shutdown();

        assertEquals(1, gastoRepository.countByGastoFixoId(fixo.getId()));
    }
}
