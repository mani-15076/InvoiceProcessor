package org.example;

import lombok.Getter;
import java.util.List;

@Getter
public class InvoiceValidationException extends RuntimeException {

    private final ReconciliationResponse response;

    public InvoiceValidationException(ReconciliationResponse response) {
        super("Invoice validation failed");
        this.response = response;
    }
}