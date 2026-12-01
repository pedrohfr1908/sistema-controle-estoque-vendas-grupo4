package com.comercio.estoque.repository;

import com.comercio.estoque.model.Fornecedor;
import com.comercio.estoque.util.PersistenciaJsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class FornecedorRepository {
    private static final String ARQUIVO = "fornecedores.json";
    private final List<Fornecedor> fornecedores = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    @PostConstruct
    public void carregarDados() {
        fornecedores.addAll(PersistenciaJsonUtil.carregarLista(ARQUIVO, new TypeReference<>() {}));
        long maxId = fornecedores.stream().mapToLong(f -> f.getId() != null ? f.getId() : 0L).max().orElse(0L);
        geradorId.set(maxId + 1);
    }

    public Fornecedor salvar(Fornecedor fornecedor) {
        if (fornecedor.getId() == null) {
            fornecedor.setId(geradorId.getAndIncrement());
            fornecedores.add(fornecedor);
        }
        sincronizar();
        return fornecedor;
    }

    public void sincronizar() {
        PersistenciaJsonUtil.salvarLista(ARQUIVO, fornecedores);
    }

    public List<Fornecedor> listarTodos() {
        return fornecedores.stream()
                .filter(Fornecedor::isAtivo)
                .toList();
    }

    public Optional<Fornecedor> buscarPorId(Long id) {
        return fornecedores.stream()
                .filter(f -> f.getId().equals(id) && f.isAtivo())
                .findFirst();
    }
}
