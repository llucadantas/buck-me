# TASKS — Plano de Execução do Projeto `buck-me` (MVP)

Este documento detalha o backlog do **buck-me** ajustado para o MVP sem conexão com bancos: todo o controle de **Cartões** (com limites e faturas), **Gastos** (mensais e sazonais) e **Rendas** (fixas e lucros sazonais) é feito diretamente pelas rotas da API e consumido pela interface web.

> **Regra de trabalho**: todas as implementações devem seguir a estrutura de pacotes (`common`, `cartoes`, `gastos`, `rendas`) e o uso obrigatório da língua portuguesa no código definidos em [AGENTS.MD](../AGENTS.MD).

---

## Fase 0 — Fundação & Setup (Base Inicial)
- [x] **F0.1 — Projeto base Spring Boot 4.2 + Java 21 + H2**
  - `pom.xml` configurado com `spring-boot-starter-parent:4.2.0`, Web, Validation, JPA, Actuator, H2 Console e Test.
  - `application.yml` configurado com H2 em memória (`jdbc:h2:mem:buckme`) e `open-in-view: false`.
- [x] **F0.2 — Estrutura de pacotes por feature e regras**
  - Pacotes definidos: `common` (`config/`, `exception/`), `cartoes` (`controller/`, `model/`, `service/`), `gastos` e `rendas`.
  - `TratadorGlobalExcecoes` configurado com `ProblemDetail` (RFC 7807).
  - Documentação `AGENTS.MD` e `docs/TASKS.MD` alinhadas ao MVP.
- [x] **F0.3 — Padronização de build e evolução futura de banco**
  - **Detalhes**: adicionar Maven Wrapper (`mvnw` / `mvnw.cmd`) e, após o MVP em H2, preparar perfil `postgres` com `docker-compose.yml` e Flyway.

---

## Momento 1 — Desenvolvimento da API Principal (`cartoes`, `gastos`, `rendas`)

Objetivo: implementar as entidades simples do MVP, suas regras de negócio e todas as rotas REST para gerenciamento financeiro pessoal.

### 1.1 Feature de Cartões e Faturas (`cartoes/`)
- [x] **M1.1 — Modelagem e CRUD de Cartões (`Cartao`)**
  - **Objetivo**: cadastrar e gerenciar cartões diretamente pela API sem dependência bancária.
  - **Detalhes**:
    - Entidade `Cartao` em `cartoes/model/`: `id`, `nome` (nome do cartão), `limite` (`BigDecimal`), `diaFechamento` (opcional), `diaVencimento` (opcional), `ativo`.
    - DTOs em `record` com validação (`@NotBlank`, `@Positive`).
    - Rotas em `CartaoController`: `POST /api/cartoes`, `GET /api/cartoes`, `GET /api/cartoes/{id}`, `PUT /api/cartoes/{id}`, `DELETE /api/cartoes/{id}` (ou inativação).
    - Retornar junto o cálculo de **limite utilizado** (soma das faturas em aberto) e **limite disponível**.

- [x] **M1.2 — Modelagem e Rotas de Faturas (`Fatura`)**
  - **Objetivo**: registrar e acompanhar todas as faturas de cada cartão por competência.
  - **Detalhes**:
    - Entidade `Fatura`: `id`, `cartao`, `competencia` (`YearMonth`), `valor` (`BigDecimal`), `dataVencimento` (`LocalDate`), `status` (`ABERTA`, `FECHADA`, `PAGA`).
    - Rotas para cadastrar/atualizar fatura de um cartão (`POST /api/cartoes/{cartaoId}/faturas`, `PUT /api/faturas/{id}`), marcar como paga (`PATCH /api/faturas/{id}/pagar`) e excluir.
    - Visão unificada de todas as faturas (`GET /api/faturas`) com filtros por `competencia`, `status` e `cartaoId`, incluindo totalizador geral do período.

- [x] **M1.3 — Testes da feature `cartoes`**
  - **Detalhes**: testes unitários de cálculo de limite disponível/utilizado e testes de integração das rotas de cartões e faturas com H2.

### 1.2 Feature de Gastos (`gastos/`)
- [ ] **M1.4 — Modelagem e CRUD de Gastos (`Gasto`)**
  - **Objetivo**: controlar despesas classificadas entre gastos mensais e gastos sazonais.
  - **Detalhes**:
    - Entidade `Gasto` em `gastos/model/`: `id`, `descricao`, `valor` (`BigDecimal`), `data` (`LocalDate`), `competencia` (`YearMonth`), `tipo` (`TipoGasto`: `MENSAL`, `SAZONAL`), `observacao` (opcional).
    - Rotas em `GastoController`: `POST /api/gastos`, `GET /api/gastos`, `GET /api/gastos/{id}`, `PUT /api/gastos/{id}`, `DELETE /api/gastos/{id}`.
    - Filtros na listagem por `competencia` (ou `dataInicio`/`dataFim`) e `tipo` (`MENSAL` / `SAZONAL`), retornando também os totalizadores separados por tipo.

- [ ] **M1.5 — Testes da feature `gastos`**
  - **Detalhes**: testes unitários e de integração cobrindo criação, validação de valores e filtros/totalizadores por tipo (`MENSAL` vs `SAZONAL`).

### 1.3 Feature de Rendas (`rendas/`)
- [ ] **M1.6 — Modelagem e CRUD de Rendas (`Renda`)**
  - **Objetivo**: controlar entradas classificadas entre renda fixa e lucros sazonais.
  - **Detalhes**:
    - Entidade `Renda` em `rendas/model/`: `id`, `descricao`, `valor` (`BigDecimal`), `data` (`LocalDate`), `competencia` (`YearMonth`), `tipo` (`TipoRenda`: `FIXA`, `LUCRO_SAZONAL`), `observacao` (opcional).
    - Rotas em `RendaController`: `POST /api/rendas`, `GET /api/rendas`, `GET /api/rendas/{id}`, `PUT /api/rendas/{id}`, `DELETE /api/rendas/{id}`.
    - Filtros na listagem por `competencia` (ou `dataInicio`/`dataFim`) e `tipo` (`FIXA` / `LUCRO_SAZONAL`), retornando os totalizadores por tipo.

- [ ] **M1.7 — Testes da feature `rendas`**
  - **Detalhes**: testes unitários e de integração cobrindo criação, validação e filtros/totalizadores por tipo (`FIXA` vs `LUCRO_SAZONAL`).

### 1.4 Visão Consolidada e Documentação da API
- [ ] **M1.8 — Endpoint de Resumo Financeiro Mensal**
  - **Objetivo**: consolidar em uma única consulta a saúde financeira do mês.
  - **Detalhes**:
    - `GET /api/resumo?competencia=2026-12` retornando:
      - Total de rendas (`FIXA`, `LUCRO_SAZONAL` e total geral).
      - Total de gastos (`MENSAL`, `SAZONAL` e total geral).
      - Total de faturas de cartões da competência (pagas e em aberto).
      - Saldo líquido do mês (`totalRendas - totalGastos - totalFaturas`).

- [ ] **M1.9 — Documentação OpenAPI / Swagger e CORS**
  - **Detalhes**: adicionar `springdoc-openapi` para testar todas as rotas pelo navegador e configurar CORS em `common/config/` para o frontend.

---

## Momento 2 — Tela (Interface Web)

Objetivo: construir a interface visual para gerenciar cartões, faturas, gastos e rendas consumindo diretamente a API do `buck-me`.

### 2.1 Setup do Frontend
- [ ] **M2.1 — Inicializar projeto web e layout base**
  - **Detalhes**:
    - Criar aplicação frontend (ex.: React + TypeScript + Vite) consumindo a API REST.
    - Estruturar menu de navegação (Dashboard, Cartões e Faturas, Gastos, Rendas) e tratamento amigável de erros (`ProblemDetail`).

### 2.2 Telas do MVP
- [ ] **M2.2 — Dashboard Financeiro**
  - **Detalhes**:
    - Seletor de mês/competência.
    - Cards de resumo: Rendas (Fixas + Lucros Sazonais), Gastos (Mensais + Sazonais), Total de Faturas e Saldo Líquido.
    - Visão rápida das faturas pendentes e principais gastos do mês.

- [ ] **M2.3 — Tela de Cartões e Faturas**
  - **Detalhes**:
    - Listagem dos cartões cadastrados com nome, limite total, limite utilizado (barra de progresso) e limite disponível.
    - Formulário/modal para cadastrar ou editar cartão e lançar/atualizar faturas.
    - Painel centralizado com todas as faturas filtráveis por competência e status (`ABERTA`, `FECHADA`, `PAGA`), com ação rápida de "Marcar como paga".

- [ ] **M2.4 — Tela de Gastos**
  - **Detalhes**:
    - Listagem com abas ou filtro rápido entre **Todos**, **Gastos Mensais** e **Gastos Sazonais**.
    - Totalizadores dinâmicos e modal simples de cadastro/edição/exclusão.

- [ ] **M2.5 — Tela de Rendas**
  - **Detalhes**:
    - Listagem com filtro entre **Todas**, **Renda Fixa** e **Lucros Sazonais**.
    - Totalizadores dinâmicos e modal simples de cadastro/edição/exclusão.
