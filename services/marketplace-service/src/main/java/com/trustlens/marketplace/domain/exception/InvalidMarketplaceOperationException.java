package com.trustlens.marketplace.domain.exception;

public class InvalidMarketplaceOperationException
    extends RuntimeException {

    public InvalidMarketplaceOperationException(String message) {
        super(message);
    }
}
