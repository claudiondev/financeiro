package com.claudio.financeiro.repository;

import com.claudio.financeiro.model.GastoFixo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GastoFixoRepository extends JpaRepository<GastoFixo, Long> {

    List<GastoFixo> findByUsuarioId(Long usuarioId);

    // Ordem fixa por id para duas transações nunca travarem as linhas em ordem inversa
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM GastoFixo f WHERE f.usuario.id = :usuarioId AND f.ativo = true ORDER BY f.id")
    List<GastoFixo> travarAtivosDoUsuario(@Param("usuarioId") Long usuarioId);
}
