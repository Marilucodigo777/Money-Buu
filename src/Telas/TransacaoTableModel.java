package Telas;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import modelo.Conta;
import modelo.Moeda;
import modelo.Transacao;
import modelo.Transferencia;

/**
 * Modelo da tabela do histórico: liga a JTable à lista de transações de uma conta.
 * A JTable não guarda dados; ela pergunta a este modelo o que mostrar em cada célula.
 */
public class TransacaoTableModel extends AbstractTableModel {
    private static final String[] COLUNAS = {"#", "Data", "Tipo", "Descrição", "Categoria", "Valor"};

    private List<Transacao> transacoes = new ArrayList<>();
    private Conta conta;

    public void setDados(Conta conta, List<Transacao> transacoes) {
        this.conta = conta;
        this.transacoes = new ArrayList<>(transacoes);
        fireTableDataChanged(); // avisa a JTable para redesenhar
    }

    public Transacao getTransacao(int linha) {
        return transacoes.get(linha);
    }

    public List<Transacao> getTransacoes() {
        return List.copyOf(transacoes);
    }

    /** Valor com sinal do ponto de vista da conta: + entrou, - saiu. Usado para pintar verde/vermelho. */
    public BigDecimal getEfeito(int linha) {
        return transacoes.get(linha).aplicar(conta);
    }

    @Override
    public int getRowCount() {
        return transacoes.size();
    }

    @Override
    public int getColumnCount() {
        return COLUNAS.length;
    }

    @Override
    public String getColumnName(int coluna) {
        return COLUNAS[coluna];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Transacao t = transacoes.get(linha);
        return switch (coluna) {
            case 0 -> t.getId();
            case 1 -> t.getData().format(Tema.FORMATO_DATA);
            case 2 -> nomeDoTipo(t);
            case 3 -> descricao(t);
            case 4 -> t.getCategoria() == null ? "–" : t.getCategoria().getNome();
            case 5 -> {
                BigDecimal efeito = t.aplicar(conta);
                String sinal = efeito.signum() < 0 ? "− " : "+ ";
                yield sinal + Moeda.formatar(efeito.abs());
            }
            default -> "";
        };
    }

    private String nomeDoTipo(Transacao t) {
        return switch (t.getTipo()) {
            case "RECEITA" -> "Receita";
            case "DESPESA" -> "Despesa";
            case "TRANSFERENCIA" -> "Transferência";
            default -> t.getTipo();
        };
    }

    private String descricao(Transacao t) {
        String texto = t.getDescricao() == null ? "" : t.getDescricao();
        if (t instanceof Transferencia tr) {
            boolean saiu = tr.getOrigem() == conta;
            String outra = saiu ? tr.getDestino().getNome() : tr.getOrigem().getNome();
            texto += saiu ? " → " + outra : " ← " + outra;
        }
        return texto;
    }
}
