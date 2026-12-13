package com.college.erp.exception;

public class BusinessValidationException
        extends RuntimeException {

    public BusinessValidationException(String message) {
        super(message);
    }
}