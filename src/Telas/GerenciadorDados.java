package Telas;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import excecoes.ArquivoDadosException;
import excecoes.TransferenciaInvalidaException;
import modelo.Categoria;
import modelo.Conta;
import persistencia.DadosMoneyBuu;
import persistencia.RepositorioJson;

/**
 * Guarda os dados que as telas usam (contas e categorias) e conversa com o RepositorioJson.
 * Faz para a interface gráfica o mesmo papel que o Menu faz no terminal:
 * as telas pedem as coisas para ele, e ele grava no dados.json.
 */
public class GerenciadorDados {
    private static final List<String> CATEGORIAS_PADRAO =
            List.of("Salário", "Alimentação", "Moradia", "Transporte", "Lazer", "Saúde", "Outros");

    private final RepositorioJson repositorio;
    private final List<Conta> contas = new ArrayList<>();
    private final List<Categoria> categorias = new ArrayList<>();
    private int proximoIdCategoria = 1;

    public GerenciadorDados(RepositorioJson repositorio) {
        this.repositorio = repositorio;
    }

    public GerenciadorDados() {
        this(new RepositorioJson());
    }

    /**
     * Lê o dados.json. Devolve um aviso para mostrar ao usuário se o arquivo estava com problema,
     * ou null se deu tudo certo (inclusive quando o arquivo ainda não existe).
     */
    public String carregar() {
        String aviso = null;
        contas.clear();
        categorias.clear();
        try {
            DadosMoneyBuu dados = repositorio.carregar();
            contas.addAll(dados.contas());
            categorias.addAll(dados.categorias());
        } catch (ArquivoDadosException e) {
            aviso = "Não foi possível ler os dados: " + e.getMessage();
            try {
                aviso += "\n\nUma cópia do arquivo foi guardada em " + repositorio.fazerBackup()
                        + ".\nO programa vai começar sem dados.";
            } catch (ArquivoDadosException erroBackup) {
                aviso += "\n\n" + erroBackup.getMessage();
            }
            contas.clear();
            categorias.clear();
        }

        if (categorias.isEmpty()) {
            for (String nome : CATEGORIAS_PADRAO) {
                categorias.add(new Categoria(proximoIdCategoria++, nome));
            }
        }
        for (Categoria c : categorias) {
            if (c.getId() >= proximoIdCategoria) {
                proximoIdCategoria = c.getId() + 1;
            }
        }
        return aviso;
    }

    /** Grava tudo no dados.json. Lança ArquivoDadosException se não conseguir. */
    public void salvar() {
        repositorio.salvar(contas, categorias);
    }

    public List<Conta> getContas() {
        return Collections.unmodifiableList(contas);
    }

    public List<Categoria> getCategorias() {
        return Collections.unmodifiableList(categorias);
    }

    public Conta criarConta(String nome, BigDecimal saldoInicial) {
        Conta conta = new Conta(nome.trim(), saldoInicial);
        contas.add(conta);
        return conta;
    }

    /** Mesma regra do Menu: conta com transferências não pode ser excluída. */
    public void excluirConta(Conta conta) {
        if (conta.temTransferencias()) {
            throw new TransferenciaInvalidaException("A conta " + conta.getNome()
                    + " tem transferências com outras contas. Exclua essas transferências antes.");
        }
        contas.remove(conta);
    }

    public Categoria criarCategoria(String nome) {
        String limpo = nome == null ? "" : nome.trim();
        if (limpo.isEmpty()) {
            throw new IllegalArgumentException("O nome da categoria não pode ser vazio.");
        }
        for (Categoria c : categorias) {
            if (c.getNome().equalsIgnoreCase(limpo)) {
                throw new IllegalArgumentException("Já existe a categoria \"" + c.getNome() + "\".");
            }
        }
        Categoria nova = new Categoria(proximoIdCategoria++, limpo);
        categorias.add(nova);
        return nova;
    }
}
