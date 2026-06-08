package com.barbearia.exception;

/** Exceção lançada quando dados de formulário são inválidos */
public class ValidacaoException extends BarbeariaException {
    public ValidacaoException(String campo, String motivo) {
        super("Campo '" + campo + "': " + motivo);
    }
}
