package Telas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import modelo.Conta;
import modelo.Envelope;
import modelo.Moeda;

/**
 * Janela de envelopes de uma conta (RF06): criar, guardar dinheiro, retirar e remover.
 * Cada alteração chama "aoAlterar", que na TelaPrincipal salva no dados.json e atualiza o saldo.
 */
public class TelaEnvelopes extends JDialog {
    private final Conta conta;
    private final Runnable aoAlterar;

    private final JLabel lblDisponivel = Tema.textoSuave(" ");
    private final JPanel listaEnvelopes = Tema.painelTransparente();
    private final JTextField campoNome = Tema.campo("");
    private final JTextField campoMeta = Tema.campo("");

    public TelaEnvelopes(JFrame dono, Conta conta, Runnable aoAlterar) {
        super(dono, "Envelopes", true);
        this.conta = conta;
        this.aoAlterar = aoAlterar;

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.AZUL_MARINHO);
        raiz.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel cabeca = Tema.painelTransparente();
        cabeca.setLayout(new BoxLayout(cabeca, BoxLayout.Y_AXIS));
        cabeca.add(Tema.titulo("Envelopes"));
        cabeca.add(Box.createVerticalStrut(4));
        lblDisponivel.setFont(Tema.TEXTO_NORMAL);
        cabeca.add(lblDisponivel);
        raiz.add(cabeca, BorderLayout.NORTH);

        listaEnvelopes.setLayout(new BoxLayout(listaEnvelopes, BoxLayout.Y_AXIS));
        JScrollPane rolagem = new JScrollPane(listaEnvelopes);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        raiz.add(rolagem, BorderLayout.CENTER);

        raiz.add(montarFormularioNovo(), BorderLayout.SOUTH);

        setContentPane(raiz);
        setSize(720, 560);
        setLocationRelativeTo(dono);
        recarregar();
    }

    private JPanel montarFormularioNovo() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.AZUL_LINHA), new EmptyBorder(14, 0, 0, 0)));

        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.SOUTHWEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 10);

        g.gridx = 0;
        g.weightx = 1;
        form.add(Tema.campoComRotulo("Nome do envelope", campoNome), g);
        g.gridx = 1;
        g.weightx = 0;
        campoMeta.setColumns(9);
        form.add(Tema.campoComRotulo("Meta (R$)", campoMeta), g);
        g.gridx = 2;
        g.insets = new Insets(0, 0, 0, 0);
        g.fill = GridBagConstraints.NONE;
        JButton btnCriar = Tema.botaoDestaque("+ Criar envelope");
        btnCriar.addActionListener(e -> criarEnvelope());
        form.add(btnCriar, g);
        return form;
    }

    /** Redesenha a lista de envelopes e o saldo disponível. */
    private void recarregar() {
        lblDisponivel.setText("Conta " + conta.getNome() + " · disponível "
                + Moeda.formatar(conta.calcularSaldoDisponivel()));
        listaEnvelopes.removeAll();
        if (conta.getEnvelopes().isEmpty()) {
            JLabel vazio = Tema.textoSuave("Esta conta ainda não tem envelopes. Crie o primeiro abaixo.");
            vazio.setFont(Tema.TEXTO_NORMAL);
            vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
            listaEnvelopes.add(vazio);
        }
        for (Envelope envelope : conta.getEnvelopes()) {
            listaEnvelopes.add(criarCartao(envelope));
            listaEnvelopes.add(Box.createVerticalStrut(10));
        }
        listaEnvelopes.revalidate();
        listaEnvelopes.repaint();
    }

    private JPanel criarCartao(Envelope envelope) {
        JPanel cartao = Tema.cartao();
        cartao.setLayout(new BorderLayout(0, 8));
        cartao.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linhaTopo = new JPanel(new BorderLayout());
        linhaTopo.setOpaque(false);
        JLabel nome = new JLabel(envelope.getNome() + (envelope.metaAtingida() ? "   ✔ meta atingida" : ""));
        nome.setFont(Tema.TEXTO_NEGRITO);
        nome.setForeground(envelope.metaAtingida() ? Tema.VERDE : Tema.TEXTO);
        JLabel valores = Tema.textoSuave(Moeda.formatar(envelope.getValorReservado()) + " de "
                + Moeda.formatar(envelope.getMeta()) + " · " + envelope.calcularProgresso().stripTrailingZeros().toPlainString() + "%");
        valores.setFont(Tema.TEXTO_NORMAL);
        linhaTopo.add(nome, BorderLayout.WEST);
        linhaTopo.add(valores, BorderLayout.EAST);

        JProgressBar barra = new JProgressBar(0, 100);
        barra.setValue(Math.min(100, envelope.calcularProgresso().intValue()));
        barra.setForeground(envelope.metaAtingida() ? Tema.VERDE : Tema.DOURADO);
        barra.setBackground(Tema.AZUL_MARINHO);
        barra.setBorderPainted(false);
        barra.setPreferredSize(new Dimension(10, 10));

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botoes.setOpaque(false);
        JButton btnGuardar = Tema.botaoSecundario("Guardar");
        JButton btnRetirar = Tema.botaoSecundario("Retirar");
        JButton btnRemover = Tema.botaoSecundario("Remover");
        btnGuardar.addActionListener(e -> guardar(envelope));
        btnRetirar.addActionListener(e -> retirar(envelope));
        btnRemover.addActionListener(e -> remover(envelope));
        botoes.add(btnGuardar);
        botoes.add(btnRetirar);
        botoes.add(btnRemover);

        cartao.add(linhaTopo, BorderLayout.NORTH);
        cartao.add(barra, BorderLayout.CENTER);
        cartao.add(botoes, BorderLayout.SOUTH);
        cartao.setMaximumSize(new Dimension(Integer.MAX_VALUE, cartao.getPreferredSize().height));
        return cartao;
    }

    private BigDecimal pedirValor(String pergunta) {
        String texto = JOptionPane.showInputDialog(this, pergunta, "Envelopes", JOptionPane.QUESTION_MESSAGE);
        if (texto == null) {
            return null; // clicou em Cancelar
        }
        return Tema.lerValor(texto);
    }

    private void guardar(Envelope envelope) {
        executar(() -> {
            BigDecimal valor = pedirValor("Quanto guardar em \"" + envelope.getNome() + "\"? (R$)");
            if (valor != null) {
                conta.guardarNoEnvelope(envelope.getId(), valor);
                avisarAlteracao();
            }
        });
    }

    private void retirar(Envelope envelope) {
        executar(() -> {
            BigDecimal valor = pedirValor("Quanto retirar de \"" + envelope.getNome() + "\"? (R$)");
            if (valor != null) {
                conta.retirarDoEnvelope(envelope.getId(), valor);
                avisarAlteracao();
            }
        });
    }

    private void remover(Envelope envelope) {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Remover o envelope \"" + envelope.getNome() + "\"?\nO valor reservado volta a ficar disponível na conta.",
                "Remover envelope", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta == JOptionPane.YES_OPTION) {
            executar(() -> {
                conta.removerEnvelope(envelope.getId());
                avisarAlteracao();
            });
        }
    }

    private void criarEnvelope() {
        executar(() -> {
            String nome = campoNome.getText().trim();
            BigDecimal meta = Tema.lerValor(campoMeta.getText());
            conta.adicionarEnvelope(new Envelope(nome, meta));
            campoNome.setText("");
            campoMeta.setText("");
            avisarAlteracao();
        });
    }

    private void avisarAlteracao() {
        if (aoAlterar != null) {
            aoAlterar.run();
        }
        recarregar();
    }

    /** Executa uma ação e, se o modelo lançar uma exceção, mostra a mensagem dela. */
    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}
