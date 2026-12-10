package com.wesley.controledespesas.exception;

/**
 * Exceção lançada quando os dados informados para uma despesa violam as regras de negócio.
 */
public class DespesaInvalidaException extends Exception {

    public DespesaInvalidaException(String mensagem) {
        super(mensagem);
    }
}