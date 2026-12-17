# AGENTS.MD — Regras de Desenvolvimento (`buck-me`)

Este documento define as diretrizes arquiteturais, padrões de código e regras de trabalho para desenvolvedores e agentes de IA atuando no projeto **buck-me**.

---

## 1. Visão Geral e Stack

- **Objetivo**: Sistema de gerenciamento financeiro pessoal focado no controle de **Cartões** (limites e faturas), **Gastos** (mensais e sazonais) e **Rendas** (fixas e lucros sazonais), com cadastros realizados diretamente pelas rotas da API (sem conexão automática com bancos no MVP).
- **Arquitetura**: Monólito modular organizado por **feature** (*package-by-feature*).
- **Linguagem / Runtime**: Java 21 (LTS).
- **Framework**: Spring Boot 4.2 (`spring-boot-starter-parent:4.2.0`).
- **Build**: Maven (`pom.xml`).
- **Banco de dados**:
  - Fase inicial (MVP/dev): H2 em memória (`jdbc:h2:mem:buckme`, console em `/h2-console`).
  - Evolução planejada: PostgreSQL + migrations versionadas com Flyway.

---

## 2. Regras Arquiteturais (Monólito por Feature)

### 2.1 Estrutura de Pacotes

Todo código de domínio deve viver dentro de sua respectiva feature em `src/main/java/com/buckme/`:

```text
com.buckme
├── common/                 # Infraestrutura transversal (config/, exception/TratadorGlobalExcecoes)
├── cartoes/                # Cartões de crédito, limites e faturas (controller/, model/, service/, repository/)
├── gastos/                 # Gastos mensais e sazonais (controller/, model/, service/, repository/)
└── rendas/                 # Rendas fixas e lucros sazonais (controller/, model/, service/, repository/)
```

### 2.2 Regras Obrigatórias

1. **Proibido agrupar por camada técnica na raiz**: Nunca crie `controllers/`, `services/`, `repositories/` ou `entities/` na raiz de `com.buckme`. Cada feature organiza internamente suas próprias camadas (`controller/`, `service/`, `model/`, `repository/`).
2. **Fronteiras entre features**:
   - Uma feature **não** deve acessar diretamente o `Repository` ou entidades JPA internas de outra feature.
   - Comunicação entre features deve ocorrer via serviços públicos da feature ou eventos de domínio do Spring (`ApplicationEventPublisher`).
3. **Mantenha `common/` enxuto**: Apenas configurações e tratamento global de erros (`config/`, `exception/`). Regras de negócio nunca vão para `common/`.

---

## 3. Padrões de Código (Java 21 & Spring Boot 4.2)

- **Idioma no Código (Obrigatório)**:
  - Todo o código de negócio e infraestrutura do projeto deve ser escrito em **língua portuguesa** (sem acentos ou cedilha em identificadores Java), incluindo nomes de classes, interfaces, `record`s, `enum`s, métodos/funções, atributos, variáveis, comentários e mensagens de erro de domínio.
  - Exemplos: `Cartao`, `Fatura`, `TipoGasto.MENSAL`, `TipoGasto.SAZONAL`, `TipoRenda.FIXA`, `TipoRenda.LUCRO_SAZONAL`, `calcularLimiteDisponivel()`.
  - Exceções aceitas apenas para nomes já definidos na estrutura base (`common`, `BuckMeApplication`), anotações/classes do Spring e Jakarta (`ProblemDetail`) e chaves padrão do `application.yml`.
- **DTOs e Objetos de Valor**: Prefira `record` para DTOs de requisição/resposta e objetos imutáveis.
- **Valores Monetários**: Use **sempre** `java.math.BigDecimal` (nunca `double` ou `float`) para valores financeiros, limites, faturas, gastos e rendas. Defina escala e `RoundingMode.HALF_UP` explicitamente em cálculos/divisões.
- **Datas e Competências**:
  - Use `LocalDate` para datas de lançamento, fechamento e vencimento.
  - Use `YearMonth` para competência de fatura/mês de referência (ex.: `2026-12`).
  - Use `Instant` (UTC) para timestamps de auditoria.
- **Validação**: Use Jakarta Bean Validation (`@Valid`, `@NotNull`, `@NotBlank`, `@Positive`, etc.) nos DTOs de entrada dos controllers.
- **Tratamento de Erros**: Padronize respostas de erro HTTP com `ProblemDetail` (RFC 7807) centralizado em `TratadorGlobalExcecoes`.
- **Injeção de Dependência**: Use injeção via construtor (`private final`), evitando `@Autowired` em campos.
- **JPA**:
  - Mantenha `spring.jpa.open-in-view: false`.
  - Evite `@Data` do Lombok em entidades JPA (se adotado no futuro); prefira `equals`/`hashCode` baseados em identificador ou chave de negócio.

---

## 4. Segurança e Privacidade de Dados Financeiros

- **Nunca logar dados sensíveis**: Números completos de cartão, CVV, senhas ou tokens não devem aparecer em logs.
- **Segredos via ambiente**: Credenciais ou chaves de segurança devem ser injetadas via variáveis de ambiente, nunca commitadas no repositório.

---

## 5. Testes e Qualidade

- **Testes Unitários**: Obrigatórios para cálculos financeiros (limite disponível do cartão, fechamento/status de fatura, totalizadores de gastos e rendas e saldo consolidado).
- **Testes de Integração**: Utilize `@SpringBootTest` / `@WebMvcTest` / `@DataJpaTest` mantendo a mesma estrutura de pacotes por feature em `src/test/java/com/buckme/`.
- **Mantenha a documentação viva**: Ao concluir uma tarefa, atualize o status correspondente em `docs/TASKS.MD`.
