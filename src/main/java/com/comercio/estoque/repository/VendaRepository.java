package com.comercio.estoque.repository;

import com.comercio.estoque.model.Venda;
import com.comercio.estoque.util.PersistenciaJsonUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class VendaRepository {
    private static final String ARQUIVO = "vendas.json";
    private final List<Venda> vendas = new ArrayList<>();
    private final AtomicLong geradorId = new AtomicLong(1);

    @PostConstruct
    public void carregarDados() {
        vendas.addAll(PersistenciaJsonUtil.carregarLista(ARQUIVO, new TypeReference<>() {}));
        long maxId = vendas.stream().mapToLong(v -> v.getId() != null ? v.getId() : 0L).max().orElse(0L);
        geradorId.set(maxId + 1);
    }

    public Venda salvar(Venda venda) {
        if (venda.getId() == null) {
            venda.setId(geradorId.getAndIncrement());
            vendas.add(venda);
        }
        sincronizar();
        return venda;
    }

    public void sincronizar() {
        PersistenciaJsonUtil.salvarLista(ARQUIVO, vendas);
    }

    public List<Venda> listarTodas() {
        return vendas.stream()
                .filter(Venda::isAtivo)
                .toList();
    }

    public Optional<Venda> buscarPorId(Long id) {
        return vendas.stream()
                .filter(v -> v.getId().equals(id) && v.isAtivo())
                .findFirst();
    }
}