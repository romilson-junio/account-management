package br.com.romilson.accountmanagement.core.exception;

public class SameAccountTransferException extends BusinessException {

    public SameAccountTransferException(String message) {
        super(message);
    }
}
