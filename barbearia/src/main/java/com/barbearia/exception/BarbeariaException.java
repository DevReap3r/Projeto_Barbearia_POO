package com.barbearia.exception;

/** Exceção base do sistema GBR Barbearia */
public class BarbeariaException extends Exception {
    public BarbeariaException(String mensagem) {
        super(mensagem);
    }
    public BarbeariaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
