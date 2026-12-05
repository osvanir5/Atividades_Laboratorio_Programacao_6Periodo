# Comparação entre JDBC e JPA/Hibernate
## BibliotecaDesktop – Entrega 2

### 1. Qual a principal diferença entre JDBC e JPA?

**JDBC (Java Database Connectivity)** é uma API de baixo nível que permite executar SQL diretamente. O desenvolvedor escreve as instruções SQL (INSERT, SELECT, UPDATE, DELETE), gerencia conexões, PreparedStatements, ResultSets e faz o mapeamento manual linha a linha para objetos Java.

**JPA (Java Persistence API)** é uma especificação de alto nível de mapeamento objeto-relacional (ORM). Em vez de escrever SQL, o desenvolvedor trabalha com objetos (entidades) e o provedor (Hibernate, EclipseLink etc.) gera o SQL automaticamente a partir das anotações e das operações no EntityManager.

Resumo:
| Aspecto              | JDBC                          | JPA/Hibernate                      |
|----------------------|-------------------------------|------------------------------------|
| Nível                | Baixo (SQL explícito)         | Alto (objetos + anotações)         |
| Mapeamento           | Manual (ResultSet → objeto)   | Automático via anotações           |
| Transações           | Controle manual (Connection)  | EntityTransaction / container     |
| Consultas            | SQL puro                      | JPQL, Criteria API ou SQL nativo   |
| Ciclo de vida        | Você controla tudo            | Gerenciado pelo EntityManager      |

### 2. Qual a função do Hibernate na implementação do JPA?

O **JPA** é apenas a especificação (interfaces e anotações). Alguém precisa implementar essa especificação.

O **Hibernate** é a implementação mais usada de JPA. Ele:
- Lê o `persistence.xml` e as anotações das entidades
- Gera o SQL correspondente ao dialeto do banco (MySQL, PostgreSQL etc.)
- Gerencia o cache de primeiro nível, o ciclo de vida das entidades e as transações
- Fornece o `EntityManagerFactory` e o `EntityManager`

No projeto usamos `org.hibernate.jpa.HibernatePersistenceProvider` como provider no `persistence.xml`.

### 3. Quais são as vantagens de utilizar JPA/Hibernate?

1. **Produtividade**: menos código repetitivo (não há mais dezenas de `setString`/`getInt`).
2. **Portabilidade**: troca de banco de dados com mudança principalmente no dialeto e na URL.
3. **Manutenção**: alterações no modelo se refletem no mapeamento; menos risco de SQL desatualizado.
4. **Relacionamentos**: associações (`@ManyToOne`, `@OneToMany` etc.) são declarativas.
5. **JPQL**: consultas orientadas a objetos, independentes do SQL específico do banco.
6. **Transações e cache**: gerenciamento mais padronizado e cache de primeiro nível automático.
7. **Validação de schema**: `hibernate.hbm2ddl.auto` ajuda no desenvolvimento.

### 4. Quais responsabilidades deixam de ser realizadas manualmente quando utilizamos um ORM?

Com JPA/Hibernate o desenvolvedor **não precisa mais**:

- Escrever SQL de INSERT/UPDATE/DELETE para cada entidade
- Mapear manualmente cada coluna do `ResultSet` para atributos do objeto
- Gerenciar `PreparedStatement` e fechar recursos para cada operação de entidade
- Converter tipos Java ↔ SQL na maioria dos casos
- Escrever joins complexos para carregar relacionamentos simples (o ORM faz o fetch)
- Manter strings SQL espalhadas pelo código quando o modelo muda

Ainda é responsabilidade do desenvolvedor:
- Definir corretamente o mapeamento (anotações)
- Controlar o ciclo de vida do `EntityManager` (abrir/fechar)
- Definir fronteiras de transação
- Escrever consultas JPQL quando necessário
- Cuidar de performance (lazy loading, N+1, etc.)

### 5. Em quais situações JDBC pode ser mais adequado que JPA?

- **Consultas muito complexas ou relatórios** com SQL avançado (window functions, CTEs, hints específicos do banco) em que o JPQL fica limitado.
- **Alta performance em operações em massa** (bulk insert/update) em que o overhead do ORM é perceptível.
- **Projetos muito simples** com poucas tabelas e pouca lógica de domínio, em que o custo de configurar o ORM não se justifica.
- **Controle total sobre o SQL** gerado (auditoria, otimizações manuais, stored procedures específicas).
- **Ambientes legados** onde já existe muito SQL escrito e testado.

### 6. O padrão DAO continua sendo útil quando utilizamos JPA? Justifique.

**Sim, o padrão DAO continua útil.**

Justificativa:

1. **Abstração**: a camada de apresentação e de negócio não precisa conhecer `EntityManager`, JPQL ou detalhes de transação. Ela depende de uma interface (`ILivroDAO`).
2. **Troca de implementação**: no projeto mantemos `LivroDAOJdbc` e `LivroDAOJPA` implementando a mesma interface. Isso permite comparar as duas abordagens e, no futuro, trocar a tecnologia sem reescrever controllers.
3. **Testabilidade**: é mais fácil mockar uma interface DAO do que mockar o EntityManager em todos os pontos.
4. **Organização**: concentra as consultas JPQL e o tratamento de exceções de persistência em um único lugar.
5. **Ciclo de vida do EntityManager**: o DAO encapsula a criação, o uso em transação e o fechamento do EntityManager, evitando vazamentos de recursos.

O que muda é o **conteúdo** do DAO: em vez de SQL + ResultSet, usamos `persist`, `merge`, `remove`, `find` e consultas JPQL. O **papel** do DAO (isolar a persistência) permanece o mesmo.

---

### Alterações realizadas na arquitetura do projeto (Entrega 2)

1. **Dependências**: adicionado Hibernate Core e API JPA no `pom.xml`.
2. **`persistence.xml`**: unidade de persistência `BibliotecaPU` configurada para MySQL.
3. **Entidades**: `Livro`, `Usuario` e `Emprestimo` anotadas com `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@Column` e relacionamentos (`@ManyToOne`).
4. **Interface `ILivroDAO`**: contrato comum para as duas implementações.
5. **`LivroDAOJdbc`**: implementação original JDBC (renomeada).
6. **`LivroDAOJPA`**: nova implementação usando EntityManager, transações e JPQL.
7. **`JPAUtil`**: Singleton do `EntityManagerFactory`.
8. **Controllers**: passam a depender de `ILivroDAO` (não conhecem JDBC nem JPA).
9. **Módulo de empréstimos** (desafio extra): entidade `Emprestimo` + `EmprestimoDAO` com registro e devolução, atualizando a quantidade do livro.
10. **Script SQL**: tabela `emprestimo` adicionada.

A interface gráfica (views) e a validação de negócio (controllers) **não foram alteradas** em relação à lógica de tela; apenas o tipo do DAO injetado mudou.
