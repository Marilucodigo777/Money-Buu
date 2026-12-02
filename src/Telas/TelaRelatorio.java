package Telas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.TreeSet;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import modelo.Categoria;
import modelo.Conta;
import modelo.Moeda;
import modelo.Relatorio;
import modelo.Transacao;

/**
 * Relatório do mês (RF05): receitas, despesas e saldo de todas as contas, e o total por categoria.
 * Os números vêm da classe Relatorio do modelo; esta tela só mostra.
 */
public class TelaRelatorio extends JDialog {
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private final GerenciadorDados dados;
    private final JComboBox<YearMonth> comboMes = Tema.combo();
    private final JLabel lblReceitas = valorGrande(Tema.VERDE);
    private final JLabel lblDespesas = valorGrande(Tema.VERMELHO);
    private final JLabel lblSaldo = valorGrande(Tema.DOURADO);
    private final JPanel painelCategorias = Tema.cartao();

    public TelaRelatorio(JFrame dono, GerenciadorDados dados) {
        super(dono, "Relatório do mês", true);
        this.dados = dados;

        JPanel raiz = new JPanel(new BorderLayout(0, 16));
        raiz.setBackground(Tema.AZUL_MARINHO);
        raiz.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel cabeca = new JPanel(new BorderLayout());
        cabeca.setOpaque(false);
        cabeca.add(Tema.titulo("Relatório do mês"), BorderLayout.WEST);
        JPanel escolhaMes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        escolhaMes.setOpaque(false);
        escolhaMes.add(Tema.rotulo("Mês"));
        preencherMeses();
        comboMes.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                          boolean sel, boolean foco) {
                Object texto = (valor instanceof YearMonth m) ? m.format(FORMATO_MES) : valor;
                return super.getListCellRendererComponent(lista, texto, i, sel, foco);
            }
        });
        comboMes.addActionListener(e -> atualizar());
        escolhaMes.add(comboMes);
        cabeca.add(escolhaMes, BorderLayout.EAST);
        raiz.add(cabeca, BorderLayout.NORTH);

        JPanel corpo = Tema.painelTransparente();
        corpo.setLayout(new BorderLayout(0, 14));
        JPanel totais = new JPanel(new GridLayout(1, 3, 12, 0));
        totais.setOpaque(false);
        totais.add(cartaoTotal("Receitas", lblReceitas, false));
        totais.add(cartaoTotal("Despesas", lblDespesas, false));
        totais.add(cartaoTotal("Saldo do mês", lblSaldo, true));
        corpo.add(totais, BorderLayout.NORTH);

        JPanel blocoCategorias = new JPanel(new BorderLayout(0, 8));
        blocoCategorias.setOpaque(false);
        JLabel lblPorCategoria = new JLabel("Por categoria");
        lblPorCategoria.setFont(Tema.SUBTITULO);
        lblPorCategoria.setForeground(Tema.TEXTO);
        blocoCategorias.add(lblPorCategoria, BorderLayout.NORTH);
        painelCategorias.setLayout(new BoxLayout(painelCategorias, BoxLayout.Y_AXIS));
        JPanel alinhaTopo = new JPanel(new BorderLayout());
        alinhaTopo.setOpaque(false);
        alinhaTopo.add(painelCategorias, BorderLayout.NORTH);
        blocoCategorias.add(alinhaTopo, BorderLayout.CENTER);
        corpo.add(blocoCategorias, BorderLayout.CENTER);
        raiz.add(corpo, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        JLabel nota = Tema.textoSuave("Todas as contas somadas. Transferências não entram (só mudam o dinheiro de lugar).");
        nota.setForeground(Tema.TEXTO_RODAPE);
        rodape.add(nota, BorderLayout.WEST);
        JButton btnFechar = Tema.botaoSecundario("Fechar");
        btnFechar.addActionListener(e -> dispose());
        rodape.add(btnFechar, BorderLayout.EAST);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        setSize(720, 560);
        setLocationRelativeTo(dono);
        atualizar();
    }

    /** Meses que aparecem no combo: o mês atual e todos os meses que têm alguma transação. */
    private void preencherMeses() {
        TreeSet<YearMonth> meses = new TreeSet<>();
        meses.add(YearMonth.now());
        for (Conta conta : dados.getContas()) {
            for (Transacao t : conta.getTransacoes()) {
                meses.add(YearMonth.from(t.getData()));
            }
        }
        for (YearMonth mes : meses.descendingSet()) {
            comboMes.addItem(mes);
        }
    }

    private void atualizar() {
        YearMonth mes = (YearMonth) comboMes.getSelectedItem();
        if (mes == null) {
            return;
        }
        Relatorio relatorio = new Relatorio(dados.getContas());
        lblReceitas.setText(Moeda.formatar(relatorio.totalReceitas(mes)));
        lblDespesas.setText(Moeda.formatar(relatorio.totalDespesas(mes)));
        lblSaldo.setText(Moeda.formatar(relatorio.total(mes)));

        painelCategorias.removeAll();
        boolean algumaLinha = false;
        for (Categoria c : dados.getCategorias()) {
            BigDecimal total = relatorio.total(mes, c);
            if (total.signum() == 0) {
                continue;
            }
            algumaLinha = true;
            painelCategorias.add(linhaCategoria(c.getNome(), total));
        }
        if (!algumaLinha) {
            JLabel vazio = Tema.textoSuave("Nenhuma receita ou despesa com categoria neste mês.");
            vazio.setFont(Tema.TEXTO_NORMAL);
            painelCategorias.add(vazio);
        }
        painelCategorias.revalidate();
        painelCategorias.repaint();
    }

    private JPanel linhaCategoria(String nome, BigDecimal total) {
        JPanel linha = new JPanel(new BorderLayout());
        linha.setOpaque(false);
        linha.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.MARROM_LINHA), new EmptyBorder(8, 0, 8, 0)));
        linha.add(Tema.rotulo(nome), BorderLayout.WEST);
        JLabel valor = new JLabel((total.signum() < 0 ? "− " : "+ ") + Moeda.formatar(total.abs()));
        valor.setFont(Tema.TEXTO_NEGRITO);
        valor.setForeground(total.signum() < 0 ? Tema.VERMELHO : Tema.VERDE);
        linha.add(valor, BorderLayout.EAST);
        linha.setAlignmentX(Component.LEFT_ALIGNMENT);
        return linha;
    }

    private static JLabel valorGrande(Color cor) {
        JLabel label = new JLabel("R$ 0,00");
        label.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 22));
        label.setForeground(cor);
        return label;
    }

    private JPanel cartaoTotal(String titulo, JLabel valor, boolean destaque) {
        JPanel cartao = Tema.cartao();
        cartao.setLayout(new BorderLayout(0, 4));
        if (destaque) {
            cartao.setBackground(Tema.MARROM_BOTAO);
            cartao.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Tema.DOURADO, 2), new EmptyBorder(10, 14, 10, 14)));
        }
        cartao.add(Tema.textoSuave(titulo), BorderLayout.NORTH);
        cartao.add(valor, BorderLayout.CENTER);
        return cartao;
    }
}
