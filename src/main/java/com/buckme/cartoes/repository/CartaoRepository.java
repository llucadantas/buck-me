package com.buckme.cartoes.repository;

import com.buckme.cartoes.model.Cartao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repositório JPA para persistência e consulta de cartões.
 */
public interface CartaoRepository extends JpaRepository<Cartao, Long> {

    List<Cartao> findAllByAtivoOrderByNomeAsc(boolean ativo);

    List<Cartao> findAllByOrderByNomeAsc();
}
