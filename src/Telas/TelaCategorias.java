package Telas;

import java.awt.BorderLayout;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import modelo.Categoria;

/**
 * Lista as categorias e permite criar novas (como a opção 11 do Menu).
 * Não tem "excluir" porque transações antigas continuam usando a categoria.
 */
public class TelaCategorias extends JDialog {
    private final GerenciadorDados dados;
    private final Runnable aoAlterar;
    private final DefaultListModel<Categoria> modelo = new DefaultListModel<>();
    private final JTextField campoNome = Tema.campo("");

    public TelaCategorias(JFrame dono, GerenciadorDados dados, Runnable aoAlterar) {
        super(dono, "Categorias", true);
        this.dados = dados;
        this.aoAlterar = aoAlterar;

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBackground(Tema.AZUL_MARINHO);
        raiz.setBorder(new EmptyBorder(20, 26, 20, 26));
        raiz.add(Tema.titulo("Categorias"), BorderLayout.NORTH);

        JList<Categoria> lista = new JList<>(modelo);
        lista.setBackground(Tema.CAMPO_ESCURO);
        lista.setForeground(Tema.TEXTO);
        lista.setFont(Tema.TEXTO_NORMAL);
        lista.setSelectionBackground(Tema.MARROM_LINHA);
        lista.setSelectionForeground(Tema.TEXTO);
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor, int i, boolean sel, boolean foco) {
                super.getListCellRendererComponent(l, ((Categoria) valor).getNome(), i, sel, foco);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                return this;
            }
        });
        JScrollPane rolagem = new JScrollPane(lista);
        rolagem.setBorder(BorderFactory.createLineBorder(Tema.MARROM_LINHA));
        raiz.add(rolagem, BorderLayout.CENTER);

        JPanel nova = new JPanel(new BorderLayout(10, 0));
        nova.setOpaque(false);
        nova.add(Tema.campoComRotulo("Nova categoria", campoNome), BorderLayout.CENTER);
        JButton btnAdicionar = Tema.botaoDestaque("Adicionar");
        btnAdicionar.addActionListener(e -> adicionar());
        JPanel alinhaBase = new JPanel(new BorderLayout());
        alinhaBase.setOpaque(false);
        alinhaBase.add(btnAdicionar, BorderLayout.SOUTH);
        nova.add(alinhaBase, BorderLayout.EAST);
        raiz.add(nova, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnAdicionar);

        setContentPane(raiz);
        setSize(420, 460);
        setLocationRelativeTo(dono);
        recarregar();
    }

    private void recarregar() {
        modelo.clear();
        for (Categoria c : dados.getCategorias()) {
            modelo.addElement(c);
        }
    }

    private void adicionar() {
        try {
            dados.criarCategoria(campoNome.getText());
            campoNome.setText("");
            recarregar();
            if (aoAlterar != null) {
                aoAlterar.run();
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }
}
