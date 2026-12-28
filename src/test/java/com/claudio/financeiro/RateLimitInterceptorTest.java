package com.claudio.financeiro;

import com.claudio.financeiro.config.RateLimitInterceptor;
import com.claudio.financeiro.service.RateLimiterService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.mockito.Mockito.*;

class RateLimitInterceptorTest {

    private final RateLimiterService limiter = mock(RateLimiterService.class);
    private final RateLimitInterceptor interceptor = new RateLimitInterceptor(limiter);

    @Test
    void deveContarPeloIpDoVisitanteInformadoPeloCloudflare() throws Exception {
        MockHttpServletRequest requisicao = requisicao();
        requisicao.addHeader("CF-Connecting-IP", "203.0.113.7");

        interceptor.preHandle(requisicao, new MockHttpServletResponse(), new Object());

        verify(limiter).excedeuLimite("/auth/login:203.0.113.7");
    }

    @Test
    void semOCabecalhoDeveUsarOEnderecoDaConexao() throws Exception {
        interceptor.preHandle(requisicao(), new MockHttpServletResponse(), new Object());

        verify(limiter).excedeuLimite("/auth/login:10.0.0.1");
    }

    private MockHttpServletRequest requisicao() {
        MockHttpServletRequest requisicao = new MockHttpServletRequest("POST", "/auth/login");
        requisicao.setRemoteAddr("10.0.0.1");
        return requisicao;
    }
}
