package com.ufcprevisoes.sources;

/** A fonte de dados não respondeu ou respondeu algo inesperado. */
public class SourceUnavailableException extends RuntimeException {

    public SourceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
