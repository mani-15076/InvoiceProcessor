package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReconciliationResponse {

    private Invoice extractedData;
    private String validationStatus;
    private PurchaseOrder matchedPo;
    private List<String> anomalies;
    private String reconciliationStatus; // FAILED, PARTIAL, SUCCESS
}