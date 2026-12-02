package persistencia;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;

import excecoes.ArquivoDadosException;
import modelo.Conta;
import modelo.Transacao;
import modelo.Transferencia;

/**
 * RF10: exporta o extrato (já filtrado) de uma conta para um arquivo CSV.
 * Usa ponto e vírgula como separador e vírgula nos centavos, que é o que o
 * Excel e o LibreOffice em português esperam.
 */
public final class ExportadorCsv {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ExportadorCsv() {
    }

    public static void exportar(Conta conta, List<Transacao> transacoes, Path destino) {
        StringBuilder sb = new StringBuilder();
        sb.append('﻿'); // marca UTF-8: faz o Excel mostrar os acentos certo
        sb.append("id;data;tipo;descricao;categoria;valor\n");

        for (Transacao t : transacoes) {
            String descricao = t.getDescricao() == null ? "" : t.getDescricao();
            if (t instanceof Transferencia tr) {
                descricao += " (" + tr.getOrigem().getNome() + " -> " + tr.getDestino().getNome() + ")";
            }
            String categoria = t.getCategoria() == null ? "" : t.getCategoria().getNome();
            BigDecimal efeito = t.aplicar(conta); // positivo entra, negativo sai

            sb.append(t.getId()).append(';')
              .append(t.getData().format(FORMATO_DATA)).append(';')
              .append(t.getTipo()).append(';')
              .append(campo(descricao)).append(';')
              .append(campo(categoria)).append(';')
              .append(efeito.toPlainString().replace('.', ','))
              .append('\n');
        }

        try {
            Files.writeString(destino, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArquivoDadosException("Não foi possível gravar o CSV em " + destino + ": " + e.getMessage(), e);
        }
    }

    /** Põe o texto entre aspas se ele tiver ; aspas ou quebra de linha (regra do formato CSV). */
    private static String campo(String texto) {
        if (texto.contains(";") || texto.contains("\"") || texto.contains("\n")) {
            return "\"" + texto.replace("\"", "\"\"") + "\"";
        }
        return texto;
    }
}
