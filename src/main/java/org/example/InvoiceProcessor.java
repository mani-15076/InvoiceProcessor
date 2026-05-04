package org.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceProcessor {

    private final InvoiceManager invoiceManager;
    private final ExternalLLMIntegration externalLLMIntegration;
    private final InvoiceUtil invoiceUtil;

    @Value("${openai.api.key}")
    private String openaiApiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/responses";

    // =========================
    // MAIN METHOD
    // =========================
    public ReconciliationResponse extractInvoiceObjectWithGpt4(MultipartFile file) throws Exception {

        ReconciliationResponse reconciliationResponse = new ReconciliationResponse();
        String response = externalLLMIntegration.extractInvoiceFromPdf(file);

        Invoice invoice = convertToInvoice(response);

        List<String> anomalies = validateInvoice(invoice);

        reconciliationResponse.setExtractedData(invoice);
        reconciliationResponse.setAnomalies(anomalies);

        if (!anomalies.isEmpty()) {
            reconciliationResponse.setValidationStatus("FAILED");
            reconciliationResponse.setReconciliationStatus("FAILED");
            throw new InvoiceValidationException(reconciliationResponse);
        } else {
            reconciliationResponse.setValidationStatus("SUCCESS");
            reconciliationResponse.setReconciliationStatus("PENDING");
        }

        // =========================
        // SAVE IN MEMORY
        // =========================
        invoiceManager.saveInvoice(invoice ,reconciliationResponse);

        return reconciliationResponse;
    }

    private Invoice convertToInvoice(String response) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response);

        // ⚠️ Adjust if API response format changes
        String content = root.path("choices")
                .get(0)
                .path("message")
                .path("content")
                .asText();

        JsonNode invoiceNode = mapper.readTree(content);

        Invoice invoice = new Invoice();
        invoice.setVendorName(invoiceNode.path("vendor_name").asText(null));
        invoice.setInvoiceNumber(invoiceNode.path("invoice_number").asText(null));
        invoice.setInvoiceDate(invoiceNode.path("invoice_date").asText(null));
        invoice.setTotalAmount(invoiceNode.path("total_amount").asDouble(0));
        invoice.setCurrency(invoiceNode.path("currency").asText(null));
        invoice.setPoReference(invoiceNode.path("po_reference").asText(null));

        // Parse line items
        ArrayList<Invoice.LineItem> items = new ArrayList<>();
        if (invoiceNode.has("line_items")) {
            for (JsonNode itemNode : invoiceNode.get("line_items")) {
                Invoice.LineItem item = new Invoice.LineItem();
                item.setDescription(itemNode.path("description").asText(null));
                item.setAmount(itemNode.path("amount").asDouble(0));
                item.setQuantity(itemNode.path("quantity").asInt(0));
                item.setUnit(itemNode.path("unit").asText(null));
                items.add(item);
            }
        }
        invoice.setLineItems(items);

        return invoice;
    }


    public ReconciliationResponse reconcileInvoice(String invoiceId) {

        Invoice invoice = invoiceManager.getInvoice(invoiceId);

        if (invoice == null) {
            throw new RuntimeException("Invoice not found");
        }

        PurchaseOrder po = invoiceManager.getPO(invoice.getPoReference());

        return invoiceUtil.reconcile(invoiceId, invoice, po, invoiceManager);
    }


    private List<String> validateInvoice(Invoice invoice) {

        List<String> anomalies = invoiceUtil.validateInvoice(invoice);

        return anomalies;
    }


    public ReconciliationResponse getReconciliationReport(String invoiceId) {

        ReconciliationResponse report = invoiceManager.getReconciliation(invoiceId);

        if (report == null) {
            throw new RuntimeException("Reconciliation report not found for invoice: " + invoiceId);
        }

        return report;
    }
}