package com.gtrs.transaction.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class BusinessRuleException extends RuntimeException {

    private final List<String> violations;

    public BusinessRuleException(String message, List<String> violations) {
        super(message);
        this.violations = violations;
    }
}
