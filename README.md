# Sistema de Controle de Estoque e Vendas

Aplicação web desenvolvida em **Java 17 + Spring Boot** com arquitetura em camadas (Model, Repository, Service, Controller) e frontend desacoplado em HTML5, CSS3 e JavaScript puro.

## Funcionalidades Entregues (Sprints 1 a 4)
- **Sprint 1:** Arquitetura base Maven/Spring Boot, herança via `EntidadeBase` e Gestão de Categorias.
- **Sprint 2:** Gestão de Fornecedores, Catálogo de Produtos (composição) e Alertas de Estoque Mínimo.
- **Sprint 3:** Frente de Caixa (PDV), baixa automática de estoque e Histórico de Vendas.
- **Sprint 4 (Final):** Persistência local em arquivos JSON (`dados/`), Exportação de Relatórios CSV e Dashboard Gerencial Consolidado.

## Como Executar
1. Execute `EstoqueApplication.java` ou rode `mvn spring-boot:run`.
2. Acesse `http://localhost:8080` no navegador.
