package com.wesley.controledespesas.validator;

import com.wesley.controledespesas.exception.DespesaInvalidaException;
import com.wesley.controledespesas.model.Despesa;
import java.util.List;

/**
 * Classe responsável por validar os dados de entrada e executar regras de negócio das despesas.
 */
public class DespesaValidator {

    /**
     * Valida todos os campos obrigatórios de uma despesa antes da persistência.
     *
     * @param despesa Objeto contendo descrição, valor, categoria e data.
     * @throws DespesaInvalidaException Caso algum campo seja nulo, vazio, negativo ou fora do formato esperado.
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

        if (despesa.getData() == null || !despesa.getData().matches("\\d{2}/\\d{2}/\\d{4}")) {
            throw new DespesaInvalidaException("A data deve estar no formato DD/MM/AAAA.");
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
}