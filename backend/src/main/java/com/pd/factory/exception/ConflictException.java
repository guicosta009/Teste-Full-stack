package com.pd.factory.exception;

import org.springframework.http.HttpStatus;

/**
 * Lançada quando a operação não pode ser concluída por regra de negócio
 * (ex.: excluir matéria-prima usada em composições de produtos).
 */
public class ConflictException extends RuntimeException {

    private final String message;

    public ConflictException(String message) {
        super(message);
        this.message = message;
    }

    @Override
    public String getMessage() {
        return message;
    }

    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
