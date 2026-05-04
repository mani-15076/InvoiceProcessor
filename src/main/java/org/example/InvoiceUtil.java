package org.example;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Component
public class InvoiceUtil {

    public ReconciliationResponse reconcile(
            String invoiceId,
            Invoice invoice,
            PurchaseOrder po,
            InvoiceManager invoiceManager
    ) {

        List<String> anomalies = new ArrayList<>();

        String validationStatus = "VALID";
        String reconciliationStatus = "SUCCESS";

        ReconciliationResponse response;

        // =========================
        // CASE 1: PO NOT FOUND
        // =========================
        if (po == null) {
            anomalies.add("MISSING_PO_REFERENCE");
            validationStatus = "INVALID";
            reconciliationStatus = "FAILED";

            response = new ReconciliationResponse(
                    invoice,
                    validationStatus,
                    null,
                    anomalies,
                    reconciliationStatus
            );

            invoiceManager.saveReconciliation(invoiceId, response);
            return response;
        }

        // =========================
        // CASE 2: AMOUNT VARIANCE
        // =========================
        double invoiceAmount = invoice.getTotalAmount();
        double poAmount = po.getTotalAmount();

        double diffPercent = Math.abs(invoiceAmount - poAmount) / poAmount * 100;

        if (diffPercent > 8) {
            anomalies.add("AMOUNT_VARIANCE: expected=" + poAmount + ", actual=" + invoiceAmount);
            validationStatus = "PARTIAL";
            reconciliationStatus = "PARTIAL";
        }

        // =========================
        // CASE 3: MATCHED
        // =========================
        if (anomalies.isEmpty()) {
            validationStatus = "MATCHED";
            reconciliationStatus = "SUCCESS";
        }

        response = new ReconciliationResponse(
                invoice,
                validationStatus,
                po,
                anomalies,
                reconciliationStatus
        );

        invoiceManager.saveReconciliation(invoiceId, response);

        return response;
    }

    public List<String> validateInvoice(Invoice invoice) {

        List<String> anomalies = new ArrayList<>();

        // =========================
        // NULL CHECKS
        // =========================
        if (invoice.getVendorName() == null) {
            anomalies.add("vendorName is null");
        }

        if (invoice.getInvoiceNumber() == null) {
            anomalies.add("invoiceNumber is null");
        }

        if (invoice.getInvoiceDate() == null) {
            anomalies.add("invoiceDate is null");
        }

        if (invoice.getLineItems() == null) {
            anomalies.add("lineItems is null");
        }

        if (invoice.getTotalAmount() == null) {
            anomalies.add("totalAmount is null");
        }

        if (invoice.getCurrency() == null) {
            anomalies.add("currency is null");
        }

        if (invoice.getPoReference() == null) {
            anomalies.add("poReference is null");
        }

        // =========================
        // NUMERIC VALIDATION
        // =========================
        if (invoice.getTotalAmount() != null && invoice.getTotalAmount() <= 0) {
            anomalies.add("totalAmount must be greater than 0");
        }

        // =========================
        // CURRENCY VALIDATION (ISO)
        // =========================
        if (invoice.getCurrency() != null) {
            String currency = invoice.getCurrency();

            if (currency.length() != 3) {
                anomalies.add("currency must be 3 characters (ISO)");
            } else {
                try {
                    java.util.Currency.getInstance(currency);
                } catch (IllegalArgumentException e) {
                    anomalies.add("currency is not a valid ISO code");
                }
            }
        }

        // =========================
        // DATE VALIDATION (YYYY-MM-DD)
        // =========================
        if (invoice.getInvoiceDate() != null) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                LocalDate.parse(invoice.getInvoiceDate(), formatter);
            } catch (DateTimeParseException e) {
                anomalies.add("invoiceDate must be in YYYY-MM-DD format");
            }
        }

        // =========================
        // LINE ITEM VALIDATION
        // =========================
        if (invoice.getLineItems() != null) {
            for (int i = 0; i < invoice.getLineItems().size(); i++) {
                Invoice.LineItem item = invoice.getLineItems().get(i);

                if (item.getDescription() == null) {
                    anomalies.add("lineItem[" + i + "].description is null");
                }

                if (item.getAmount() == null || item.getAmount() <= 0) {
                    anomalies.add("lineItem[" + i + "].amount invalid");
                }

                if (item.getQuantity() == null || item.getQuantity() <= 0) {
                    anomalies.add("lineItem[" + i + "].quantity invalid");
                }

                if (item.getUnit() == null) {
                    anomalies.add("lineItem[" + i + "].unit is null");
                }
            }
        }

        return anomalies;
    }
}