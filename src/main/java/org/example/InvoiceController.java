package org.example;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/invoicr")
public class InvoiceController {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    @Autowired
    private InvoiceProcessor invoiceProcessor;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPdf(@RequestParam("file") MultipartFile file) {
        // Check for null or empty file
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("No file uploaded");
        }
        // Check if the file is a PDF
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body("Only PDF files are allowed");
        }
        // Send PDF to OpenAI GPT-4 Vision API (pseudo-implementation)
        try {
            ReconciliationResponse reconciliationResponse = invoiceProcessor.extractInvoiceObjectWithGpt4(file);
            return ResponseEntity.ok(reconciliationResponse);
        } catch (Exception e) {
            if(e instanceof InvoiceValidationException) {
                InvoiceValidationException ive = (InvoiceValidationException) e;
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ive.getResponse());
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to process PDF: " + e.getMessage());
        }
    }

    @PostMapping("/reconcile/{invoice_id}")
    public ResponseEntity<?> reconcileInvoice(@PathVariable("invoice_id") String invoiceId) {
        try {
            ReconciliationResponse response = invoiceProcessor.reconcileInvoice(invoiceId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/report/{invoice_id}")
    public ResponseEntity<?> getReport(@PathVariable("invoice_id") String invoiceId) {
        try {
            ReconciliationResponse response = invoiceProcessor.getReconciliationReport(invoiceId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
