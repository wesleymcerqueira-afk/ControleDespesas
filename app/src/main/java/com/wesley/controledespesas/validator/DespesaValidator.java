package com.wesley.controledespesas.validator;

import com.wesley.controledespesas.exception.DespesaInvalidaException;
import com.wesley.controledespesas.model.Despesa;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Classe responsável por validar os dados de entrada e executar regras de negócio das despesas.
 *
 * @author Wesley Moreira Cerqueira - Turma 101662 - NOITE
 * @version 1.2
 */
public class DespesaValidator {

    /**
     * Valida todos os campos obrigatórios de uma despesa antes da persistência.
     *
     * @param despesa Objeto contendo descrição, valor, categoria e data.
     * @throws DespesaInvalidaException Caso algum campo seja nulo, vazio, negativo ou possua data inválida.
     */
    public void validar(Despesa despesa) throws DespesaInvalidaException {
        if (despesa == null) {
            throw new DespesaInvalidaException("Os dados da despesa não foram informados.");
        }

        if (despesa.getDescricao() == null || despesa.getDescricao().trim().length() < 3) {
            throw new DespesaInvalidaException("A descrição deve ter pelo menos 3 caracteres.");
        }

        if (despesa.getValor() <= 0) {
            throw new DespesaInvalidaException("O valor da despesa deve ser maior que zero.");
        }

        if (despesa.getCategoria() == null || despesa.getCategoria().trim().isEmpty()) {
            throw new DespesaInvalidaException("Selecione uma categoria válida.");
        }

        if (!isDataValida(despesa.getData())) {
            throw new DespesaInvalidaException("Data inválida. Informe uma data real no formato DD/MM/AAAA.");
        }
    }

    /**
     * Verifica se a data informada segue o padrão DD/MM/AAAA e existe no calendário.
     * Rejeita datas fictícias como 99/99/9999 ou 30/02/2026.
     *
     * @param dataTexto String contendo a data a ser verificada.
     * @return true se a data for válida e real; false caso contrário.
     */
    public boolean isDataValida(String dataTexto) {
        if (dataTexto == null || !dataTexto.matches("\\d{2}/\\d{2}/\\d{4}")) {
            return false;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        sdf.setLenient(false);
        try {
            sdf.parse(dataTexto);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * Calcula o valor total somado de uma lista de despesas.
     *
     * @param despesas Lista de despesas a serem somadas.
     * @return Soma total dos valores das despesas.
     */
    public double calcularTotal(List<Despesa> despesas) {
        if (despesas == null || despesas.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Despesa item : despesas) {
            total += item.getValor();
        }
        return total;
    }

    /**
     * Verifica se uma categoria pertence ao grupo de despesas essenciais.
     *
     * @param categoria Nome da categoria.
     * @return true se for Moradia, Alimentação ou Saúde; false caso contrário.
     */
    public boolean isCategoriaEssencial(String categoria) {
        if (categoria == null) {
            return false;
        }
        return categoria.equalsIgnoreCase("Moradia")
                || categoria.equalsIgnoreCase("Alimentação")
                || categoria.equalsIgnoreCase("Saúde");
    }

    /**
     * Verifica se o total gasto ultrapassou o limite mensal definido pelo usuário.
     *
     * @param totalGasto Valor total das despesas acumuladas.
     * @param metaMensal Teto máximo de gastos definido (deve ser maior que zero).
     * @return true se o total gasto for maior que a meta mensal; false caso contrário.
     */
    public boolean verificarMetaEstourada(double totalGasto, double metaMensal) {
        if (metaMensal <= 0) {
            return false;
        }
        return totalGasto > metaMensal;
    }

    /**
     * Filtra uma lista de despesas pelo mês e ano no formato "MM/AAAA" (ex.: "12/2026").
     * Caso o filtro seja nulo, vazio ou "TODOS", retorna todas as despesas da lista.
     *
     * @param despesas      Lista completa de despesas.
     * @param mesAnoFiltro  Competência desejada no formato "MM/AAAA" ou "TODOS".
     * @return Lista filtrada correspondente ao período informado.
     */
    public List<Despesa> filtrarPorMesAno(List<Despesa> despesas, String mesAnoFiltro) {
        List<Despesa> resultado = new ArrayList<>();
        if (despesas == null) {
            return resultado;
        }
        if (mesAnoFiltro == null || mesAnoFiltro.trim().isEmpty() || mesAnoFiltro.equalsIgnoreCase("TODOS")) {
            resultado.addAll(despesas);
            return resultado;
        }

        String sufixo = "/" + mesAnoFiltro.trim();
        for (Despesa d : despesas) {
            if (d.getData() != null && d.getData().endsWith(sufixo)) {
                resultado.add(d);
            }
        }
        return resultado;
    }
}