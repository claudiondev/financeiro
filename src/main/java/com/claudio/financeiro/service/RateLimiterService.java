package com.claudio.financeiro.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiting por janela deslizante: para cada identificador (ex: "login:127.0.0.1"),
 * guarda os timestamps das tentativas recentes e bloqueia quando excedem o limite.
 *
 * Implementação em memória — não distribui entre múltiplas instâncias. Para produção
 * com múltiplos nós, considerar Bucket4j + Redis.
 */
@Service
public class RateLimiterService {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterService.class);

    private static final long JANELA_MS = 15 * 60 * 1000L;
    private static final int LIMITE_MAXIMO = 10;
    private static final int MAXIMO_DE_CHAVES = 10_000;

    private final ConcurrentHashMap<String, List<Long>> tentativas = new ConcurrentHashMap<>();

    public boolean excedeuLimite(String identificador) {
        return excedeuLimite(identificador, LIMITE_MAXIMO);
    }

    public boolean excedeuLimite(String identificador, int limiteMaximo) {
        long agora = System.currentTimeMillis();
        descartarExpirados(agora);

        // compute() é atômico, evitando race condition entre requisições paralelas
        int total = tentativas.compute(identificador, (chave, lista) -> {
            if (lista == null) {
                lista = new ArrayList<>();
            }
            lista.removeIf(timestamp -> agora - timestamp > JANELA_MS);
            lista.add(agora);
            return lista;
        }).size();

        if (total > limiteMaximo) {
            // Só o que vem antes de "|": o restante é o e-mail da conta, que não vai para o log
            log.warn("Rate limit excedido para '{}': {} tentativas em {} minutos",
                    identificador.split("\\|")[0], total, JANELA_MS / 60000);
            return true;
        }

        return false;
    }

    /** Zera a contagem, por exemplo depois de um login correto. */
    public void limpar(String identificador) {
        tentativas.remove(identificador);
    }

    // Sem isso, chaves inventadas por quem chama acumulariam na memória para sempre
    private void descartarExpirados(long agora) {
        if (tentativas.size() < MAXIMO_DE_CHAVES) {
            return;
        }
        tentativas.values().removeIf(lista -> agora - lista.get(lista.size() - 1) > JANELA_MS);
    }
}
