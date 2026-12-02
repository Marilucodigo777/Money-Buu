package Telas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import excecoes.ValorInvalidoException;

/**
 * Cores, fontes e "peças" visuais usadas por todas as telas do Money Buu.
 * Ficam num lugar só para todas as telas terem exatamente a mesma cara.
 * As cores são as mesmas dos esboços do relatório (e das telas TelaNovaConta e TelaExcluirConta).
 */
public final class Tema {
    public static final Color AZUL_MARINHO = new Color(0x14304F);   // fundo das telas
    public static final Color AZUL_LINHA = new Color(0x2B4D75);     // linhas divisórias
    public static final Color AZUL_BORDA = new Color(0x5B7BA3);     // borda dos botões secundários
    public static final Color MARROM_BOTAO = new Color(0x4A140C);   // botões principais e cartões em destaque
    public static final Color CAMPO_ESCURO = new Color(0x3A0F09);   // campos de texto, tabelas e cartões
    public static final Color MARROM_LINHA = new Color(0x5A1E14);   // linhas da tabela / seleção
    public static final Color BORDA_CLARA = new Color(0xF4EDE4);    // bordas claras (creme)
    public static final Color TEXTO = Color.WHITE;
    public static final Color TEXTO_SUAVE = new Color(0xE9DCCB);
    public static final Color TEXTO_RODAPE = new Color(0xCBD5E1);
    public static final Color DOURADO = new Color(0xF2C94C);        // saldo em destaque
    public static final Color VERDE = new Color(0xA8E6A1);          // valores positivos
    public static final Color VERMELHO = new Color(0xFFB4A6);       // valores negativos

    public static final Font TITULO = new Font("SansSerif", Font.BOLD, 24);
    public static final Font SUBTITULO = new Font("SansSerif", Font.BOLD, 18);
    public static final Font TEXTO_NORMAL = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font TEXTO_NEGRITO = new Font("SansSerif", Font.BOLD, 14);
    public static final Font TEXTO_PEQUENO = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font VALOR_GRANDE = new Font("SansSerif", Font.BOLD, 30);

    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Tema() {
    }

    /**
     * Chamado uma vez no início do programa (TelaPrincipal.main).
     * Usa o visual "Metal" do Java, que respeita as cores que definimos, e troca algumas
     * cores padrão dele (azul-claro e cinza) pelas cores do Money Buu.
     */
    public static void configurarVisual() {
        try {
            javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // se não conseguir, segue com o visual padrão
        }
        javax.swing.UIManager.put("ToggleButton.select", MARROM_BOTAO);
        javax.swing.UIManager.put("Button.select", MARROM_LINHA);
        javax.swing.UIManager.put("ComboBox.disabledBackground", CAMPO_ESCURO);
        javax.swing.UIManager.put("ComboBox.disabledForeground", TEXTO_SUAVE);
        javax.swing.UIManager.put("ComboBox.selectionBackground", MARROM_LINHA);
        javax.swing.UIManager.put("ComboBox.selectionForeground", TEXTO);
        javax.swing.UIManager.put("ToggleButton.disabledText", TEXTO_SUAVE);
    }

    // ===================== Componentes estilizados =====================

    public static JLabel titulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO);
        label.setFont(TITULO);
        return label;
    }

    public static JLabel rotulo(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO);
        label.setFont(TEXTO_NORMAL);
        return label;
    }

    public static JLabel textoSuave(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(TEXTO_SUAVE);
        label.setFont(TEXTO_PEQUENO);
        return label;
    }

    /** Botão principal: fundo marrom com borda creme (igual ao "Criar conta" do colega). */
    public static JButton botaoDestaque(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(MARROM_BOTAO);
        botao.setForeground(TEXTO);
        botao.setFont(TEXTO_NEGRITO);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_CLARA, 2), new EmptyBorder(8, 16, 8, 16)));
        configurarBotao(botao);
        return botao;
    }

    /** Botão secundário: fundo azul com borda fina. */
    public static JButton botaoSecundario(String texto) {
        JButton botao = new JButton(texto);
        botao.setBackground(AZUL_MARINHO);
        botao.setForeground(TEXTO);
        botao.setFont(TEXTO_NORMAL);
        botao.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AZUL_BORDA, 1), new EmptyBorder(7, 12, 7, 12)));
        configurarBotao(botao);
        return botao;
    }

    private static void configurarBotao(JButton botao) {
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setContentAreaFilled(true);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JTextField campo(String textoInicial) {
        JTextField campo = new JTextField(textoInicial);
        estilizarCampo(campo);
        return campo;
    }

    public static void estilizarCampo(JComponent campo) {
        campo.setBackground(CAMPO_ESCURO);
        campo.setForeground(TEXTO);
        campo.setFont(TEXTO_NORMAL);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA_CLARA, 1), new EmptyBorder(6, 8, 6, 8)));
        if (campo instanceof JTextField texto) {
            texto.setCaretColor(TEXTO);
        }
    }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setBackground(CAMPO_ESCURO);
        combo.setForeground(TEXTO);
        combo.setFont(TEXTO_NORMAL);
        return combo;
    }

    /** Painel transparente (deixa aparecer o fundo azul da tela). */
    public static JPanel painelTransparente() {
        JPanel painel = new JPanel();
        painel.setOpaque(false);
        return painel;
    }

    /** "Cartão" marrom escuro com bordas internas, usado para saldo, envelopes, totais. */
    public static JPanel cartao() {
        JPanel painel = new JPanel();
        painel.setBackground(CAMPO_ESCURO);
        painel.setBorder(new EmptyBorder(12, 16, 12, 16));
        return painel;
    }

    /** Coloca um rótulo em cima de um campo, já alinhados à esquerda. */
    public static JPanel campoComRotulo(String rotulo, JComponent campo) {
        JPanel painel = new JPanel(new java.awt.BorderLayout(0, 5));
        painel.setOpaque(false);
        painel.add(rotulo(rotulo), java.awt.BorderLayout.NORTH);
        painel.add(campo, java.awt.BorderLayout.CENTER);
        painel.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.setMaximumSize(new Dimension(Integer.MAX_VALUE, painel.getPreferredSize().height));
        return painel;
    }

    // ===================== Conversão de textos digitados =====================

    /**
     * Lê um valor em reais digitado pelo usuário.
     * Aceita "1500", "1500,50", "1.500,50" e "1500.50".
     */
    public static BigDecimal lerValor(String texto) {
        String limpo = texto == null ? "" : texto.trim().replace("R$", "").replace(" ", "");
        if (limpo.isEmpty()) {
            throw new ValorInvalidoException("Informe um valor.");
        }
        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(limpo);
        } catch (NumberFormatException e) {
            throw new ValorInvalidoException("Valor inválido: \"" + texto.trim() + "\". Use, por exemplo, 1500,50.");
        }
    }

    /** Lê uma data no formato dd/mm/aaaa. Texto vazio devolve null (quando o campo é opcional). */
    public static LocalDate lerData(String texto, boolean obrigatoria) {
        String limpo = texto == null ? "" : texto.trim();
        if (limpo.isEmpty()) {
            if (obrigatoria) {
                throw new IllegalArgumentException("Informe a data (dd/mm/aaaa).");
            }
            return null;
        }
        try {
            return LocalDate.parse(limpo, FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: \"" + limpo + "\". Use o formato dd/mm/aaaa.");
        }
    }

    // ===================== Logo do fantasminha =====================

    /** Desenha o fantasminha do logotipo (sem precisar de arquivo de imagem). */
    public static class IconeFantasma implements Icon {
        private final int tamanho;

        public IconeFantasma(int tamanho) {
            this.tamanho = tamanho;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            double s = tamanho / 38.0;
            g2.scale(s, s);

            Path2D corpo = new Path2D.Double();
            corpo.moveTo(17, 2);
            corpo.curveTo(9, 2, 4, 8, 4, 16);
            corpo.lineTo(4, 34);
            corpo.lineTo(8, 31);
            corpo.lineTo(12, 34);
            corpo.lineTo(17, 31);
            corpo.lineTo(22, 34);
            corpo.lineTo(26, 31);
            corpo.lineTo(30, 34);
            corpo.lineTo(30, 16);
            corpo.curveTo(30, 8, 25, 2, 17, 2);
            corpo.closePath();

            g2.setColor(Color.WHITE);
            g2.fill(corpo);
            g2.setColor(CAMPO_ESCURO);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(corpo);
            g2.fillOval(10, 14, 5, 5);
            g2.fillOval(19, 14, 5, 5);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return (int) Math.round(tamanho * 34 / 38.0);
        }

        @Override
        public int getIconHeight() {
            return tamanho;
        }
    }
}
