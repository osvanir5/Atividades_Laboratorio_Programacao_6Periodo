package view;

import model.Livro;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.WindowConstants;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * View: tela de gerenciamento do acervo (formulário + pesquisa + tabela).
 * Não acessa banco nem contém regras: tudo é delegado ao LivroController.
 */
public class LivroView extends JFrame {

    private static final String[] COLUNAS =
            {"ID", "Título", "Autor", "Editora", "Ano", "ISBN", "Qtd."};

    // Formulário
    private final JTextField txtId = new JTextField(6);
    private final JTextField txtTitulo = new JTextField(28);
    private final JTextField txtAutor = new JTextField(28);
    private final JTextField txtEditora = new JTextField(28);
    private final JTextField txtAno = new JTextField(6);
    private final JTextField txtIsbn = new JTextField(16);
    private final JTextField txtQuantidade = new JTextField(6);

    // Ações do formulário
    private final JButton btnNovo = Estilo.criarBotao("Novo");
    private final JButton btnSalvar = Estilo.criarBotao("Salvar");
    private final JButton btnExcluir = Estilo.criarBotao("Excluir", Estilo.COR_PERIGO);

    // Pesquisa
    private final JTextField txtBuscaId = new JTextField(5);
    private final JButton btnBuscarId = Estilo.criarBotao("Buscar por ID");
    private final JTextField txtTermo = new JTextField(18);
    private final JButton btnPesquisar = Estilo.criarBotao("Pesquisar título/autor");
    private final JButton btnListarTodos = Estilo.criarBotao("Listar todos");

    // Tabela
    private final DefaultTableModel modeloTabela = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final JLabel lblStatus = new JLabel(" ");

    public LivroView() {
        super("Biblioteca Conhecimento para Todos - Gerenciamento de Livros");
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        montarLayout();
        setSize(1000, 680);
        setLocationRelativeTo(null);
    }

    private void montarLayout() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(Estilo.criarCabecalho("Gerenciamento de Livros",
                "Cadastre, consulte, pesquise, atualize e exclua livros do acervo"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(Estilo.COR_FUNDO);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.setOpaque(false);
        topo.add(criarFormulario(), BorderLayout.NORTH);
        topo.add(criarPainelPesquisa(), BorderLayout.SOUTH);

        centro.add(topo, BorderLayout.NORTH);
        centro.add(criarTabela(), BorderLayout.CENTER);
        centro.add(lblStatus, BorderLayout.SOUTH);

        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
    }

    private JPanel criarFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados do livro"));

        txtId.setEditable(false);
        txtId.setToolTipText("Gerado automaticamente pelo banco");

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;

        adicionarCampo(form, c, 0, 0, "ID:", txtId);
        adicionarCampo(form, c, 2, 0, "Ano de publicação:", txtAno);
        adicionarCampo(form, c, 0, 1, "Título:", txtTitulo);
        adicionarCampo(form, c, 2, 1, "ISBN:", txtIsbn);
        adicionarCampo(form, c, 0, 2, "Autor:", txtAutor);
        adicionarCampo(form, c, 2, 2, "Quantidade disponível:", txtQuantidade);
        adicionarCampo(form, c, 0, 3, "Editora:", txtEditora);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        c.gridx = 2; c.gridy = 3; c.gridwidth = 2;
        form.add(botoes, c);
        return form;
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints c, int x, int y,
                                String rotulo, JTextField campo) {
        c.gridwidth = 1;
        c.gridx = x; c.gridy = y;
        painel.add(Estilo.criarRotulo(rotulo), c);
        c.gridx = x + 1;
        painel.add(campo, c);
    }

    private JPanel criarPainelPesquisa() {
        JPanel pesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        pesquisa.setBorder(BorderFactory.createTitledBorder("Consulta"));
        pesquisa.add(Estilo.criarRotulo("ID:"));
        pesquisa.add(txtBuscaId);
        pesquisa.add(btnBuscarId);
        pesquisa.add(Estilo.criarRotulo("   Título ou autor:"));
        pesquisa.add(txtTermo);
        pesquisa.add(btnPesquisar);
        pesquisa.add(btnListarTodos);
        return pesquisa;
    }

    private JScrollPane criarTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(24);
        tabela.setFont(Estilo.FONTE_PADRAO);
        tabela.getTableHeader().setFont(Estilo.FONTE_NEGRITO);
        tabela.getTableHeader().setReorderingAllowed(false);
        int[] larguras = {45, 260, 180, 150, 60, 140, 50};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        return new JScrollPane(tabela);
    }

    // ------------------------------------------------ tabela

    public void exibirLivros(List<Livro> livros) {
        modeloTabela.setRowCount(0);
        for (Livro l : livros) {
            modeloTabela.addRow(new Object[]{l.getId(), l.getTitulo(), l.getAutor(),
                    l.getEditora(), l.getAnoPublicacao(), l.getIsbn(), l.getQuantidade()});
        }
    }

    /** @return ID do livro selecionado na tabela, ou -1 se nenhum */
    public int getIdSelecionadoNaTabela() {
        int linha = tabela.getSelectedRow();
        return linha < 0 ? -1 : (int) modeloTabela.getValueAt(linha, 0);
    }

    public void selecionarLinhaPorId(int id) {
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            if ((int) modeloTabela.getValueAt(i, 0) == id) {
                tabela.setRowSelectionInterval(i, i);
                tabela.scrollRectToVisible(tabela.getCellRect(i, 0, true));
                return;
            }
        }
    }

    // ------------------------------------------------ formulário

    public void preencherFormulario(Livro livro) {
        txtId.setText(String.valueOf(livro.getId()));
        txtTitulo.setText(livro.getTitulo());
        txtAutor.setText(livro.getAutor());
        txtEditora.setText(livro.getEditora());
        txtAno.setText(String.valueOf(livro.getAnoPublicacao()));
        txtIsbn.setText(livro.getIsbn());
        txtQuantidade.setText(String.valueOf(livro.getQuantidade()));
    }

    public void limparFormulario() {
        for (JTextField campo : new JTextField[]{txtId, txtTitulo, txtAutor, txtEditora,
                txtAno, txtIsbn, txtQuantidade}) {
            campo.setText("");
        }
        tabela.clearSelection();
        txtTitulo.requestFocusInWindow();
    }

    public String getId() { return txtId.getText().trim(); }
    public String getTitulo() { return txtTitulo.getText().trim(); }
    public String getAutor() { return txtAutor.getText().trim(); }
    public String getEditora() { return txtEditora.getText().trim(); }
    public String getAno() { return txtAno.getText().trim(); }
    public String getIsbn() { return txtIsbn.getText().trim(); }
    public String getQuantidade() { return txtQuantidade.getText().trim(); }
    public String getBuscaId() { return txtBuscaId.getText().trim(); }
    public String getTermoPesquisa() { return txtTermo.getText().trim(); }

    public void setBuscaId(String id) { txtBuscaId.setText(id); }
    public void setTermoPesquisa(String termo) { txtTermo.setText(termo); }

    // ------------------------------------------------ registro de ações

    public void adicionarAcaoNovo(ActionListener a) { btnNovo.addActionListener(a); }
    public void adicionarAcaoSalvar(ActionListener a) { btnSalvar.addActionListener(a); }
    public void adicionarAcaoExcluir(ActionListener a) { btnExcluir.addActionListener(a); }
    public void adicionarAcaoBuscarId(ActionListener a) {
        btnBuscarId.addActionListener(a);
        txtBuscaId.addActionListener(a);
    }
    public void adicionarAcaoPesquisar(ActionListener a) {
        btnPesquisar.addActionListener(a);
        txtTermo.addActionListener(a);
    }
    public void adicionarAcaoListarTodos(ActionListener a) { btnListarTodos.addActionListener(a); }
    public void adicionarAcaoSelecaoTabela(ListSelectionListener l) {
        tabela.getSelectionModel().addListSelectionListener(l);
    }

    // ------------------------------------------------ mensagens

    public void setStatus(String texto) {
        lblStatus.setText(texto);
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Informação", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public boolean confirmar(String mensagem) {
        return JOptionPane.showConfirmDialog(this, mensagem, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
