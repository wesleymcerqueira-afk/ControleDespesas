package com.wesley.controledespesas;

import com.wesley.controledespesas.exception.DespesaInvalidaException;
import com.wesley.controledespesas.model.Despesa;
import com.wesley.controledespesas.validator.DespesaValidator;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DespesaValidatorTest {

    private DespesaValidator validator;

    @Before
    public void setUp() {
        validator = new DespesaValidator();
    }

    @Test
    public void validar_despesaValida_naoLancaExcecao() {
        Despesa despesa = new Despesa("Supermercado", 250.00, "Alimentação", "14/12/2026");
        try {
            validator.validar(despesa);
        } catch (DespesaInvalidaException e) {
            fail("Não deveria lançar exceção para despesa válida: " + e.getMessage());
        }
    }

    @Test(expected = DespesaInvalidaException.class)
    public void validar_dataInexistente_lancaExcecao() throws DespesaInvalidaException {
        Despesa despesa = new Despesa("Conta Luz", 120.00, "Moradia", "99/99/9999");
        validator.validar(despesa);
    }

    @Test(expected = DespesaInvalidaException.class)
    public void validar_valorNegativoOuZero_lancaExcecao() throws DespesaInvalidaException {
        Despesa despesa = new Despesa("Lanche", 0.0, "Alimentação", "14/12/2026");
        validator.validar(despesa);
    }

    @Test(expected = DespesaInvalidaException.class)
    public void validar_descricaoCurta_lancaExcecao() throws DespesaInvalidaException {
        Despesa despesa = new Despesa("Oi", 50.0, "Outros", "14/12/2026");
        validator.validar(despesa);
    }

    @Test
    public void calcularTotal_somaListaCorretamente() {
        List<Despesa> lista = Arrays.asList(
                new Despesa("Aluguel", 1000.00, "Moradia", "05/12/2026"),
                new Despesa("Internet", 100.50, "Moradia", "10/12/2026")
        );
        assertEquals(1100.50, validator.calcularTotal(lista), 0.001);
        assertEquals(0.0, validator.calcularTotal(new ArrayList<>()), 0.001);
    }

    @Test
    public void verificarMetaEstourada_validaLimite() {
        assertTrue(validator.verificarMetaEstourada(1500.01, 1500.00));
        assertFalse(validator.verificarMetaEstourada(1500.00, 1500.00));
    }
    @Test
    public void deveFiltrarDespesasPorMesEAnoCorretamente() {
        List<Despesa> lista = new ArrayList<>();
        lista.add(new Despesa(1, "Aluguel", 1200.0, "Moradia", "05/11/2026"));
        lista.add(new Despesa(2, "Mercado", 450.0, "Alimentação", "15/12/2026"));
        lista.add(new Despesa(3, "Internet", 120.0, "Moradia", "20/12/2026"));

        List<Despesa> dezembro = validator.filtrarPorMesAno(lista, "12/2026");
        assertEquals(2, dezembro.size());
        assertEquals("Mercado", dezembro.get(0).getDescricao());

        List<Despesa> todas = validator.filtrarPorMesAno(lista, "TODOS");
        assertEquals(3, todas.size());
    }
}