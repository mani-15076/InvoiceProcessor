package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/invoicr")
public class InvoiceController {

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPdf(@RequestParam("file") MultipartFile file) {
        // Check for null or empty file
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("No file uploaded");
        }
        // Check if the file is a PDF
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.badRequest().body("Only PDF files are allowed");
        }
        // Placeholder response
        return ResponseEntity.ok("PDF uploaded successfully");
    }

    @PostMapping("/reconcle/{invoice_id}")
    public ResponseEntity<String> reconcileInvoice(@PathVariable("invoice_id") String invoiceId) {
        // TODO: Implement reconciliation logic
        return ResponseEntity.ok("Reconciliation started for invoice: " + invoiceId);
    }

    @GetMapping("/report/{invoice_id}")
    public ResponseEntity<String> getReport(@PathVariable("invoice_id") String invoiceId) {
        // TODO: Implement report retrieval logic
        return ResponseEntity.ok("Report for invoice: " + invoiceId);
    }
}
