# TASKS — Plano de Execução do Projeto `buck-me`

Este documento detalha o backlog do **buck-me** dividido nos três grandes momentos do projeto, precedidos pela base já estruturada na Fase 0.

> **Regra de trabalho**: todas as implementações devem seguir as diretrizes de arquitetura por feature, isolamento bancário e uso obrigatório da língua portuguesa no código definidas em [AGENTS.MD](../AGENTS.MD).

---

## Fase 0 — Fundação & Setup (Base Inicial)
- [x] **F0.1 — Projeto base Spring Boot 4.2 + Java 21 + H2**
  - `pom.xml` configurado com `spring-boot-starter-parent:4.2.0`, Web, Validation, JPA, Actuator, H2 Console e Test.
  - `application.yml` configurado com H2 em memória (`jdbc:h2:mem:buckme`) e `open-in-view: false`.
- [x] **F0.2 — Estrutura de pacotes por feature e regras**
  - Pacotes `compartilhado`, `financas`, `cartoes` e `integracoes/bancos/nucleo`.
  - Contratos iniciais (`ProvedorBancario`, `TransacaoNormalizada`, `FaturaNormalizada`) e `TratadorGlobalExcecoes` com `ProblemDetail`.
  - Documentação de regras em `AGENTS.MD`.
- [ ] **F0.3 — Padronização de build e perfil futuro PostgreSQL**
  - **Detalhes**: adicionar Maven Wrapper (`mvnw` / `mvnw.cmd`) e preparar `application-postgres.yml` + `docker-compose.yml` + Flyway para quando o projeto sair do H2 em memória.

---

## Momento 1 — Conexão com os Bancos (`integracoes/bancos/`)

Objetivo: construir toda a camada de integração bancária de forma isolada, extensível e idempotente, garantindo que cada instituição viva em sua própria pasta e não vaze detalhes proprietários para o domínio.

### 1.1 Núcleo de Integrações (`integracoes/bancos/nucleo`)
- [ ] **M1.1 — Registro e descoberta de provedores bancários**
  - **Objetivo**: permitir que novos bancos sejam plugados apenas criando uma nova pasta em `integracoes/bancos/<banco>` implementando `ProvedorBancario`.
  - **Detalhes**:
    - Criar `RegistroProvedoresBancarios` injetando `List<ProvedorBancario>` via Spring.
    - Expor busca por `idProvedor()` com exceção de domínio clara caso um banco não seja encontrado.
    - Garantir validação de unicidade de `idProvedor` na inicialização da aplicação.

- [ ] **M1.2 — Gestão de conexões e credenciais bancárias**
  - **Objetivo**: armazenar e gerenciar as conexões ativas do usuário com cada instituição.
  - **Detalhes**:
    - Criar entidade `ConexaoBancaria` (id, `idProvedor`, apelido, status `ATIVA`/`EXPIRADA`/`ERRO`, `ultimaSincronizacaoEm`, metadados não sensíveis).
    - Criar camada de proteção/criptografia para tokens/chaves de acesso (nunca expor em logs ou respostas da API).
    - Criar `RepositorioConexaoBancaria` e serviço público para ativar, pausar, atualizar credenciais e consultar status da conexão.

- [ ] **M1.3 — Serviço orquestrador de sincronização (`ServicoSincronizacaoBancaria`)**
  - **Objetivo**: coordenar a busca de transações e faturas nos provedores e repassar dados normalizados para o restante do sistema.
  - **Detalhes**:
    - Implementar fluxo de sincronização por conexão ou para todas as conexões ativas.
    - Definir janela padrão de busca (ex.: últimos 30 dias ou a partir de `ultimaSincronizacaoEm` com margem de segurança).
    - Publicar eventos de domínio (`TransacoesSincronizadasEvento`, `FaturasSincronizadasEvento`) ou invocar contratos públicos sem acoplar o conector ao JPA de `financas`/`cartoes`.
    - Registrar histórico/auditoria de execução (`ExecucaoSincronizacao`: início, fim, quantidade importada, status, mensagem de erro resumida).

- [ ] **M1.4 — Idempotência, resiliência e agendamento**
  - **Objetivo**: impedir duplicidade de dados e lidar com instabilidades externas de APIs bancárias.
  - **Detalhes**:
    - Garantir chave idempotente composta (`idProvedor` + `idExterno`) tanto para transações quanto para itens de fatura.
    - Configurar timeouts, política de retry com backoff exponencial para erros transitórios (HTTP 429/5xx) e tratamento de token expirado.
    - Criar job agendado (`@Scheduled`, configurável via `application.yml`) para sincronização periódica automática.

- [ ] **M1.5 — Testes do núcleo de integrações**
  - **Detalhes**: testes unitários com `ProvedorBancario` falso/mockado cobrindo descoberta de provedores, idempotência de reprocessamento e registro de falhas.

### 1.2 Conectores por Instituição (`integracoes/bancos/<banco>/`)
- [ ] **M1.6 — Definir arquitetura padrão de um conector bancário**
  - **Objetivo**: estabelecer um modelo replicável para qualquer banco novo.
  - **Detalhes** (estrutura interna de cada pasta `<banco>`):
    - `ClienteHttp<Banco>`: comunicação HTTP (`RestClient`) com autenticação específica do banco.
    - `Mapeador<Banco>`: *Anti-Corruption Layer* convertendo DTOs externos para `TransacaoNormalizada` e `FaturaNormalizada` (com `BigDecimal`, `LocalDate`, `YearMonth`).
    - `Provedor<Banco>`: implementação de `ProvedorBancario`.
    - `Configuracao<Banco>`: `@ConfigurationProperties` para URLs, timeouts e credenciais via variáveis de ambiente.

- [ ] **M1.7 — Implementar conector do primeiro banco (ex.: `nubank/` ou `inter/`)**
  - **Detalhes**:
    - Implementar autenticação, busca de extrato/transações e busca de faturas de cartão.
    - Criar testes unitários do `Mapeador` usando payloads JSON simulados (cenários de compra à vista, parcelada, estorno e fatura fechada/aberta).

- [ ] **M1.8 — Implementar conector do segundo banco (ex.: `itau/` ou `btg/`)**
  - **Detalhes**: repetir o padrão isolado sem alterar nada em `nucleo`, validando na prática a extensibilidade da arquitetura.

- [ ] **M1.9 — Importador fallback de arquivos (`integracoes/bancos/importador/`)**
  - **Objetivo**: permitir importar transações e faturas de bancos sem API direta via arquivos OFX e CSV.
  - **Detalhes**:
    - Parser de CSV/OFX convertendo para `TransacaoNormalizada` e `FaturaNormalizada`.
    - Geração determinística de `idExterno` (hash de data + descrição + valor) para manter idempotência em reimportações.

---

## Momento 2 — Desenvolvimento da API Principal (`financas/` e `cartoes/`)

Objetivo: expor a API REST completa para controle financeiro pessoal e gerenciamento centralizado de cartões e faturas, consumindo os dados sincronizados dos bancos e permitindo lançamentos manuais.

### 2.1 Feature de Finanças (`financas/`)
- [ ] **M2.1 — Cadastro e gestão de Contas (`Conta`)**
  - **Detalhes**:
    - Entidade `Conta` (id, nome, tipo `CORRENTE`/`POUPANCA`/`CARTEIRA`/`INVESTIMENTO`, instituição, saldoInicial `BigDecimal`, saldoAtual `BigDecimal`, idConexaoBancaria opcional, ativa).
    - Endpoints REST: criar, listar, detalhar, atualizar e inativar conta.

- [ ] **M2.2 — Gestão de Categorias (`Categoria`)**
  - **Detalhes**:
    - Entidade `Categoria` (id, nome, tipo `RECEITA`/`DESPESA`, cor, icone).
    - Endpoints REST para CRUD de categorias + carga inicial de categorias padrão para desenvolvimento.

- [ ] **M2.3 — Transações Financeiras (`Transacao`)**
  - **Detalhes**:
    - Entidade `Transacao` (id, conta, categoria, descricao, valor `BigDecimal`, data `LocalDate`, tipo `RECEITA`/`DESPESA`/`TRANSFERENCIA`, origem `MANUAL`/`SINCRONIZADA`, `idProvedor`, `idExterno`).
    - Endpoints REST: criar lançamento manual, transferir entre contas (lançamento pareado débito/crédito), editar categoria/descrição, excluir e listar com paginação e filtros (`dataInicio`, `dataFim`, `contaId`, `categoriaId`, `tipo`).
    - Atualização consistente de saldo da conta ao criar/editar/remover transações.

- [ ] **M2.4 — Consolidação de Saldos e Extrato/Resumo Financeiro**
  - **Detalhes**:
    - Endpoint de resumo mensal (`GET /api/financas/resumo?competencia=2026-12`): saldo total consolidado, total de receitas, total de despesas, saldo do período e agrupamento por categoria.

- [ ] **M2.5 — Integração `integracoes` -> `financas`**
  - **Detalhes**: consumidor de `TransacoesSincronizadasEvento` (ou serviço público de importação) que persiste novas transações respeitando idempotência e vincula à conta correspondente.

### 2.2 Feature de Cartões de Crédito & Faturas (`cartoes/`)
- [ ] **M2.6 — Cadastro de Cartões de Crédito (`CartaoCredito`)**
  - **Detalhes**:
    - Entidade `CartaoCredito` (id, nome, bandeira, ultimosQuatroDigitos, limiteTotal `BigDecimal`, diaFechamento, diaVencimento, contaPagamentoPadraoId, `idProvedor`, `idCartaoExterno`).
    - Validações: `diaFechamento` e `diaVencimento` entre 1 e 31, limite positivo.
    - Endpoints REST para CRUD de cartões com cálculo de limite utilizado e limite disponível.

- [ ] **M2.7 — Lançamentos e Parcelamentos no Cartão (`CompraCartao` / `ItemFatura`)**
  - **Detalhes**:
    - Registrar compra à vista ou parcelada (`numeroParcelas >= 1`).
    - Regra de cálculo de competência (`YearMonth`): compras após o `diaFechamento` caem na fatura da competência seguinte.
    - Geração automática de todas as parcelas (`1/N` ... `N/N`) distribuídas nas competências futuras, tratando arredondamento de centavos com `RoundingMode.HALF_UP` (diferença de centavos ajustada na primeira ou última parcela de forma determinística).

- [ ] **M2.8 — Consolidação e Ciclo de Vida de Faturas (`Fatura`)**
  - **Detalhes**:
    - Entidade `Fatura` (id, cartao, competencia `YearMonth`, dataFechamento, dataVencimento, valorTotal `BigDecimal`, status `ABERTA`/`FECHADA`/`PAGA`/`ATRASADA`, pagaEm).
    - Recalcular `valorTotal` automaticamente a partir dos itens da competência.
    - Transição automática de status conforme data de fechamento/vencimento.

- [ ] **M2.9 — Visão Unificada de Todas as Faturas**
  - **Objetivo**: atender ao requisito central de enxergar todas as faturas de todos os cartões em um único lugar.
  - **Detalhes**:
    - Endpoint `GET /api/faturas` com filtros por `competencia` (`YearMonth`), `status` e `cartaoId`.
    - Retornar lista de faturas com dados resumidos do cartão + totalizador geral do período filtrado.
    - Endpoint `GET /api/faturas/{id}` retornando o detalhamento completo com todos os itens/parcelas ordenados por data.

- [ ] **M2.10 — Pagamento de Fatura Integrado a Finanças**
  - **Detalhes**:
    - Endpoint `POST /api/faturas/{id}/pagar` recebendo `contaId`, `dataPagamento` e `valorPago`.
    - Alterar status da fatura para `PAGA` e disparar evento/chamada pública para registrar a despesa correspondente na conta selecionada em `financas`.

- [ ] **M2.11 — Integração `integracoes` -> `cartoes`**
  - **Detalhes**: processar `FaturaNormalizada` sincronizada dos bancos, criando/atualizando a fatura e seus `ItemFatura` sem duplicar lançamentos (`idProvedor` + `idExterno`).

### 2.3 Endpoints de Conexão, Segurança e Documentação da API
- [ ] **M2.12 — Endpoints de Conexões e Sincronização**
  - **Detalhes**:
    - `GET /api/integracoes/bancos`: listar bancos disponíveis.
    - `POST /api/integracoes/conexoes` / `GET /api/integracoes/conexoes`: gerenciar conexões.
    - `POST /api/integracoes/conexoes/{id}/sincronizar`: acionar sincronização manual e retornar resumo da execução.
    - `POST /api/integracoes/importar`: upload de arquivo CSV/OFX.

- [ ] **M2.13 — Documentação OpenAPI / Swagger e Segurança**
  - **Detalhes**:
    - Adicionar `springdoc-openapi` para documentação interativa da API.
    - Configurar Spring Security + JWT (autenticação de usuário e proteção de endpoints) e CORS para o frontend.

- [ ] **M2.14 — Suíte de Testes da API Principal**
  - **Detalhes**:
    - Testes unitários obrigatórios para regras de fechamento de fatura, parcelamento/arredondamento e cálculo de saldo.
    - Testes de integração (`@WebMvcTest` / `@SpringBootTest`) com H2 cobrindo os fluxos principais de `financas`, `cartoes` e pagamento de fatura.

---

## Momento 3 — Tela (Interface Web)

Objetivo: construir a interface visual para acompanhar finanças, centralizar todas as faturas de cartões e gerenciar as conexões bancárias.

### 3.1 Setup e Estrutura do Frontend
- [ ] **M3.1 — Definir stack e inicializar projeto web**
  - **Detalhes**:
    - Escolher framework (ex.: React + TypeScript + Vite ou Next.js) em pasta dedicada (ex.: `frontend/`).
    - Configurar cliente HTTP tipado para consumir a API do `buck-me`, tratamento global de `ProblemDetail` e armazenamento seguro de sessão/JWT.
- [ ] **M3.2 — Layout base, navegação e autenticação**
  - **Detalhes**:
    - Telas de login/cadastro.
    - Shell da aplicação com menu lateral (Dashboard, Faturas, Finanças/Transações, Cartões, Conexões Bancárias) e suporte responsivo (desktop e mobile).

### 3.2 Telas Principais
- [ ] **M3.3 — Dashboard Financeiro**
  - **Detalhes**:
    - Cards de resumo: saldo total nas contas, receitas do mês, despesas do mês e total de faturas abertas/fechadas no mês.
    - Gráfico de despesas por categoria e linha do tempo de próximos vencimentos de faturas.
    - Lista rápida das últimas transações.

- [ ] **M3.4 — Tela Centralizada de Faturas de Cartões**
  - **Objetivo**: visão única de todas as faturas de todos os cartões.
  - **Detalhes**:
    - Seletor de competência (mês/ano) com navegação rápida (< anterior | mês atual | próximo >).
    - Filtros por cartão e status (`ABERTA`, `FECHADA`, `PAGA`, `ATRASADA`).
    - Totalizador consolidado das faturas exibidas.
    - Drawer/modal ou página de detalhe da fatura listando compras, parcelas (`2/10`) e botão **"Pagar Fatura"** (selecionando conta e data).

- [ ] **M3.5 — Tela de Finanças (Contas, Transações e Categorias)**
  - **Detalhes**:
    - Visão de contas com saldo individual e opção de adicionar/editar conta.
    - Extrato completo com filtros por período, conta, categoria e tipo, mais busca por descrição.
    - Modal para lançamento manual de receita, despesa ou transferência entre contas.
    - Tela/modal de gerenciamento de categorias.

- [ ] **M3.6 — Tela de Cartões de Crédito**
  - **Detalhes**:
    - Listagem visual dos cartões com barra de progresso de limite utilizado vs disponível, dia de fechamento e dia de vencimento.
    - Cadastro/edição de cartão e lançamento manual de compra (com simulação das parcelas antes de confirmar).

- [ ] **M3.7 — Tela de Conexões Bancárias e Importação**
  - **Detalhes**:
    - Catálogo de bancos suportados com status da conexão (conectado, erro, não configurado).
    - Fluxo para conectar/atualizar credenciais e vincular conta/cartão local.
    - Botão **"Sincronizar agora"** com feedback de carregamento, data da última sincronização e histórico de execuções.
    - Área de upload (drag-and-drop) para importação manual de arquivos CSV/OFX.
