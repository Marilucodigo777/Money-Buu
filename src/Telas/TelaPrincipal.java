package Telas;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import excecoes.ArquivoDadosException;
import modelo.Categoria;
import modelo.Conta;
import modelo.Moeda;
import modelo.Transacao;
import persistencia.ExportadorCsv;

/**
 * Janela principal do Money Buu (RF01, RF03, RF04, RF07 e RF10):
 * contas à esquerda, saldo e botões no topo, histórico com filtros no centro.
 * Para abrir a interface gráfica, execute o main desta classe.
 */
public class TelaPrincipal extends JFrame {
    private final GerenciadorDados dados;

    private final DefaultListModel<Conta> modeloContas = new DefaultListModel<>();
    private final JList<Conta> listaContas = new JList<>(modeloContas);

    private final JLabel lblTituloSaldo = Tema.textoSuave("Saldo atual");
    private final JLabel lblSaldo = new JLabel("R$ 0,00");
    private final JLabel lblDisponivel = Tema.textoSuave(" ");

    private final JTextField campoDe = Tema.campo("");
    private final JTextField campoAte = Tema.campo("");
    private final JComboBox<Object> comboCategoria = Tema.combo();

    private final TransacaoTableModel modeloTabela = new TransacaoTableModel();
    private final JTable tabela = new JTable(modeloTabela);

    private final JButton btnReceita = Tema.botaoDestaque("+ Receita");
    private final JButton btnDespesa = Tema.botaoDestaque("− Despesa");
    private final JButton btnTransferir = Tema.botaoDestaque("⇄ Transferir");
    private final JButton btnEditar = Tema.botaoSecundario("Editar selecionada");
    private final JButton btnExcluirTransacao = Tema.botaoSecundario("Excluir selecionada");
    private final JButton btnExportar = Tema.botaoSecundario("Exportar CSV");
    private final JButton btnExcluirConta = Tema.botaoSecundario("Excluir conta");
    private final JButton btnEnvelopes = Tema.botaoSecundario("Envelopes");

    private static final String TODAS = "Todas";

    public TelaPrincipal(GerenciadorDados dados) {
        super("Money Buu");
        this.dados = dados;

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Tema.AZUL_MARINHO);
        raiz.add(montarCabecalho(), BorderLayout.NORTH);
        raiz.add(montarPainelContas(), BorderLayout.WEST);
        raiz.add(montarPainelCentral(), BorderLayout.CENTER);
        setContentPane(raiz);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        listaContas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                atualizarDetalhesDaConta();
            }
        });

        atualizarCategoriasDoFiltro();
        atualizarListaDeContas(null);
    }

    // =============================== Montagem da tela ===============================

    private JPanel montarCabecalho() {
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setOpaque(false);
        cabecalho.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.AZUL_LINHA), new EmptyBorder(12, 22, 12, 22)));

        JLabel logo = new JLabel("Money Buu", new Tema.IconeFantasma(36), SwingConstants.LEFT);
        logo.setIconTextGap(10);
        logo.setForeground(Tema.TEXTO);
        logo.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 28));
        cabecalho.add(logo, BorderLayout.WEST);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        nav.setOpaque(false);
        JButton btnRelatorio = Tema.botaoSecundario("Relatório do mês");
        JButton btnCategorias = Tema.botaoSecundario("Categorias");
        btnEnvelopes.addActionListener(e -> abrirEnvelopes());
        btnRelatorio.addActionListener(e -> new TelaRelatorio(this, dados).setVisible(true));
        btnCategorias.addActionListener(e -> abrirCategorias());
        nav.add(btnEnvelopes);
        nav.add(btnRelatorio);
        nav.add(btnCategorias);
        cabecalho.add(nav, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel montarPainelContas() {
        JPanel painel = new JPanel(new BorderLayout(0, 10));
        painel.setOpaque(false);
        painel.setPreferredSize(new Dimension(240, 0));
        painel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Tema.AZUL_LINHA), new EmptyBorder(16, 16, 16, 16)));

        JLabel titulo = Tema.textoSuave("MINHAS CONTAS");
        titulo.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        painel.add(titulo, BorderLayout.NORTH);

        listaContas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaContas.setOpaque(false);
        listaContas.setBackground(Tema.AZUL_MARINHO);
        listaContas.setCellRenderer(new RenderizadorConta());
        JScrollPane rolagem = new JScrollPane(listaContas);
        rolagem.setBorder(null);
        rolagem.setOpaque(false);
        rolagem.getViewport().setOpaque(false);
        painel.add(rolagem, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new GridLayout(2, 1, 0, 8));
        botoes.setOpaque(false);
        JButton btnNovaConta = Tema.botaoDestaque("+ Nova conta");
        btnNovaConta.addActionListener(e -> abrirNovaConta());
        btnExcluirConta.addActionListener(e -> abrirExcluirConta());
        botoes.add(btnNovaConta);
        botoes.add(btnExcluirConta);
        painel.add(botoes, BorderLayout.SOUTH);
        return painel;
    }

    private JPanel montarPainelCentral() {
        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.setBorder(new EmptyBorder(16, 22, 16, 22));

        // ---- Topo: cartão de saldo + botões de nova transação ----
        JPanel topo = new JPanel(new BorderLayout(14, 0));
        topo.setOpaque(false);

        JPanel cartaoSaldo = Tema.cartao();
        cartaoSaldo.setLayout(new BoxLayout(cartaoSaldo, BoxLayout.Y_AXIS));
        lblSaldo.setFont(Tema.VALOR_GRANDE);
        lblSaldo.setForeground(Tema.DOURADO);
        cartaoSaldo.add(lblTituloSaldo);
        cartaoSaldo.add(Box.createVerticalStrut(4));
        cartaoSaldo.add(lblSaldo);
        cartaoSaldo.add(Box.createVerticalStrut(4));
        cartaoSaldo.add(lblDisponivel);
        topo.add(cartaoSaldo, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new GridLayout(3, 1, 0, 8));
        acoes.setOpaque(false);
        btnReceita.addActionListener(e -> abrirNovaTransacao(TelaTransacao.RECEITA));
        btnDespesa.addActionListener(e -> abrirNovaTransacao(TelaTransacao.DESPESA));
        btnTransferir.addActionListener(e -> abrirNovaTransacao(TelaTransacao.TRANSFERENCIA));
        acoes.add(btnReceita);
        acoes.add(btnDespesa);
        acoes.add(btnTransferir);
        topo.add(acoes, BorderLayout.EAST);

        // ---- Meio: título "Histórico" + filtros + tabela ----
        JPanel meio = new JPanel(new BorderLayout(0, 10));
        meio.setOpaque(false);

        JPanel barraFiltros = new JPanel(new BorderLayout());
        barraFiltros.setOpaque(false);
        JLabel lblHistorico = new JLabel("Histórico");
        lblHistorico.setFont(Tema.SUBTITULO);
        lblHistorico.setForeground(Tema.TEXTO);
        barraFiltros.add(lblHistorico, BorderLayout.WEST);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        campoDe.setColumns(8);
        campoAte.setColumns(8);
        campoDe.setToolTipText("dd/mm/aaaa (vazio = sem limite)");
        campoAte.setToolTipText("dd/mm/aaaa (vazio = sem limite)");
        comboCategoria.setPreferredSize(new Dimension(140, campoDe.getPreferredSize().height));
        JButton btnFiltrar = Tema.botaoSecundario("Filtrar");
        JButton btnLimpar = Tema.botaoSecundario("Limpar");
        btnFiltrar.addActionListener(e -> atualizarTabela(true));
        btnLimpar.addActionListener(e -> {
            campoDe.setText("");
            campoAte.setText("");
            comboCategoria.setSelectedIndex(0);
            atualizarTabela(true);
        });
        filtros.add(Tema.textoSuave("De"));
        filtros.add(campoDe);
        filtros.add(Tema.textoSuave("Até"));
        filtros.add(campoAte);
        filtros.add(Tema.textoSuave("Categoria"));
        filtros.add(comboCategoria);
        filtros.add(btnFiltrar);
        filtros.add(btnLimpar);
        barraFiltros.add(filtros, BorderLayout.EAST);
        meio.add(barraFiltros, BorderLayout.NORTH);

        configurarTabela();
        JScrollPane rolagemTabela = new JScrollPane(tabela);
        rolagemTabela.setBorder(BorderFactory.createLineBorder(Tema.MARROM_LINHA));
        rolagemTabela.getViewport().setBackground(Tema.CAMPO_ESCURO);
        meio.add(rolagemTabela, BorderLayout.CENTER);

        // ---- Base: ações sobre a transação selecionada ----
        JPanel base = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        base.setOpaque(false);
        btnEditar.addActionListener(e -> editarSelecionada());
        btnExcluirTransacao.addActionListener(e -> excluirSelecionada());
        btnExportar.addActionListener(e -> exportarCsv());
        btnExportar.setForeground(Tema.DOURADO);
        btnExportar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.DOURADO, 1), new EmptyBorder(7, 12, 7, 12)));
        base.add(btnEditar);
        base.add(btnExcluirTransacao);
        base.add(btnExportar);

        centro.add(topo, BorderLayout.NORTH);
        centro.add(meio, BorderLayout.CENTER);
        centro.add(base, BorderLayout.SOUTH);
        return centro;
    }

    private void configurarTabela() {
        tabela.setBackground(Tema.CAMPO_ESCURO);
        tabela.setForeground(Tema.TEXTO);
        tabela.setFont(Tema.TEXTO_NORMAL);
        tabela.setRowHeight(30);
        tabela.setGridColor(Tema.MARROM_LINHA);
        tabela.setShowVerticalLines(false);
        tabela.setSelectionBackground(Tema.MARROM_LINHA);
        tabela.setSelectionForeground(Tema.TEXTO);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFillsViewportHeight(true);

        JTableHeader cabecalho = tabela.getTableHeader();
        cabecalho.setReorderingAllowed(false);
        DefaultTableCellRenderer renderCabecalho = new DefaultTableCellRenderer();
        renderCabecalho.setBackground(Tema.AZUL_MARINHO);
        renderCabecalho.setForeground(Tema.TEXTO_RODAPE);
        renderCabecalho.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        renderCabecalho.setBorder(new EmptyBorder(6, 8, 6, 8));
        cabecalho.setDefaultRenderer(renderCabecalho);

        DefaultTableCellRenderer renderTexto = new DefaultTableCellRenderer();
        renderTexto.setBorder(new EmptyBorder(0, 8, 0, 8));
        tabela.setDefaultRenderer(Object.class, renderTexto);
        tabela.setDefaultRenderer(Integer.class, renderTexto);

        // Coluna Valor: verde quando entra dinheiro, vermelho quando sai
        tabela.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                           boolean foco, int linha, int coluna) {
                super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);
                setHorizontalAlignment(SwingConstants.RIGHT);
                setBorder(new EmptyBorder(0, 8, 0, 12));
                int linhaModelo = t.convertRowIndexToModel(linha);
                setForeground(modeloTabela.getEfeito(linhaModelo).signum() < 0 ? Tema.VERMELHO : Tema.VERDE);
                return this;
            }
        });

        int[] larguras = {50, 100, 120, 260, 130, 140};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getColumnModel().getColumn(0).setMaxWidth(60);

        tabela.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && tabela.getSelectedRow() >= 0) {
                    editarSelecionada(); // duplo clique também edita
                }
            }
        });
    }

    // =============================== Atualização da tela ===============================

    /** Recarrega a lista de contas, tentando manter selecionada a conta indicada. */
    private void atualizarListaDeContas(Conta selecionar) {
        Conta alvo = selecionar != null ? selecionar : listaContas.getSelectedValue();
        modeloContas.clear();
        for (Conta c : dados.getContas()) {
            modeloContas.addElement(c);
        }
        if (alvo != null && modeloContas.contains(alvo)) {
            listaContas.setSelectedValue(alvo, true);
        } else if (!modeloContas.isEmpty()) {
            listaContas.setSelectedIndex(0);
        }
        atualizarDetalhesDaConta();
    }

    private void atualizarDetalhesDaConta() {
        Conta conta = listaContas.getSelectedValue();
        boolean temConta = conta != null;
        btnReceita.setEnabled(temConta);
        btnDespesa.setEnabled(temConta);
        btnTransferir.setEnabled(temConta && dados.getContas().size() >= 2);
        btnEditar.setEnabled(temConta);
        btnExcluirTransacao.setEnabled(temConta);
        btnExportar.setEnabled(temConta);
        btnExcluirConta.setEnabled(temConta);
        btnEnvelopes.setEnabled(temConta);

        if (!temConta) {
            lblTituloSaldo.setText("Nenhuma conta ainda");
            lblSaldo.setText("Crie sua primeira conta");
            lblSaldo.setFont(Tema.SUBTITULO);
            lblDisponivel.setText("Use o botão \"+ Nova conta\" à esquerda.");
        } else {
            BigDecimal saldo = conta.calcularSaldo();
            BigDecimal disponivel = conta.calcularSaldoDisponivel();
            BigDecimal reservado = saldo.subtract(disponivel);
            lblTituloSaldo.setText("Saldo atual · " + conta.getNome());
            lblSaldo.setFont(Tema.VALOR_GRANDE);
            lblSaldo.setText(Moeda.formatar(saldo));
            lblDisponivel.setText("Disponível: " + Moeda.formatar(disponivel)
                    + (reservado.signum() > 0 ? " (" + Moeda.formatar(reservado) + " em envelopes)" : ""));
        }
        listaContas.repaint();
        atualizarTabela(false);
    }

    /** Monta a tabela com o extrato da conta, aplicando os filtros (RF07). */
    private void atualizarTabela(boolean avisarErro) {
        Conta conta = listaContas.getSelectedValue();
        if (conta == null) {
            modeloTabela.setDados(null, List.of());
            return;
        }
        try {
            LocalDate inicio = Tema.lerData(campoDe.getText(), false);
            LocalDate fim = Tema.lerData(campoAte.getText(), false);
            Object escolha = comboCategoria.getSelectedItem();
            Categoria categoria = (escolha instanceof Categoria c) ? c : null;
            modeloTabela.setDados(conta, conta.listarExtrato(inicio, fim, categoria));
        } catch (IllegalArgumentException e) {
            if (avisarErro) {
                mostrarErro(e.getMessage());
            }
            modeloTabela.setDados(conta, conta.listarExtrato());
        }
    }

    private void atualizarCategoriasDoFiltro() {
        Object atual = comboCategoria.getSelectedItem();
        comboCategoria.removeAllItems();
        comboCategoria.addItem(TODAS);
        for (Categoria c : dados.getCategorias()) {
            comboCategoria.addItem(c);
        }
        comboCategoria.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int i,
                                                          boolean sel, boolean foco) {
                Object texto = (valor instanceof Categoria c) ? c.getNome() : valor;
                return super.getListCellRendererComponent(lista, texto, i, sel, foco);
            }
        });
        if (atual != null) {
            comboCategoria.setSelectedItem(atual);
        }
    }

    /** Grava no dados.json e redesenha a tela. Chamado depois de toda alteração. */
    void salvarEAtualizar() {
        try {
            dados.salvar();
        } catch (ArquivoDadosException e) {
            mostrarErro("Os dados não foram salvos: " + e.getMessage());
        }
        atualizarListaDeContas(null);
    }

    // =============================== Ações dos botões ===============================

    /** Usa a tela do colega (TelaNovaConta) sem alterar o código dela. */
    private void abrirNovaConta() {
        Conta[] criada = new Conta[1];
        TelaNovaConta tela = new TelaNovaConta(this,
                (nome, saldo) -> criada[0] = dados.criarConta(nome, BigDecimal.valueOf(saldo)));
        tela.setVisible(true); // modal: o código para aqui até a janela fechar
        if (tela.isCriadaComSucesso()) {
            salvarEAtualizar();
            atualizarListaDeContas(criada[0]);
        }
    }

    /** Usa a tela do colega (TelaExcluirConta) sem alterar o código dela. */
    private void abrirExcluirConta() {
        Conta conta = listaContas.getSelectedValue();
        if (conta == null) {
            mostrarErro("Selecione uma conta na lista.");
            return;
        }
        TelaExcluirConta tela = new TelaExcluirConta(this, conta.getNome(), conta.getTransacoes().size(),
                conta.getEnvelopes().size(), conta.temTransferencias(), () -> dados.excluirConta(conta));
        tela.setVisible(true);
        if (tela.isExcluidaComSucesso()) {
            salvarEAtualizar();
        }
    }

    private void abrirNovaTransacao(String tipo) {
        Conta conta = listaContas.getSelectedValue();
        if (conta == null) {
            return;
        }
        TelaTransacao tela = TelaTransacao.paraNova(this, dados, conta, tipo);
        tela.setVisible(true);
        if (tela.isSalvaComSucesso()) {
            salvarEAtualizar();
        }
    }

    private Transacao transacaoSelecionada() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione uma transação na tabela.");
            return null;
        }
        return modeloTabela.getTransacao(tabela.convertRowIndexToModel(linha));
    }

    private void editarSelecionada() {
        Conta conta = listaContas.getSelectedValue();
        Transacao t = transacaoSelecionada();
        if (conta == null || t == null) {
            return;
        }
        TelaTransacao tela = TelaTransacao.paraEditar(this, dados, conta, t);
        tela.setVisible(true);
        if (tela.isSalvaComSucesso()) {
            salvarEAtualizar();
        }
    }

    private void excluirSelecionada() {
        Conta conta = listaContas.getSelectedValue();
        Transacao t = transacaoSelecionada();
        if (conta == null || t == null) {
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(this,
                "Excluir a transação #" + t.getId() + " (" + t.getDescricao() + ")?",
                "Excluir transação", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            conta.removerTransacao(t.getId());
            salvarEAtualizar();
        } catch (RuntimeException e) {
            mostrarErro(e.getMessage());
        }
    }

    /** RF10: exporta o que está na tabela (já com os filtros aplicados). */
    private void exportarCsv() {
        Conta conta = listaContas.getSelectedValue();
        if (conta == null) {
            return;
        }
        JFileChooser escolher = new JFileChooser();
        escolher.setDialogTitle("Salvar extrato em CSV");
        escolher.setFileFilter(new FileNameExtensionFilter("Planilha CSV (*.csv)", "csv"));
        escolher.setSelectedFile(new java.io.File("extrato_" + conta.getNome().replaceAll("[^\\p{L}\\p{N}]+", "_") + ".csv"));
        if (escolher.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = escolher.getSelectedFile().toPath();
        if (!destino.getFileName().toString().toLowerCase().endsWith(".csv")) {
            destino = destino.resolveSibling(destino.getFileName() + ".csv");
        }
        try {
            ExportadorCsv.exportar(conta, modeloTabela.getTransacoes(), destino);
            JOptionPane.showMessageDialog(this, "Extrato exportado para:\n" + destino,
                    "Exportar CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (ArquivoDadosException e) {
            mostrarErro(e.getMessage());
        }
    }

    private void abrirEnvelopes() {
        Conta conta = listaContas.getSelectedValue();
        if (conta != null) {
            new TelaEnvelopes(this, conta, this::salvarEAtualizar).setVisible(true);
        }
    }

    private void abrirCategorias() {
        new TelaCategorias(this, dados, () -> {
            salvarEAtualizar();
            atualizarCategoriasDoFiltro();
        }).setVisible(true);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    // =============================== Aparência da lista de contas ===============================

    /** Desenha cada conta da lista como um "cartão" com nome e saldo. */
    private static class RenderizadorConta extends JPanel implements javax.swing.ListCellRenderer<Conta> {
        private final JLabel nome = new JLabel();
        private final JLabel saldo = new JLabel();

        RenderizadorConta() {
            setLayout(new BorderLayout(0, 2));
            nome.setFont(Tema.TEXTO_NEGRITO);
            nome.setForeground(Tema.TEXTO);
            saldo.setFont(Tema.TEXTO_PEQUENO);
            saldo.setForeground(Tema.TEXTO_SUAVE);
            add(nome, BorderLayout.NORTH);
            add(saldo, BorderLayout.SOUTH);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Conta> lista, Conta conta, int indice,
                                                      boolean selecionada, boolean foco) {
            nome.setText(conta.getNome());
            saldo.setText(Moeda.formatar(conta.calcularSaldo()));
            setBackground(selecionada ? Tema.MARROM_BOTAO : Tema.CAMPO_ESCURO);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 8, 0, Tema.AZUL_MARINHO), // espaço entre cartões
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(selecionada ? Tema.DOURADO : Tema.MARROM_LINHA,
                                    selecionada ? 2 : 1),
                            new EmptyBorder(8, 10, 8, 10))));
            return this;
        }
    }

    // =============================== Início do programa ===============================

    public static void main(String[] args) {
        Tema.configurarVisual();

        SwingUtilities.invokeLater(() -> {
            GerenciadorDados dados = new GerenciadorDados();
            String aviso = dados.carregar();
            TelaPrincipal tela = new TelaPrincipal(dados);
            tela.setVisible(true);
            if (aviso != null) {
                JOptionPane.showMessageDialog(tela, aviso, "Problema ao ler os dados", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}
