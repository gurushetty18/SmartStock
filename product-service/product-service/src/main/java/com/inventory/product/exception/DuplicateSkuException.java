package com.inventory.product.exception;

public class DuplicateSkuException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DuplicateSkuException(String message) {
        super(message);
    }
}