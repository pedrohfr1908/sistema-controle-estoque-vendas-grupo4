package com.comercio.estoque.service;

import com.comercio.estoque.model.ItemVenda;
import com.comercio.estoque.model.Produto;
import com.comercio.estoque.model.Venda;
import com.comercio.estoque.repository.VendaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VendaService {
    private final VendaRepository vendaRepository;
    private final ProdutoService produtoService;

    public VendaService(VendaRepository vendaRepository, ProdutoService produtoService) {
        this.vendaRepository = vendaRepository;
        this.produtoService = produtoService;
    }

    public record ItemSolicitado(Long produtoId, int quantidade) {}

    public Venda registrarVenda(String formaPagamento, List<ItemSolicitado> itensSolicitados) {
        if (formaPagamento == null || formaPagamento.isBlank()) {
            throw new IllegalArgumentException("A forma de pagamento é obrigatória.");
        }
        if (itensSolicitados == null || itensSolicitados.isEmpty()) {
            throw new IllegalArgumentException("A venda deve conter ao menos um item.");
        }

        Venda venda = new Venda();
        venda.setFormaPagamento(formaPagamento);
        venda.setDataHora(LocalDateTime.now());

        for (ItemSolicitado req : itensSolicitados) {
            Produto produto = produtoService.buscarPorId(req.produtoId());
            produtoService.baixarEstoqueParaVenda(produto.getId(), req.quantidade());
            ItemVenda item = new ItemVenda(produto, req.quantidade());
            venda.adicionarItem(item);
        }

        return vendaRepository.salvar(venda);
    }

    public List<Venda> listarVendas() {
        return vendaRepository.listarTodas();
    }

    public double calcularFaturamentoTotal() {
        return vendaRepository.listarTodas().stream()
                .mapToDouble(Venda::getValorTotal)
                .sum();
    }

    public Map<String, Double> faturamentoPorFormaPagamento() {
        return vendaRepository.listarTodas().stream()
                .collect(Collectors.groupingBy(
                        Venda::getFormaPagamento,
                        Collectors.summingDouble(Venda::getValorTotal)
                ));
    }

    public List<Map<String, Object>> rankingProdutosMaisVendidos() {
        Map<String, Integer> contagem = new HashMap<>();
        for (Venda v : vendaRepository.listarTodas()) {
            for (ItemVenda item : v.getItens()) {
                if (item.getProduto() != null) {
                    contagem.merge(item.getProduto().getNome(), item.getQuantidade(), Integer::sum);
                }
            }
        }
        return contagem.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(e -> Map.<String, Object>of("produto", e.getKey(), "quantidadeVendida", e.getValue()))
                .toList();
    }

    public String exportarCsv() {
        StringBuilder sb = new StringBuilder();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        sb.append("ID;DataHora;FormaPagamento;QuantidadeItens;ValorTotal\n");
        for (Venda v : vendaRepository.listarTodas()) {
            sb.append(v.getId()).append(";")
              .append(v.getDataHora() != null ? v.getDataHora().format(fmt) : "-").append(";")
              .append(v.getFormaPagamento()).append(";")
              .append(v.getItens().size()).append(";")
              .append(String.format("%.2f", v.getValorTotal())).append("\n");
        }
        return sb.toString();
    }
}
