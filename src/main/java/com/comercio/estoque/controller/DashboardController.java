package com.comercio.estoque.controller;

import com.comercio.estoque.service.ProdutoService;
import com.comercio.estoque.service.VendaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final ProdutoService produtoService;
    private final VendaService vendaService;

    public DashboardController(ProdutoService produtoService, VendaService vendaService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
    }

    @GetMapping
    public Map<String, Object> obterIndicadores() {
        int totalProdutos = produtoService.listar().size();
        int produtosEstoqueBaixo = produtoService.listarComEstoqueBaixo().size();
        double valorTotalEstoque = produtoService.calcularValorTotalEstoque();
        int totalVendas = vendaService.listarVendas().size();
        double faturamentoTotal = vendaService.calcularFaturamentoTotal();
        double ticketMedio = totalVendas > 0 ? faturamentoTotal / totalVendas : 0.0;

        return Map.of(
                "totalProdutos", totalProdutos,
                "produtosEstoqueBaixo", produtosEstoqueBaixo,
                "valorTotalEstoque", valorTotalEstoque,
                "totalVendas", totalVendas,
                "faturamentoTotal", faturamentoTotal,
                "ticketMedio", ticketMedio,
                "faturamentoPorPagamento", vendaService.faturamentoPorFormaPagamento(),
                "topProdutos", vendaService.rankingProdutosMaisVendidos()
        );
    }
}
