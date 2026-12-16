# AGENTS.MD — Regras de Desenvolvimento (`buck-me`)

Este documento define as diretrizes arquiteturais, padrões de código e regras de trabalho para desenvolvedores e agentes de IA atuando no projeto **buck-me**.

---

## 1. Visão Geral e Stack

- **Objetivo**: Sistema de gerenciamento financeiro pessoal com controle de contas, transações e visão centralizada de todas as faturas de cartões de crédito.
- **Arquitetura**: Monólito modular organizado por **feature** (*package-by-feature*).
- **Linguagem / Runtime**: Java 21 (LTS).
- **Framework**: Spring Boot 4.2 (`spring-boot-starter-parent:4.2.0`).
- **Build**: Maven (`pom.xml`).
- **Banco de dados**:
  - Fase inicial (dev/prototipação): H2 em memória (`jdbc:h2:mem:buckme`, console em `/h2-console`).
  - Evolução planejada: PostgreSQL + migrations versionadas com Flyway.

---

## 2. Regras Arquiteturais (Monólito por Feature)

### 2.1 Estrutura de Pacotes

Todo código de domínio deve viver dentro de sua respectiva feature em `src/main/java/com/buckme/`:

```text
com.buckme
├── compartilhado/          # Infraestrutura transversal (TratadorGlobalExcecoes, configs comuns)
├── financas/               # Controle financeiro (contas, categorias, transações, saldos)
├── cartoes/                # Cartões de crédito, faturas, fechamento, vencimento, parcelamentos
└── integracoes/
    └── bancos/
        ├── nucleo/         # Contratos comuns (ProvedorBancario, DTOs normalizados, orquestração)
        └── <banco>/        # Uma pasta isolada por instituição (ex: nubank/, inter/, itau/)
```

### 2.2 Regras Obrigatórias

1. **Proibido agrupar por camada técnica na raiz**: Nunca crie `controllers/`, `services/`, `repositories/` ou `entities/` na raiz de `com.buckme`. Cada feature contém seus próprios controllers, serviços, entidades e repositórios.
2. **Fronteiras entre features**:
   - Uma feature **não** deve acessar diretamente o `Repository` ou entidades JPA internas de outra feature.
   - Comunicação entre features deve ocorrer via serviços públicos da feature ou eventos de domínio do Spring (`ApplicationEventPublisher`).
3. **Mantenha `compartilhado/` enxuto**: Apenas utilitários e configurações verdadeiramente transversais (ex.: tratamento global de erros). Regras de negócio nunca vão para `compartilhado/`.

### 2.3 Integrações Bancárias (`integracoes/bancos/`)

- Toda integração com um banco deve ficar isolada em sua própria pasta: `com.buckme.integracoes.bancos.<nome_do_banco>`.
- Cada conector bancário deve:
  - Implementar os contratos definidos em `com.buckme.integracoes.bancos.nucleo` (como `ProvedorBancario`).
  - Converter payloads externos/proprietários para os modelos normalizados de `nucleo` (`TransacaoNormalizada`, `FaturaNormalizada`) usando um mapeador próprio (padrão *Anti-Corruption Layer*).
  - **Nunca** vazar classes, DTOs ou exceções específicas de um banco para `financas/` ou `cartoes/`.
- Novos bancos devem ser adicionados apenas criando uma nova pasta em `integracoes/bancos/<banco>/`, sem alterar regras do domínio principal.

---

## 3. Padrões de Código (Java 21 & Spring Boot 4.2)

- **Idioma no Código (Obrigatório)**:
  - Todo o código de negócio e infraestrutura do projeto deve ser escrito em **língua portuguesa** (sem acentos ou cedilha em identificadores Java), incluindo nomes de pacotes, classes, interfaces, `record`s, `enum`s, métodos/funções, atributos, variáveis, comentários e mensagens de erro de domínio.
  - Exemplos: `ProvedorBancario`, `TransacaoNormalizada`, `buscarFaturas()`, `dataVencimento`, `TipoTransacao.DESPESA`.
  - Exceções aceitas apenas para nomes próprios/padrões do ecossistema (ex.: `BuckMeApplication`, anotações/classes do Spring e Jakarta como `ProblemDetail`, além de chaves padrão do `application.yml`).
- **DTOs e Objetos de Valor**: Prefira `record` para DTOs de requisição/resposta e objetos imutáveis.
- **Valores Monetários**: Use **sempre** `java.math.BigDecimal` (nunca `double` ou `float`) para valores financeiros, limites e faturas. Defina escala e `RoundingMode.HALF_UP` explicitamente em cálculos/divisões.
- **Datas e Competências**:
  - Use `LocalDate` para datas de transação, fechamento e vencimento.
  - Use `YearMonth` para competência de fatura (ex.: `2026-12`).
  - Use `Instant` (UTC) para timestamps de auditoria.
- **Validação**: Use Jakarta Bean Validation (`@Valid`, `@NotNull`, `@NotBlank`, `@Positive`, etc.) nos DTOs de entrada dos controllers.
- **Tratamento de Erros**: Padronize respostas de erro HTTP com `ProblemDetail` (RFC 7807) centralizado em `TratadorGlobalExcecoes`.
- **Injeção de Dependência**: Use injeção via construtor (`private final`), evitando `@Autowired` em campos.
- **JPA**:
  - Mantenha `spring.jpa.open-in-view: false`.
  - Evite `@Data` do Lombok em entidades JPA (se adotado no futuro); prefira `equals`/`hashCode` baseados em identificador ou chave de negócio.

---

## 4. Segurança e Privacidade de Dados Financeiros

- **Nunca logar dados sensíveis**: Tokens OAuth, chaves de API, senhas, números completos de cartão, CVV ou payloads bancários brutos com dados pessoais não devem aparecer em logs.
- **Segredos via ambiente**: Credenciais de bancos e chaves de criptografia devem ser injetadas via variáveis de ambiente, nunca commitadas no repositório.
- **Idempotência**: Sincronizações bancárias devem usar `idExterno` + `idProvedor` para evitar duplicidade de transações e itens de fatura.

---

## 5. Testes e Qualidade

- **Testes Unitários**: Obrigatórios para cálculos financeiros, regras de fechamento/parcelamento de faturas e mapeadores de cada integração bancária.
- **Testes de Integração**: Utilize `@SpringBootTest` / `@WebMvcTest` / `@DataJpaTest` mantendo a mesma estrutura de pacotes por feature em `src/test/java/com/buckme/`.
- **Mantenha a documentação viva**: Ao concluir uma tarefa, atualize o status correspondente em `docs/TASKS.MD`.
