package com.trustlens.marketplace.application.service;

import com.trustlens.marketplace.domain.exception.InvalidMarketplaceOperationException;

final class PaginationValidator {

    private PaginationValidator() {
    }

    static void validate(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidMarketplaceOperationException(
                "Page must be non-negative and size must be between 1 and 100"
            );
        }
    }
}
