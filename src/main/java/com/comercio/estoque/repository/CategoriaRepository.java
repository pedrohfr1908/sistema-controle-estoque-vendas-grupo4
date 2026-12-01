package com.comercio.estoque.repository;

import com.comercio.estoque.model.Categoria;
import com.comercio.estoque.util.PersistenciaJsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class CategoriaRepository {
    private static final String ARQUIVO = "categorias.json";
    private final List<Categoria> categorias = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    @PostConstruct
    public void carregarDados() {
        categorias.addAll(PersistenciaJsonUtil.carregarLista(ARQUIVO, new TypeReference<>() {}));
        long maxId = categorias.stream().mapToLong(c -> c.getId() != null ? c.getId() : 0L).max().orElse(0L);
        geradorId.set(maxId + 1);
    }

    public Categoria salvar(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setId(geradorId.getAndIncrement());
            categorias.add(categoria);
        }
        sincronizar();
        return categoria;
    }

    public void sincronizar() {
        PersistenciaJsonUtil.salvarLista(ARQUIVO, categorias);
    }

    public List<Categoria> listarTodas() {
        return categorias.stream()
                .filter(Categoria::isAtivo)
                .toList();
    }

    public Optional<Categoria> buscarPorId(Long id) {
        return categorias.stream()
                .filter(c -> c.getId().equals(id) && c.isAtivo())
                .findFirst();
    }
}
