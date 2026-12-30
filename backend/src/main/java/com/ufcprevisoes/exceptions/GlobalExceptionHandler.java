package com.ufcprevisoes.exceptions;

import com.ufcprevisoes.sources.SourceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Erros no formato Problem Details (RFC 9457), com mensagens em português (RNF-05). */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Recurso não encontrado", e.getMessage());
    }

    @ExceptionHandler(InvalidParameterException.class)
    public ProblemDetail invalid(InvalidParameterException e) {
        return problem(HttpStatus.BAD_REQUEST, "Parâmetro inválido", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail typeMismatch(MethodArgumentTypeMismatchException e) {
        return problem(HttpStatus.BAD_REQUEST, "Parâmetro inválido",
                "O valor '" + e.getValue() + "' não é válido para '" + e.getName() + "'.");
    }

    @ExceptionHandler(SourceUnavailableException.class)
    public ProblemDetail sourceUnavailable(SourceUnavailableException e) {
        log.warn("Fonte indisponível: {}", e.getMessage());
        return problem(HttpStatus.BAD_GATEWAY, "Fonte de dados indisponível",
                "A ESPN não respondeu. Os dados salvos continuam disponíveis; tente de novo em alguns minutos.");
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setTitle(title);
        return p;
    }
}
