package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Cores, fontes e componentes padronizados das telas (evita repetir
 * a mesma configuração visual em cada View).
 */
public final class Estilo {

    public static final Color COR_PRIMARIA = new Color(31, 78, 121);
    public static final Color COR_PRIMARIA_ESCURA = new Color(20, 55, 90);
    public static final Color COR_FUNDO = new Color(245, 247, 250);
    public static final Color COR_PERIGO = new Color(176, 42, 55);
    public static final Color COR_TEXTO_CLARO = Color.WHITE;

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_PADRAO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_NEGRITO = new Font("SansSerif", Font.BOLD, 13);

    private Estilo() {
    }

    /** Traduz para português os botões padrão dos diálogos JOptionPane. */
    public static void traduzirDialogos() {
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    /** Faixa azul de cabeçalho com título e subtítulo. */
    public static JPanel criarCabecalho(String titulo, String subtitulo) {
        JPanel painel = new JPanel(new BorderLayout(0, 2));
        painel.setBackground(COR_PRIMARIA);
        painel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(FONTE_TITULO);
        lblTitulo.setForeground(COR_TEXTO_CLARO);

        JLabel lblSubtitulo = new JLabel(subtitulo);
        lblSubtitulo.setFont(FONTE_SUBTITULO);
        lblSubtitulo.setForeground(new Color(210, 225, 240));

        painel.add(lblTitulo, BorderLayout.NORTH);
        painel.add(lblSubtitulo, BorderLayout.SOUTH);
        return painel;
    }

    public static JButton criarBotao(String texto) {
        return criarBotao(texto, COR_PRIMARIA);
    }

    public static JButton criarBotao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setFont(FONTE_NEGRITO);
        botao.setBackground(cor);
        botao.setForeground(COR_TEXTO_CLARO);
        botao.setFocusPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return botao;
    }

    public static JLabel criarRotulo(String texto) {
        JLabel rotulo = new JLabel(texto);
        rotulo.setFont(FONTE_NEGRITO);
        return rotulo;
    }
}
