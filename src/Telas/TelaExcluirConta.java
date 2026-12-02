package Telas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TelaExcluirConta extends JDialog {
    private static final Color AZUL_MARINHO = new Color(0x14304F);
    private static final Color MARROM_BOTAO = new Color(0x4A140C);
    private static final Color BORDA_CLARA  = new Color(0xF4EDE4);

    private boolean excluidaComSucesso = false;

    public TelaExcluirConta(
            Frame owner,
            String nomeConta,
            int qtdTransacoes,
            int qtdEnvelopes,
            boolean possuiTransferencias,
            Runnable acaoExcluir
    ) {
        super(owner, "Excluir conta?", true);

        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(AZUL_MARINHO);
        painel.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titulo = new JLabel("Excluir conta?");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        painel.add(titulo, BorderLayout.NORTH);

        JLabel mensagem = new JLabel();
        mensagem.setForeground(Color.WHITE);
        mensagem.setFont(new Font("SansSerif", Font.PLAIN, 15));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        acoes.setOpaque(false);

        JButton btnCancelar = new JButton("Cancelar");
        estilizarBotaoSecundario(btnCancelar);
        btnCancelar.addActionListener(e -> dispose());
        acoes.add(btnCancelar);

        if (possuiTransferencias) {
            mensagem.setText(
                    "<html>Não é possível excluir a conta <b>\"" + escaparHtml(nomeConta) + "\"</b> " +
                    "pois ela possui transferências vinculadas.</html>"
            );
        } else {
            mensagem.setText(
                    "<html>Tem certeza que quer excluir a conta <b>\"" + escaparHtml(nomeConta) + "\"</b>? " +
                    "Serão apagadas " + qtdTransacoes + " transações e " +
                    qtdEnvelopes + " envelope(s) desta conta.</html>"
            );

            JButton btnExcluir = new JButton("Excluir");
            estilizarBotaoDestaque(btnExcluir);
            btnExcluir.setFont(new Font("SansSerif", Font.BOLD, 15));
            btnExcluir.addActionListener(e -> {
                if (acaoExcluir != null) {
                    acaoExcluir.run();
                }
                excluidaComSucesso = true;
                dispose();
            });
            acoes.add(btnExcluir);
        }

        painel.add(mensagem, BorderLayout.CENTER);
        painel.add(acoes, BorderLayout.SOUTH);

        setContentPane(painel);
        setSize(450, 250);
        setLocationRelativeTo(owner);
    }

    private void estilizarBotaoDestaque(JButton botao) {
        botao.setBackground(MARROM_BOTAO);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(BORDA_CLARA, 2));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void estilizarBotaoSecundario(JButton botao) {
        botao.setBackground(AZUL_MARINHO);
        botao.setForeground(Color.WHITE);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(BORDA_CLARA, 1));
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public boolean isExcluidaComSucesso() {
        return excluidaComSucesso;
    }
}
