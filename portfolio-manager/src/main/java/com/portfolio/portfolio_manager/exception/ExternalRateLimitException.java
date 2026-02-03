package com.portfolio.portfolio_manager.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
public class ExternalRateLimitException extends RuntimeException {

    public ExternalRateLimitException(String message) {
        super(message);
    }
}