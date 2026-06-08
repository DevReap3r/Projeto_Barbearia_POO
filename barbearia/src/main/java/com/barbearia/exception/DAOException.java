package com.barbearia.exception;

/** Exceção lançada por erros de acesso ao banco de dados */
public class DAOException extends BarbeariaException {
    public DAOException(String mensagem) {
        super(mensagem);
    }
    public DAOException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
