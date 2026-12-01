package com.comercio.estoque.repository;

import com.comercio.estoque.model.Produto;
import com.comercio.estoque.util.PersistenciaJsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class ProdutoRepository {
    private static final String ARQUIVO = "produtos.json";
    private final List<Produto> produtos = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    @PostConstruct
    public void carregarDados() {
        produtos.addAll(PersistenciaJsonUtil.carregarLista(ARQUIVO, new TypeReference<>() {}));
        long maxId = produtos.stream().mapToLong(p -> p.getId() != null ? p.getId() : 0L).max().orElse(0L);
        geradorId.set(maxId + 1);
    }

    public Produto salvar(Produto produto) {
        if (produto.getId() == null) {
            produto.setId(geradorId.getAndIncrement());
            produtos.add(produto);
        }
        sincronizar();
        return produto;
    }

    public void sincronizar() {
        PersistenciaJsonUtil.salvarLista(ARQUIVO, produtos);
    }

    public List<Produto> listarTodos() {
        return produtos.stream()
                .filter(Produto::isAtivo)
                .toList();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return produtos.stream()
                .filter(p -> p.getId().equals(id) && p.isAtivo())
                .findFirst();
    }
}
