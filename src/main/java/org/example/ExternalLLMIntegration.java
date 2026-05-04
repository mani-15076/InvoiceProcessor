package org.example;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;

@Service
@RequiredArgsConstructor
public class ExternalLLMIntegration {

    @Value("${openai.api.key}")
    private String openaiApiKey;

    private static final String OPENAI_URL = "https://api.openai.com/v1/responses";

    public String extractInvoiceFromPdf(MultipartFile file) throws Exception {

        String base64Pdf = Base64.getEncoder().encodeToString(file.getBytes());

        String requestBody = "{"
                + "\"model\":\"gpt-4.1\","
                + "\"input\":[{"
                + "\"role\":\"user\","
                + "\"content\":["
                + "{"
                + "\"type\":\"input_text\","
                + "\"text\":\"Extract vendor_name, invoice_number, invoice_date, line_items, total_amount, currency, po_reference from this invoice. Return ONLY JSON.\""
                + "},"
                + "{"
                + "\"type\":\"input_file\","
                + "\"filename\":\"invoice.pdf\","
                + "\"file_data\":\"" + base64Pdf + "\""
                + "}"
                + "]"
                + "}]"
                + "}";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + openaiApiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

        RestTemplate restTemplate = new RestTemplate(getClientHttpRequestFactory());

        ResponseEntity<String> response = restTemplate.exchange(
                OPENAI_URL,
                HttpMethod.POST,
                entity,
                String.class
        );

        return response.getBody();
    }

    private ClientHttpRequestFactory getClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(30000);
        return factory;
    }
}