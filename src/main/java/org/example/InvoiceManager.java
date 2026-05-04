package org.example;

import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InvoiceManager {

    // Store invoices
    private final Map<String, Invoice> invoiceStore = new HashMap<>();

    // Store purchase orders
    private final Map<String, PurchaseOrder> poMap = new HashMap<>();

    private final Map<String, ReconciliationResponse> reconciliationStore = new HashMap<>();

    // ========================
    // Invoice Methods
    // ========================

    public String saveInvoice(Invoice invoice,ReconciliationResponse reconciliationResponse) {
        String invoiceId = invoice.getInvoiceNumber();

        if (invoiceId == null || invoiceId.isEmpty()) {
            throw new IllegalArgumentException("Invoice number is missing");
        }
        if(invoiceStore.get(invoiceId)==null)
        {
            invoiceStore.put(invoiceId, invoice);
            reconciliationResponse.setExtractedData(invoice);
        }
        else{
            reconciliationResponse.setAnomalies(Arrays.asList("DUPLICATE_INVOICE"));
        }

        return invoiceId;
    }

    public Invoice getInvoice(String invoiceId) {
        return invoiceStore.get(invoiceId);
    }

    // ========================
    // PO Methods
    // ========================

    public PurchaseOrder getPO(String poNumber) {
        return poMap.get(poNumber);
    }

    public Map<String, PurchaseOrder> getAllPOs() {
        return poMap;
    }
    // Save reconciliation report
    public void saveReconciliation(String invoiceId, ReconciliationResponse response) {
        reconciliationStore.put(invoiceId, response);
    }

    // Get reconciliation report
    public ReconciliationResponse getReconciliation(String invoiceId) {
        return reconciliationStore.get(invoiceId);
    }

    // ========================
    // Seed PO Data
    // ========================

    @PostConstruct
    public void loadPOData() {

        poMap.put("PO-1001", new PurchaseOrder(
                "PO-1001", "2026-01-15", "TechSupply Co.", 12500.00, "USD", "OPEN"
        ));

        poMap.put("PO-1002", new PurchaseOrder(
                "PO-1002", "2026-02-10", "CloudParts Ltd.", 8750.50, "USD", "OPEN"
        ));

        poMap.put("PO-1003", new PurchaseOrder(
                "PO-1003", "2026-03-01", "DataEdge Pvt. Ltd.", 3200.00, "USD", "OPEN"
        ));

        poMap.put("PO-1004", new PurchaseOrder(
                "PO-1004", "2026-03-20", "NetworkPros Inc.", 21000.00, "USD", "CLOSED"
        ));
    }
}