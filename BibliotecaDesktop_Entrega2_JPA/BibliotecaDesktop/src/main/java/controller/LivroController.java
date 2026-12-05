package controller;

import dao.DAOException;
import dao.ILivroDAO;
import model.Livro;
import view.LivroView;

import java.time.Year;
import java.util.List;
import java.util.Optional;

/**
 * Controller do gerenciamento de livros: recebe as ações da LivroView,
 * valida os dados, aciona o ILivroDAO (JDBC ou JPA) e atualiza a tela.
 * A View e o Controller não conhecem a tecnologia de persistência.
 */
public class LivroController {

    private static final int ANO_MINIMO = 1450; // invenção da prensa de Gutenberg
    private static final String FORMATO_ISBN = "[0-9Xx-]{10,17}";

    private final LivroView view;
    private final ILivroDAO livroDAO;

    public LivroController(LivroView view, ILivroDAO livroDAO) {
        this.view = view;
        this.livroDAO = livroDAO;
        registrarAcoes();
    }

    public void iniciar() {
        listarTodos();
        view.setVisible(true);
    }

    private void registrarAcoes() {
        view.adicionarAcaoNovo(e -> view.limparFormulario());
        view.adicionarAcaoSalvar(e -> salvar());
        view.adicionarAcaoExcluir(e -> excluir());
        view.adicionarAcaoBuscarId(e -> buscarPorId());
        view.adicionarAcaoPesquisar(e -> pesquisar());
        view.adicionarAcaoListarTodos(e -> listarTodos());
        view.adicionarAcaoSelecaoTabela(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarSelecionado();
            }
        });
    }

    // ------------------------------------------------------------- ações

    private void listarTodos() {
        executar(() -> {
            List<Livro> livros = livroDAO.listarTodos();
            view.exibirLivros(livros);
            view.setStatus(livros.size() + " livro(s) cadastrado(s).");
        });
    }

    private void salvar() {
        executar(() -> {
            try {
                Livro livro = lerFormulario();
                validarIsbnUnico(livro);
                boolean novo = livro.getId() == 0;
                if (novo) {
                    livroDAO.inserir(livro);
                } else {
                    livroDAO.atualizar(livro);
                }
                listarTodos();
                view.selecionarLinhaPorId(livro.getId());
                view.mostrarMensagem(novo
                        ? "Livro cadastrado com sucesso! ID gerado: " + livro.getId()
                        : "Livro atualizado com sucesso!");
            } catch (ValidacaoException e) {
                view.mostrarErro(e.getMessage());
            }
        });
    }

    private void excluir() {
        int id = idEmEdicao();
        if (id <= 0) {
            view.mostrarErro("Selecione um livro na tabela para excluir.");
            return;
        }
        if (!view.confirmar("Deseja realmente excluir o livro \"" + view.getTitulo() + "\"?")) {
            return;
        }
        executar(() -> {
            if (livroDAO.excluir(id)) {
                view.limparFormulario();
                listarTodos();
                view.mostrarMensagem("Livro excluído com sucesso.");
            } else {
                view.mostrarErro("Livro não encontrado.");
            }
        });
    }

    private void buscarPorId() {
        executar(() -> {
            try {
                int id = converterInteiro(view.getBuscaId(), "ID da consulta");
                Optional<Livro> livro = livroDAO.buscarPorId(id);
                if (livro.isPresent()) {
                    view.exibirLivros(List.of(livro.get()));
                    view.preencherFormulario(livro.get());
                    view.setStatus("Livro de ID " + id + " encontrado.");
                } else {
                    view.exibirLivros(List.of());
                    view.setStatus("Nenhum livro com ID " + id + ".");
                    view.mostrarErro("Nenhum livro encontrado com o ID " + id + ".");
                }
            } catch (ValidacaoException e) {
                view.mostrarErro(e.getMessage());
            }
        });
    }

    private void pesquisar() {
        String termo = view.getTermoPesquisa();
        if (termo.isEmpty()) {
            listarTodos();
            return;
        }
        executar(() -> {
            List<Livro> livros = livroDAO.pesquisarPorTituloOuAutor(termo);
            view.exibirLivros(livros);
            view.setStatus(livros.size() + " livro(s) encontrado(s) para \"" + termo + "\".");
        });
    }

    private void carregarSelecionado() {
        int id = view.getIdSelecionadoNaTabela();
        if (id > 0) {
            executar(() -> livroDAO.buscarPorId(id).ifPresent(view::preencherFormulario));
        }
    }

    // ------------------------------------------------------------- validação

    /** Converte os campos da tela em um objeto Livro, validando cada valor. */
    private Livro lerFormulario() throws ValidacaoException {
        Livro livro = new Livro();
        livro.setId(idEmEdicao());
        livro.setTitulo(obrigatorio(view.getTitulo(), "Título", 150));
        livro.setAutor(obrigatorio(view.getAutor(), "Autor", 100));
        livro.setEditora(obrigatorio(view.getEditora(), "Editora", 100));
        livro.setAnoPublicacao(validarAno(view.getAno()));
        livro.setIsbn(validarIsbn(view.getIsbn()));
        livro.setQuantidade(validarQuantidade(view.getQuantidade()));
        return livro;
    }

    private String obrigatorio(String valor, String campo, int tamanhoMaximo) throws ValidacaoException {
        if (valor.isEmpty()) {
            throw new ValidacaoException("O campo " + campo + " é obrigatório.");
        }
        if (valor.length() > tamanhoMaximo) {
            throw new ValidacaoException("O campo " + campo + " aceita no máximo " + tamanhoMaximo + " caracteres.");
        }
        return valor;
    }

    private int validarAno(String texto) throws ValidacaoException {
        int ano = converterInteiro(texto, "Ano de publicação");
        int anoAtual = Year.now().getValue();
        if (ano < ANO_MINIMO || ano > anoAtual) {
            throw new ValidacaoException("Ano de publicação deve estar entre " + ANO_MINIMO + " e " + anoAtual + ".");
        }
        return ano;
    }

    private String validarIsbn(String isbn) throws ValidacaoException {
        obrigatorio(isbn, "ISBN", 20);
        if (!isbn.matches(FORMATO_ISBN)) {
            throw new ValidacaoException("ISBN inválido. Use 10 a 13 dígitos (hífens e 'X' permitidos).");
        }
        return isbn.toUpperCase();
    }

    private void validarIsbnUnico(Livro livro) throws ValidacaoException {
        if (livroDAO.isbnEmUso(livro.getIsbn(), livro.getId())) {
            throw new ValidacaoException("Já existe outro livro cadastrado com o ISBN " + livro.getIsbn() + ".");
        }
    }

    private int validarQuantidade(String texto) throws ValidacaoException {
        int quantidade = converterInteiro(texto, "Quantidade disponível");
        if (quantidade < 0) {
            throw new ValidacaoException("A quantidade disponível não pode ser negativa.");
        }
        return quantidade;
    }

    private int converterInteiro(String texto, String campo) throws ValidacaoException {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacaoException("O campo " + campo + " deve ser um número inteiro.");
        }
    }

    private int idEmEdicao() {
        String id = view.getId();
        return id.isEmpty() ? 0 : Integer.parseInt(id);
    }

    /** Executa uma operação tratando, em um só lugar, falhas de banco de dados. */
    private void executar(Runnable operacao) {
        try {
            operacao.run();
        } catch (DAOException e) {
            view.mostrarErro(e.getMessage() + "\nDetalhe: " + e.getCause().getMessage());
        }
    }
}
