# BibliotecaDesktop – Entrega 2 (JPA/Hibernate)

Sistema de gerenciamento da Biblioteca Comunitária **"Conhecimento para Todos"**
em Java Swing + MySQL, com os padrões **MVC, DAO, Factory e Singleton**, agora
utilizando **JPA/Hibernate** para persistência.

A implementação JDBC da Entrega 1 foi preservada (`LivroDAOJdbc`) para comparação.

## Requisitos
- JDK 25 (LTS)
- MySQL 8 (ou MariaDB 10.5+)
- Maven (ou NetBeans / IntelliJ / Eclipse com suporte a Maven)

## Como executar
1. No MySQL Workbench (ou terminal), execute o script `database/biblioteca_db.sql`
   (ele recria o banco e inclui a tabela `emprestimo`).
2. Abra a pasta do projeto no IDE (reconhece o `pom.xml`).
3. Se o usuário/senha do seu MySQL não forem `root`/`root`, ajuste:
   - `src/main/java/factory/ConnectionFactory.java` (ainda usado pelo login)
   - `src/main/resources/META-INF/persistence.xml` (JPA)
4. Execute a classe `Main` (Run Project / F6) ou:
   ```bash
   mvn compile exec:java
   ```

## Usuários de teste
| E-mail | Senha |
|---|---|
| admin@biblioteca.com | admin123 |
| maria.voluntaria@biblioteca.com | maria123 |
| joao.silva@biblioteca.com | joao123 |

## Escolha da implementação de persistência

No `Main.java`:

```java
// Padrão da Entrega 2: JPA/Hibernate
ILivroDAO livroDAO = new LivroDAOJPA();

// Para comparar com JDBC (Entrega 1), use:
// ILivroDAO livroDAO = new dao.LivroDAOJdbc();
```

A interface gráfica e os controllers **não mudam**; apenas a implementação injetada.

## Estrutura principal (Entrega 2)

```
src/main/java
├── model
│   ├── Livro.java          (@Entity)
│   ├── Usuario.java        (@Entity)
│   └── Emprestimo.java     (@Entity + relacionamentos)
├── dao
│   ├── ILivroDAO.java      (contrato)
│   ├── LivroDAOJdbc.java   (implementação JDBC – Entrega 1)
│   ├── LivroDAOJPA.java    (implementação JPA – Entrega 2)
│   ├── EmprestimoDAO.java  (JPA – desafio extra)
│   └── UsuarioDAO.java     (ainda JDBC para autenticação)
├── jpa
│   └── JPAUtil.java        (EntityManagerFactory singleton)
├── controller / view / factory / database / util
└── Main.java
src/main/resources/META-INF
└── persistence.xml
docs/
├── Comparacao_JDBC_JPA.md
└── capturas/ (da Entrega 1)
database/biblioteca_db.sql
```

## Documentação de comparação
Veja `docs/Comparacao_JDBC_JPA.md` para as respostas às questões da entrega
e a explicação das alterações de arquitetura.

## Desafio extra – Empréstimos
- Entidade `Emprestimo` com `@ManyToOne` para `Livro` e `Usuario`
- `EmprestimoDAO` com:
  - `registrar(Emprestimo)` – decrementa quantidade do livro
  - `registrarDevolucao(id)` – incrementa quantidade
  - listagem de todos e de ativos
- Tabela criada no script SQL e também pelo `hibernate.hbm2ddl.auto=update`
